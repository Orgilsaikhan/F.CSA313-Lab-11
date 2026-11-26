# Lab 11 - B222270044 - Г. Оргилсайхан

**Сэдэв:** Mutation testing — PIT-ээр тестийн чанараа хэмжих (F.CSA313, 2026)

```
$ java -version
openjdk version "25.0.5.1" 2026-11-17
OpenJDK Runtime Environment (build 25.0.5.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 25.0.5.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 25.0.5.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-25-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-43-generic", arch: "amd64", family: "unix"
```

Орчин: Ubuntu 26.04.1 LTS · OpenJDK 25 (`maven.compiler.release` = 17) · Maven 3.9.12 · JUnit 5.10.2 · JaCoCo 0.8.12 · PIT 1.16.1 (+ pitest-junit5-plugin 1.2.1, `STRONGER` операторууд)

Starter commit: `a667470` — `src/main/.../ScholarshipCalculator.java` лабын турш яг хэвээр (мөрийн дугаар бүр энэ файлынх), зөвхөн тест засна.

## Товч үр дүн

| Үзүүлэлт | Эхлэл (starter) | Эцсийн (B2) |
|---|---|---|
| JUnit тест | 6 | 39 (`results/mvn-verify-final.txt`) |
| Line Coverage (JaCoCo) | 25/25 (100%) | 25/25 (100%) |
| Branch Coverage (JaCoCo) | 38/41 (92%) | 41/41 (100%) |
| **Mutation Coverage (PIT)** | **17/63 (27%)** — `results/pit-start.txt` | **63/63 (100%)** — `results/pit-B2.txt` |
| Test Strength | 27% | 100% |
| Явц | 27% → B1 71% (`results/pit-B1.txt`) → B2 100% | |
| Амьд мутантын ангилал | 46 = тест дутуу 46, equivalent 0 | 0 амьд |
| Гар мутант `gpa > 3.8` | — | `scholarship_boundaries[1]` унасан (`expected: <100> but was: <70>`) |
| Өөрийн equivalent мутант | — | `case "D"`-ийн `break` устгасан → 39/39 давсан |

## Явц

- [x] Алхам 1 — Starter commit + хоёр хэмжилт (JaCoCo, PIT)
- [x] Хэсэг A — амьд мутантуудын ангилал (46 мутант: тест дутуу 46, equivalent 0)
- [x] Хэсэг B — B1 (assertion) 45/63 (71%) → B2 (зааг утга) **63/63 (100%)**, тус бүр PIT хэмжилттэй
- [x] Хэсэг C — гар мутант (1 тест унасан) + өөрийн equivalent мутант (39/39 давсан)
- [x] Дүгнэлт

## Алхам 1: Эхний хэмжилт

```bash
mkdir -p results
mvn clean verify 2>&1 | tee results/mvn-verify-start.txt
cp target/site/jacoco/jacoco.csv results/jacoco-start.csv
mvn test-compile org.pitest:pitest-maven:mutationCoverage 2>&1 | tee results/pit-start.txt
```

**JaCoCo** — `results/mvn-verify-start.txt`: `Tests run: 6, Failures: 0`, BUILD SUCCESS ·
`results/jacoco-start.csv`: `LINE_MISSED 0, LINE_COVERED 25` → **Line 100% (25/25)**, `BRANCH_MISSED 3, BRANCH_COVERED 38` → **Branch 38/41 (92%)**

![JaCoCo — starter](screenshots/jacoco-start.png)

**PIT** — `results/pit-start.txt`:

```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 17 (27%)
>> Mutations with no coverage 0. Test strength 27%
>> Ran 95 tests (1.51 tests per mutation)
```

![PIT — starter](screenshots/pit-start.png)

**Ажиглалт.** Line Coverage 100% ч Mutation Coverage ердөө **27% (17/63)** — 63 мутантын 46 нь бүх мөр гүйцэтгэгдэж байхад ч амьд үлдсэн. Энэ нь хамралт зөвхөн «код ажилласан уу» гэдгийг хэмждэг бол mutation score «код буруу ажиллавал тест үүнийг анзаарах уу» гэдгийг хэмждэгийг харуулж байна: `assertNotNull`, `assertTrue(0..100)` гэх мэт сул assertion-ууд бүх мөрийг дайрч өнгөрөөд үр дүнг бараг шалгадаггүй. Алагдсан 17 мутант бүгд exception шалгалт (-1, 101, null, хоосон массив) эсвэл «муж»-аас гаргах хэмжээний бүдүүлэг өөрчлөлт (жишээ нь `/` → `*`).

## Хэсэг A: Амьд мутантуудын ангилал

Starter дээр **46 мутант SURVIVED** (63 − 17). Нэг мөрөнд хэд хэдэн нөхцөл байгаа (20, 48, 52, 53) үед аль дэд нөхцөлийг мутацлав гэдгийг PIT тайлангийн дараалал (bytecode дахь үсрэлтийн дараалал) болон тестийн оролтоор тулгаж тодорхойлсон.

> **Тэмдэглэл — "replaced … check with true/false".** PIT-ийн `RemoveConditional` оператор нь bytecode-ийн үсрэлтийг (`if… goto`) өөрчилдөг: *true* хувилбар нь үсрэлтийг устгаж дараагийн мөр рүү урсгадаг, *false* нь үргэлж үсэрдэг. `if (a && b) return X;` хэлбэрт javac нөхцөлийг урвуулж (`if (!a) goto next`) бичдэг тул *true* = «дэд нөхцөл үргэлж үнэн». Харин `a || b || c`-ийн эхний операндууд урвуулагдахгүй (`if (a) goto throw`) тул 48-р мөрийн *true* хувилбар нь «`gpa < 0` шалгалт хэзээ ч ажиллахгүй» гэсэн утгатай.

| # | Мөр | Мутаци (PIT-ийн тайлбар) | Тоо | Ангилал | Үндэслэл (нэг өгүүлбэр) | Арга хэмжээ |
|---|---|---|---|---|---|---|
| 1 | 20 | changed conditional boundary (`score < 0` → `<= 0`; `score > 100` → `>= 100`) | 2 | Тест дутуу | 0 ба 100 нь хүчинтэй оноо ("F", "A") боловч мутант exception шиддэг тул зан төлөв өөрчлөгддөг — 0/100 оролт тестэд алга. | B2: `letterGrade(0)="F"`, `letterGrade(100)="A"` |
| 2 | 23, 24, 25, 26 | changed conditional boundary (`>= 90/80/70/60` → `>`) | 4 | Тест дутуу | Яг заагийн оноо доод үсэг авдаг (90 → "B") тул зан төлөв өөрчлөгддөг — заагийн утгатай тест алга. | B2: 90/89.99, 80/79.99, 70/69.99, 60/59.99 |
| 3 | 23, 24, 25, 26 | removed conditional - replaced comparison check with false | 4 | Тест дутуу (сул assertion) | Тухайн салаа хэзээ ч сонгогдохгүй (95 → "B", 85 → "C" …) — зан төлөв өөрчлөгддөг ч `assertNotNull` ямар ч үсгийг хүлээн авдаг. | B1: `assertEquals("A"…"D", …)` |
| 4 | 23, 24, 25, 26 | removed conditional - replaced comparison check with true | 4 | Тест дутуу (сул assertion) | Нөхцөл үргэлж үнэн болж тухайн мөрөнд хүрсэн бүх оноо нэг үсэг авдаг (85 → "A") — `assertNotNull` анзаардаггүй. | B1 |
| 5 | 23–27 | replaced return value with "" for …::letterGrade | 5 | Тест дутуу (сул assertion) | `""` нь null биш тул `assertNotNull` давдаг, гэвч гаралт буруу. | B1 |
| 6 | 36 | Changed switch default to be first case | 1 | Тест дутуу (сул assertion) | "F" (default) дүн "A" шиг +4 авч `gpa({40})` 0.0 биш 4.0 болдог — `[0, 4]` мужид багтдаг тул баригдаагүй. | B1: `assertEquals(0.0, gpa({40}))` |
| 7 | 38, 40 | Replaced double addition with subtraction (B: `total -= 3`, D: `total -= 1`) | 2 | Тест дутуу (сул assertion) | `gpa({95,85})` 3.5 → 0.5, `gpa({75,65})` 1.5 → 0.5 болж өөрчлөгддөг ч мужид багтана (37, 39-р мөрийнх сөрөг гарсан тул алагдсан). | B1: `assertEquals(3.5 / 1.5, …)` |
| 8 | 44 | replaced double return with 0.0d for …::gpa | 1 | Тест дутуу (сул assertion) | 0.0 нь `[0, 4]` мужид багтдаг. | B1 |
| 9 | 48 | changed conditional boundary (`gpa < 0` → `<= 0`; `credits < 0` → `<= 0`) | 2 | Тест дутуу | Спецификацаар gpa = 0, credits = 0 хүчинтэй боловч мутант exception шиддэг — 0 оролт тестэд алга (`gpa > 4` → `>= 4`-ийг `(4.0, 20, true)` аль хэдийн алсан). | B2: `scholarship(0.0, 0)=0`, `(3.0, 0)=50` |
| 10 | 48 | removed conditional - replaced comparison check with true (`gpa < 0` салаа) | 1 | Тест дутуу | Сөрөг голч exception-гүй хүлээн авагдана — спецификацаас зөрдөг ч сөрөг gpa-тай тест алга. | B2: `assertThrows(scholarship(-0.01, 10))` |
| 11 | 51 | removed conditional - replaced equality check with false / with true | 2 | Тест дутуу (сул assertion) | *false*: зөрчлийг үл тоож `(4.0, 20, true)` → 100; *true*: үргэлж 0 — хоёулаа `[0, 100]`-д багтана. | B1: `assertEquals(0, …true)`, `assertEquals(100, (3.9, 16))` |
| 12 | 52, 53, 54 | replaced int return with 0 for …::scholarship (100 / 70 / 50 → 0) | 3 | Тест дутуу (сул assertion) | 0 нь `[0, 100]` мужид багтдаг. | B1 |
| 13 | 52, 53, 54 | removed conditional - replaced comparison check with false | 5 | Тест дутуу (сул assertion) | Дүрэм хэзээ ч биелэхгүй, оюутан доод шат руу унадаг (`(3.9,16)` → 70, `(3.5,13)` → 50, `(3.1,5)` → 0) — муж шалгалт барихгүй. | B1 |
| 14 | 54 | removed conditional - replaced comparison check with true | 1 | Тест дутуу (сул assertion) | Үргэлж 50 буцаадаг тул `(2.0, 1)` 0 биш 50 болно. | B1 |
| 15 | 52, 53 | removed conditional - replaced comparison check with true (`&&`-ийн нэг операнд) | 4 | Тест дутуу (оролтын хослол) | Нэг нөхцөл үргэлж үнэн болж зөвхөн нөгөө нь шийддэг — starter-ийн бүх оролтод хоёр нөхцөл хамт үнэн/хамт худал тул «gpa хангасан, credits дутуу» (эсвэл эсрэгээр) тохиолдол алга. | B2: `(3.79,15)=70`, `(3.8,14)=70`, `(3.39,12)=50`, `(3.4,11)=50` |
| 16 | 52, 53, 54 | changed conditional boundary (`gpa >= 3.8`, `credits >= 15`, `gpa >= 3.4`, `credits >= 12`, `gpa >= 3.0` → `>`) | 5 | Тест дутуу | Яг заагийн оюутан (`3.8/15`, `3.4/12`, `3.0`) нэг шат доогуур тэтгэлэг авна — заагийн оролт алга. | B2: `(3.8,15)=100`, `(3.4,12)=70`, `(3.0,0)=50` |
| | | **Нийт** | **46** | | | |

**Ангиллын дүн:** Тест дутуу — **46** (үүнээс сул assertion-оос 28 → B1, зааг/оролтын хослол дутуугаас 18 → B2) · Equivalent — **0**.

**Яагаад equivalent алга?** Мутант бүрийн хувьд спецификацын дагуу өөр гаралт (эсвэл exception) өгөх оролтыг дээрх «Арга хэмжээ» баганад нэрлэсэн — ийм оролт олдож байгаа бол мутант equivalent байж чадахгүй. Хамгийн «сэжигтэй» нь 36-р мөрийн switch мутант байсан (string switch нь bytecode-д `hashCode` ба индексийн хоёр switch болдог) — PIT индексийн switch-ийг мутацласан тул "F" дүн "A"-гийн салаа руу орж +4 авдаг, өөрөөр хэлбэл бодит алдаа.

## Хэсэг B: Тестүүдээ хүчтэй болгох

### B1 — Assertion-уудыг яг утгатай болгох

Оролтуудыг **огт өөрчлөөгүй** — зөвхөн oracle-ийг сул шалгалтаас яг утга руу шилжүүлсэн (`ScholarshipCalculatorTest.java`):

| Тест | Starter (сул) | B1 (яг утга) |
|---|---|---|
| `letterGrade_returnsExactGradeForAllRanges` | `assertNotNull(letterGrade(95))` … ×5 | `assertEquals("A", letterGrade(95))`, `"B"`←85, `"C"`←75, `"D"`←65, `"F"`←30 |
| `gpa_returnsExactAverage` | `assertTrue(g >= 0 && g <= 4)` ×3 | `assertEquals(3.5, gpa({95,85}))`, `1.5`←{75,65}, `0.0`←{40} (`EPS = 1e-9`) |
| `scholarship_returnsExactPercent` | `assertTrue(s >= 0 && s <= 100)` ×5 | `assertEquals(100, (3.9,16))`, `70`←(3.5,13), `50`←(3.1,5), `0`←(2.0,1), `0`←(4.0,20,true) |

```bash
mvn test-compile org.pitest:pitest-maven:mutationCoverage 2>&1 | tee results/pit-B1.txt
```

`results/pit-B1.txt`:

```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 45 (71%)
>> Mutations with no coverage 0. Test strength 71%
>> Ran 82 tests (1.3 tests per mutation)
```

**Ажиглалт.** Тестийн тоо, оролт, Line Coverage (25/25) огт өөрчлөгдөөгүй атал **Killed 17 → 45 (+28)** — A хүснэгтэд «сул assertion» гэж ангилсан 28 мутант яг тэр чигээрээ алагдсан (36-р мөрийн switch мутантыг `gpa({40}) == 0.0` алсан нь «F»-ийн +4 бодит алдаа гэдгийг баталсан). Үлдсэн **18** мутант бүгд boundary (13) эсвэл `&&`/`||`-ийн нэг операндыг устгасан RemoveConditional (5) — эдгээрийг ямар ч assertion барьж чадахгүй, учир нь starter-ийн оролтууд заагаас хол, хоёр нөхцөл үргэлж хамт үнэн/худал байдаг. Өөрөөр хэлбэл B1 «юуг шалгах вэ»-г, B2 «ямар оролтоор шалгах вэ»-г засна.

### B2 — Зааг утгын тестүүд нэмэх

B1-ийн тестүүдийг хэвээр үлдээж дараах тестүүдийг нэмсэн (`@ParameterizedTest` + `@CsvSource` — мөр бүр тусдаа тест болж тайланд нэрээрээ гарна):

| Шинэ тест | Оролтууд | Алах ёстой мутант (A хүснэгтийн #) |
|---|---|---|
| `letterGrade_boundaries` (10) | `100→A, 90→A, 89.99→B, 80→B, 79.99→C, 70→C, 69.99→D, 60→D, 59.99→F, 0→F` | #1, #2 |
| `letterGrade_justOutsideRange_throw` (2) | `-0.01`, `100.01` → exception | (хамгаалалт — `<`/`>` зааг) |
| `gpa_eachLetterGrade` (5) | switch-ийн салаа бүр ганц дүнгээр: `95→4.0, 85→3.0, 75→2.0, 65→1.0, 40→0.0` | #6, #7 (давхар баталгаа) |
| `gpa_allGradesAtBoundaries` | `{100,90,80,70,60,0} → 14/6`, `{89.99,79.99,69.99,59.99} → 6/4` | #2 (gpa-гаар дамжуулан) |
| `scholarship_boundaries` (11) | `3.8/15→100, 3.79/15→70, 3.8/14→70, 3.4/12→70, 3.39/12→50, 3.4/11→50, 3.0/0→50, 2.99/0→0, 4.0/15→100, 4.0/0→50, 0.0/0→0` | #9, #15, #16 |
| `scholarship_violation_alwaysZero` | `(3.8,15,true)→0`, `(3.0,0,true)→0` | #11 (зааг дээр ч зөрчил давамгайлна) |
| `scholarship_justOutsideRange_throw` (3) | `gpa −0.01`, `gpa 4.01`, `credits −1` → exception | #10 |

Зарчим: заагийн утга бүрийг **хоёр талаас нь** (зааг дээр / яг доор) шалгаж, `&&`-тэй дүрэмд нэг нөхцөлийг зааг дээр/доор байлгахдаа **нөгөөг нь хангасан** байлгасан — ингэж байж `>=` → `>` ба «нэг операндыг устгах» мутант хоёулаа өөр гаралт өгнө.

```bash
mvn test-compile org.pitest:pitest-maven:mutationCoverage 2>&1 | tee results/pit-B2.txt
mvn clean verify 2>&1 | tee results/mvn-verify-final.txt
cp target/site/jacoco/jacoco.csv results/jacoco-final.csv
```

`results/pit-B2.txt` (эцсийн):

```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 63 (100%)
>> Mutations with no coverage 0. Test strength 100%
>> Ran 204 tests (3.24 tests per mutation)
```

![PIT — эцсийн (B2)](screenshots/pit-B2.png)

`results/mvn-verify-final.txt`: `Tests run: 39, Failures: 0, Errors: 0, Skipped: 0`, BUILD SUCCESS · `results/jacoco-final.csv`: `LINE_MISSED 0, LINE_COVERED 25`, `BRANCH_MISSED 0, BRANCH_COVERED 41` → Line 25/25, **Branch 41/41** (starter-т 38/41 байсан — дутуу 3 салаа: 48-р мөрийн `gpa < 0` үнэн, 52-р мөрийн `credits >= 15` худал, 53-р мөрийн `credits >= 12` худал; B2-ийн `-0.01`, `(3.8,14)`, `(3.4,11)` оролтууд дайрсан)

![JaCoCo — эцсийн](screenshots/jacoco-final.png)

### Хэмжилтийн явц

| Хэмжилт | Файл | JUnit тест | Line Coverage | Killed | Mutation Coverage | Test strength |
|---|---|---|---|---|---|---|
| Эхлэл (starter) | `results/pit-start.txt` | 6 | 25/25 (100%) | 17 / 63 | **27%** | 27% |
| B1 (яг утгын assertion) | `results/pit-B1.txt` | 6 | 25/25 (100%) | 45 / 63 | **71%** | 71% |
| B2 (зааг утга) — эцсийн | `results/pit-B2.txt` | 39 | 25/25 (100%) | 63 / 63 | **100%** | 100% |

Зорилт (≥ 85%) биелсэн — амьд мутант үлдээгүй тул equivalent гэж хасах зүйл алга, Test Strength = Mutation Coverage = 100%. Line Coverage гурван хэмжилтэд **ижил 100%** байхад mutation score 27 → 71 → 100% өссөн нь хамралт тестийн чанарыг хэмждэггүйг хамгийн тод харуулж байна.

## Хэсэг C: Гараар нэг мутант — PIT-гүйгээр

### C1 — `gpa >= 3.8` → `gpa > 3.8` (52-р мөр)

```bash
sed -i '52s/gpa >= 3.8/gpa > 3.8/' src/main/java/mn/edu/must/sqat/ScholarshipCalculator.java
#   52:        if (gpa > 3.8 && credits >= 15) return 100;
mvn test 2>&1 | tee results/mvn-test-manual-mutant.txt
git restore src/main          # мутацитай кодыг commit хийгээгүй
git diff --stat src/main      # хоосон — Starter-тэй ижил
```

`results/mvn-test-manual-mutant.txt`:

```
[ERROR] Tests run: 39, Failures: 1, Errors: 0, Skipped: 0, Time elapsed: 0.215 s <<< FAILURE! -- in mn.edu.must.sqat.ScholarshipCalculatorTest
[ERROR] mn.edu.must.sqat.ScholarshipCalculatorTest.scholarship_boundaries(double, int, int)[1] -- Time elapsed: 0.008 s <<< FAILURE!
org.opentest4j.AssertionFailedError: expected: <100> but was: <70>
	at mn.edu.must.sqat.ScholarshipCalculatorTest.scholarship_boundaries(ScholarshipCalculatorTest.java:135)
[ERROR]   ScholarshipCalculatorTest.scholarship_boundaries:135 expected: <100> but was: <70>
[ERROR] Tests run: 39, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

**Унасан тест:** `ScholarshipCalculatorTest.scholarship_boundaries` — `[1]` мөр `scholarship(3.8, 15, false) = 100`, алдааны мөр `ScholarshipCalculatorTest.java:135` → `expected: <100> but was: <70>`. 39 тестээс зөвхөн **1** нь унасан: яг `gpa = 3.8` ба `credits >= 15` гэсэн оролт B2-ийн энэ мөрөнд л байгаа (B1-ийн `(3.9, 16)` нь 3.9 > 3.8 тул мутантын дор ч 100 авна, `(3.8, 15, true)` зөрчлийн улмаас 0-ээр түрүүлж гардаг). Энэ нь PIT-ийн 52-р мөрийн *changed conditional boundary* мутанттай яг ижил — B1 дээр SURVIVED байсан тэр мутантыг B2-ийн зааг тест гараар ч, PIT-ээр ч алж байна.

### C2 — Өөрийн зохиосон EQUIVALENT мутант

40-р мөрөнд `case "D"`-ийн `break`-ийг устгав:

```java
// эх                                      // мутант
case "D": total += 1; break;               case "D": total += 1;
default:  break;                           default:  break;
```

```bash
sed -i '40s/case "D": total += 1; break;/case "D": total += 1;/' src/main/java/mn/edu/must/sqat/ScholarshipCalculator.java
mvn test 2>&1 | tee results/mvn-test-equivalent-mutant.txt   # Tests run: 39, Failures: 0 — BUILD SUCCESS
git restore src/main
```

**Яагаад ямар ч тест барихгүй вэ:** `break` устсан тул "D" дүн `default` салаа руу «урсан ордог» боловч `default` дотор зөвхөн `break` байдаг — `total` ба удирдлагын урсгал ямар ч оролтод эх кодтой бит бүрээрээ ижил. Ялгаатай гаралт өгөх оролт **оршин байдаггүй** тул энэ мутантыг 100% хүчтэй багц ч (эцсийн 39 тест бүгд давсан) алж чадахгүй — энэ бол «тест дутуу» биш, жинхэнэ equivalent мутант бөгөөд mutation score-оос хасагдах ёстой.

## Дүгнэлт

Хамралт (line/branch) нь тест кодын аль хэсгийг **гүйцэтгэсэн**-ийг хэмждэг бол mutation score нь кодонд алдаа орвол тест үүнийг **илрүүлж чадах** эсэхийг хэмждэг — эхнийх нь шаардлагатай боловч хангалттай нөхцөл биш. Энэ лабд Line Coverage гурван хэмжилтэд тогтмол 100% (25/25) байхад mutation score 27% → 71% → 100% болсон нь хоёр хэмжүүр бие биеэсээ үл хамааран өөрчлөгддөгийг тоогоор баталсан. B1 oracle-ийн сул байдлыг (юуг шалгах), B2 оролтын сул байдлыг (ямар утгаар шалгах) засаж, хоёр төрлийн дутагдал өөр өөр мутантаар — *replaced return value / removed conditional* ба *changed conditional boundary* — илэрдэг нь харагдсан. Mutation testing-ийн үнэ нь тооцооллын зардал (63 мутант, 204 удаагийн тест ажиллуулалт) ба equivalent мутантыг хүн гараар шинжлэх хэрэгцээ: C2 шиг мутантыг ямар ч тест алахгүй тул 100% хүрэхгүй байх нь заавал тестийн буруу биш. AI-гаар тест бичүүлэхэд AI ихэвчлэн кодын **одоогийн** зан төлөвийг хуулж бичдэг, хамралтыг хурдан 100% болгодог ч `assertNotNull`, муж шалгалт, заагаас хол оролт зэрэг яг энэ starter-ийн сул талуудыг давтах эрсдэлтэй — хамралтын тоо ийм тестийг «төгс» мэт харуулна. Тиймээс AI-ийн тестийг mutation score-оор шалгаж, амьд мутант бүрийг «тест дутуу / equivalent» гэж хүн өөрөө ангилах нь тестийн бодит хүчийг баталгаажуулах хамгийн найдвартай арга юм. Амьд мутант нь «энэ өөрчлөлтийг алах тест бич» гэсэн тодорхой, шалгагдах даалгавар болдог тул AI-тай давтан ажиллахад ч тохиромжтой хэмжүүр болно. Гэхдээ oracle (хүлээгдэж буй утга) нь кодоос биш спецификациас ирэх ёстой — эс бөгөөс AI буруу кодын зан төлөвийг «зөв» гэж батлах тест бичиж, mutation score өндөр ч алдааг хамгаалсан багц үүснэ.

## Репогийн бүтэц

```
pom.xml, .gitignore                          # starter-тэй ижил
src/main/java/.../ScholarshipCalculator.java # starter-тэй ЯГ ижил (git diff a667470 -- src/main хоосон)
src/test/java/.../ScholarshipCalculatorTest.java  # B1 (яг утга) + B2 (зааг утга) — 39 тест
results/mvn-verify-start.txt, jacoco-start.csv    # эхний JaCoCo хэмжилт
results/pit-start.txt                        # 63 / 17 (27%)
results/pit-B1.txt                           # 63 / 45 (71%)
results/pit-B2.txt                           # 63 / 63 (100%) — эцсийн
results/mvn-verify-final.txt, jacoco-final.csv    # эцсийн JaCoCo (Branch 41/41)
results/mvn-test-manual-mutant.txt           # C1 — gpa > 3.8
results/mvn-test-equivalent-mutant.txt       # C2 — break устгасан equivalent мутант
screenshots/                                 # jacoco-start, pit-start, pit-B2, jacoco-final
```

Шалгах: `git clone … && cd … && mvn test-compile org.pitest:pitest-maven:mutationCoverage` → `>> Generated 63 mutations Killed 63 (100%)`.
