package com.studentanalyzer;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PerformanceAnalyzerTest {

    @Test
    void shouldCountStudentsByCategories() {
        List<Student> students = Arrays.asList(
                new Student("Иванов Иван", 5),
                new Student("Петров Петр", 4),
                new Student("Сидоров Сидор", 3),
                new Student("Козлов Алексей", null)
        );

        PerformanceAnalyzer analyzer = new PerformanceAnalyzer(students);

        assertEquals(1, analyzer.getExcellentCount());
        assertEquals(1, analyzer.getGoodCount());
        assertEquals(1, analyzer.getSatisfactoryCount());
        assertEquals(1, analyzer.getNotAdmittedCount());
    }

    @Test
    void shouldCalculateAverageGrade() {
        List<Student> students = Arrays.asList(
                new Student("Иванов Иван", 5),
                new Student("Петров Петр", 4),
                new Student("Сидоров Сидор", 3),
                new Student("Козлов Алексей", null)
        );

        PerformanceAnalyzer analyzer = new PerformanceAnalyzer(students);

        assertEquals(4.0, analyzer.getAverageGrade(), 0.001);
    }

    @Test
    void shouldFindMaximumGrade() {
        List<Student> students = Arrays.asList(
                new Student("Иванов Иван", 3),
                new Student("Петров Петр", 4),
                new Student("Сидоров Сидор", 5)
        );

        PerformanceAnalyzer analyzer = new PerformanceAnalyzer(students);

        assertEquals(5, analyzer.getMaxGrade());
    }

    @Test
    void shouldHandleOnlyNotAdmittedStudents() {
        List<Student> students = Arrays.asList(
                new Student("Иванов Иван", null),
                new Student("Петров Петр", null)
        );

        PerformanceAnalyzer analyzer = new PerformanceAnalyzer(students);

        assertEquals(2, analyzer.getNotAdmittedCount());
        assertEquals(0, analyzer.getAverageGrade(), 0.001);
        assertEquals(0, analyzer.getMaxGrade());
    }

    @Test
    void shouldHandleEmptyStudentList() {
        PerformanceAnalyzer analyzer = new PerformanceAnalyzer(List.of());

        assertEquals(0, analyzer.getExcellentCount());
        assertEquals(0, analyzer.getGoodCount());
        assertEquals(0, analyzer.getSatisfactoryCount());
        assertEquals(0, analyzer.getNotAdmittedCount());
        assertEquals(0, analyzer.getAverageGrade(), 0.001);
        assertEquals(0, analyzer.getMaxGrade());
    }
}
