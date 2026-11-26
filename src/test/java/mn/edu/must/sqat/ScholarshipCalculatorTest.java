package mn.edu.must.sqat;

// ЛАБ 11 — тестийн багц (starter-ийн СУЛ багцаас хүчтэй болгосон).
// B1: assertNotNull / assertTrue(муж) гэсэн сул шалгалтуудыг ЯГ УТГЫН
//     assertEquals болгосон. Оролтууд starter-тэй ижил — зөвхөн oracle өөрчлөгдсөн.
// B2: зааг утгын тестүүд — letterGrade-ийн 90/80/70/60 заагийн хоёр тал, 0 ба 100,
//     gpa-гийн switch-ийн бүх үсгэн дүн, scholarship-ийн 3.8/15, 3.4/12, 3.0 заагууд
//     ба оролтын хязгаар (gpa 0 ба 4, credits 0).

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    private static final double EPS = 1e-9;

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ================= letterGrade =================

    @Test
    void letterGrade_returnsExactGradeForAllRanges() {
        // B1: "ямар нэг юм буцаана" биш — ЯГ тухайн үсгийг буцаана
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    // B2: заагийн утга ба түүнээс яг доорх утга — ">=" -> ">" мутантыг алана
    @ParameterizedTest(name = "letterGrade({0}) = {1}")
    @CsvSource({
            "100,   A",   // хүчинтэй мужийн дээд хязгаар (score > 100 -> >= 100)
            "90,    A",
            "89.99, B",
            "80,    B",
            "79.99, C",
            "70,    C",
            "69.99, D",
            "60,    D",
            "59.99, F",
            "0,     F"    // хүчинтэй мужийн доод хязгаар (score < 0 -> <= 0)
    })
    void letterGrade_boundaries(double score, String expected) {
        assertEquals(expected, calc.letterGrade(score));
    }

    @Test
    void letterGrade_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
    }

    // B2: мужаас яг гадуурх утга
    @ParameterizedTest(name = "letterGrade({0}) throws")
    @ValueSource(doubles = {-0.01, 100.01})
    void letterGrade_justOutsideRange_throw(double score) {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(score));
    }

    // ================= gpa =================

    @Test
    void gpa_returnsExactAverage() {
        // B1: [0, 4] муж биш — ЯГ голч
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), EPS); // (A4 + B3) / 2
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), EPS); // (C2 + D1) / 2
        assertEquals(0.0, calc.gpa(new double[]{40}), EPS);     // F0
    }

    // B2: switch-ийн салаа бүрийг ганц дүнгээр тусад нь — case бүрийн жин
    @ParameterizedTest(name = "gpa([{0}]) = {1}")
    @CsvSource({
            "95, 4.0",   // A
            "85, 3.0",   // B
            "75, 2.0",   // C
            "65, 1.0",   // D
            "40, 0.0"    // F -> default
    })
    void gpa_eachLetterGrade(double score, double expected) {
        assertEquals(expected, calc.gpa(new double[]{score}), EPS);
    }

    @Test
    void gpa_allGradesAtBoundaries() {
        // B2: бүх үсэг заагийн утгаараа: (4 + 4 + 3 + 2 + 1 + 0) / 6
        assertEquals(14.0 / 6, calc.gpa(new double[]{100, 90, 80, 70, 60, 0}), EPS);
        // заагаас яг доор: (3 + 2 + 1 + 0) / 4
        assertEquals(6.0 / 4, calc.gpa(new double[]{89.99, 79.99, 69.99, 59.99}), EPS);
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
    }

    // ================= scholarship =================

    @Test
    void scholarship_returnsExactPercent() {
        // B1: [0, 100] муж биш — дүрэм бүрийн ЯГ хувь
        assertEquals(100, calc.scholarship(3.9, 16, false));
        assertEquals(70, calc.scholarship(3.5, 13, false));
        assertEquals(50, calc.scholarship(3.1, 5, false));
        assertEquals(0, calc.scholarship(2.0, 1, false));
        assertEquals(0, calc.scholarship(4.0, 20, true)); // зөрчилтэй -> 0
    }

    // B2: дүрэм бүрийн заагт нөгөө нөхцөлийг ХАНГАСАН байхад зөвхөн нэгийг нь зааг дээр/доор
    @ParameterizedTest(name = "scholarship({0}, {1}, false) = {2}")
    @CsvSource({
            "3.8,  15, 100",   // 100%-ийн зааг: хоёул яг зааг дээр
            "3.79, 15, 70",    // gpa заагаас доор, credits хангасан
            "3.8,  14, 70",    // gpa хангасан, credits заагаас доор
            "3.4,  12, 70",    // 70%-ийн зааг
            "3.39, 12, 50",
            "3.4,  11, 50",
            "3.0,  0,  50",    // 50%-ийн зааг + credits доод хязгаар 0
            "2.99, 0,  0",
            "4.0,  15, 100",   // gpa дээд хязгаар 4
            "4.0,  0,  50",
            "0.0,  0,  0"      // gpa доод хязгаар 0 ба credits 0 — exception БИШ
    })
    void scholarship_boundaries(double gpa, int credits, int expected) {
        assertEquals(expected, calc.scholarship(gpa, credits, false));
    }

    @Test
    void scholarship_violation_alwaysZero() {
        assertEquals(0, calc.scholarship(3.8, 15, true));
        assertEquals(0, calc.scholarship(3.0, 0, true));
    }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
    }

    // B2: оролтын хязгаараас яг гадуур
    @ParameterizedTest(name = "scholarship({0}, {1}, false) throws")
    @CsvSource({
            "-0.01, 10",   // gpa < 0
            "4.01,  10",   // gpa > 4
            "3.0,   -1"    // credits < 0
    })
    void scholarship_justOutsideRange_throw(double gpa, int credits) {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(gpa, credits, false));
    }
}
