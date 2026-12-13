
package com.studentanalyzer;

/**
 * Представляет студента и информацию о его успеваемости.
 * Содержит ФИО студента, оценку и методы для определения
 * допуска к экзамену и статуса успеваемости.
 */
public class Student {

    private String fullName;
    private Integer grade;

    /**
     * Создаёт объект студента.
     *
     * @param fullName ФИО студента
     * @param grade оценка студента или null, если студент не допущен
     */
    public Student(String fullName, Integer grade) {
        this.fullName = fullName;
        this.grade = grade;
    }

    /**
     * Возвращает ФИО студента.
     *
     * @return полное имя студента
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Возвращает оценку студента.
     *
     * @return оценка или null, если студент не допущен
     */
    public Integer getGrade() {
        return grade;
    }

    /**
     * Проверяет, допущен ли студент к экзамену.
     *
     * @return true, если оценка указана, иначе false
     */
    public boolean isAdmitted() {
        return grade != null;
    }

    /**
     * Определяет категорию успеваемости студента.
     *
     * @return статус студента: отличник, хорошист,
     * троечник, не допущен или некорректная оценка
     */
    public String getStatus() {
        if (grade == null) {
            return "Не допущен";
        }
        switch (grade) {
            case 5:
                return "Отличник";
            case 4:
                return "Хорошист";
            case 3:
                return "Троечник";
            default:
                return "Некорректная оценка";
        }
    }
}
