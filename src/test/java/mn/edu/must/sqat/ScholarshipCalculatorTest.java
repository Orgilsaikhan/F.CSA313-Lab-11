package mn.edu.must.sqat;

// ЛАБ 11 — тестийн багц (starter-ийн СУЛ багцаас хүчтэй болгосон).
// B1: assertNotNull / assertTrue(муж) гэсэн сул шалгалтуудыг ЯГ УТГЫН
//     assertEquals болгосон. Оролтууд starter-тэй ижил — зөвхөн oracle өөрчлөгдсөн.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    private static final double EPS = 1e-9;

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ---- letterGrade ----

    @Test
    void letterGrade_returnsExactGradeForAllRanges() {
        // B1: "ямар нэг юм буцаана" биш — ЯГ тухайн үсгийг буцаана
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    @Test
    void letterGrade_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
    }

    // ---- gpa ----

    @Test
    void gpa_returnsExactAverage() {
        // B1: [0, 4] муж биш — ЯГ голч
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), EPS); // (A4 + B3) / 2
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), EPS); // (C2 + D1) / 2
        assertEquals(0.0, calc.gpa(new double[]{40}), EPS);     // F0
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
    }

    // ---- scholarship ----

    @Test
    void scholarship_returnsExactPercent() {
        // B1: [0, 100] муж биш — дүрэм бүрийн ЯГ хувь
        assertEquals(100, calc.scholarship(3.9, 16, false));
        assertEquals(70, calc.scholarship(3.5, 13, false));
        assertEquals(50, calc.scholarship(3.1, 5, false));
        assertEquals(0, calc.scholarship(2.0, 1, false));
        assertEquals(0, calc.scholarship(4.0, 20, true)); // зөрчилтэй -> 0
    }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
    }
}
