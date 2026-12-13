
package com.studentanalyzer;

import java.util.ArrayList;
import java.util.List;

/**
 * Выполняет анализ успеваемости студентов учебной группы.
 * Определяет количество студентов в каждой категории,
 * средний балл и максимальную оценку.
 */
public class PerformanceAnalyzer {

    private final List<Student> excellentStudents = new ArrayList<>();
    private final List<Student> goodStudents = new ArrayList<>();
    private final List<Student> satisfactoryStudents = new ArrayList<>();
    private final List<Student> notAdmittedStudents = new ArrayList<>();

    private double averageGrade;
    private int maxGrade;

    /**
     * Создаёт анализатор и выполняет анализ переданного списка студентов.
     *
     * @param students список студентов для анализа
     */
    public PerformanceAnalyzer(List<Student> students) {

        int totalGrades = 0;
        int admittedCount = 0;

        for (Student student : students) {
            Integer grade = student.getGrade();

            if (grade == null) {
                notAdmittedStudents.add(student);
                continue;
            }

            totalGrades += grade;
            admittedCount++;

            switch (grade) {
                case 5 -> excellentStudents.add(student);
                case 4 -> goodStudents.add(student);
                case 3 -> satisfactoryStudents.add(student);
            }

            if (grade > maxGrade) {
                maxGrade = grade;
            }
        }

        if (admittedCount > 0) {
            averageGrade = (double) totalGrades / admittedCount;
        } else {
            averageGrade = 0;
        }
    }

    /** @return количество отличников */
    public int getExcellentCount() {
        return excellentStudents.size();
    }

    /** @return количество хорошистов */
    public int getGoodCount() {
        return goodStudents.size();
    }

    /** @return количество троечников */
    public int getSatisfactoryCount() {
        return satisfactoryStudents.size();
    }

    /** @return количество недопущенных студентов */
    public int getNotAdmittedCount() {
        return notAdmittedStudents.size();
    }

    /** @return средний балл допущенных студентов */
    public double getAverageGrade() {
        return averageGrade;
    }

    /** @return максимальная оценка */
    public int getMaxGrade() {
        return maxGrade;
    }

    /** @return список отличников */
    public List<Student> getExcellentStudents() {
        return excellentStudents;
    }

    /** @return список хорошистов */
    public List<Student> getGoodStudents() {
        return goodStudents;
    }

    /** @return список троечников */
    public List<Student> getSatisfactoryStudents() {
        return satisfactoryStudents;
    }

    /** @return список недопущенных студентов */
    public List<Student> getNotAdmittedStudents() {
        return notAdmittedStudents;
    }
}
