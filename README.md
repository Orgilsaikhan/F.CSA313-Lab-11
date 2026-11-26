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

## Явц

- [x] Алхам 1 — Starter commit + хоёр хэмжилт (JaCoCo, PIT)
- [ ] Хэсэг A — амьд мутантуудын ангилал
- [ ] Хэсэг B — B1 (assertion) → B2 (зааг утга), тус бүр PIT хэмжилттэй
- [ ] Хэсэг C — гар мутант + өөрийн equivalent мутант
- [ ] Дүгнэлт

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
