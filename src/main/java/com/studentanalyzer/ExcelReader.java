
package com.studentanalyzer;

import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Предназначен для чтения данных о студентах из Excel-файла.
 * Проверяет структуру таблицы, корректность ФИО и оценок,
 * после чего формирует список объектов Student.
 */
public class ExcelReader {

    /**
     * Считывает сведения о студентах из указанного Excel-файла.
     *
     * Ожидается таблица с двумя столбцами: «ФИО» и «Оценка».
     * Допустимые оценки: 3, 4, 5 или статус «Не допущен».
     *
     * @param filePath путь к исходному Excel-файлу
     * @return список студентов, полученный из таблицы
     * @throws IOException если файл невозможно прочитать,
     *                     он пустой или имеет неправильную структуру
     * @throws IllegalArgumentException если обнаружены
     *                                  некорректные данные студента
     */
    public static List<Student> readStudents(String filePath)
            throws IOException {

        List<Student> students = new ArrayList<>();

        try (FileInputStream inputStream = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);

            if (sheet.getPhysicalNumberOfRows() == 0) {
                throw new IOException("Excel-файл пустой");
            }

            DataFormatter formatter = new DataFormatter();
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

            Row header = sheet.getRow(0);
            if (header == null) {
                throw new IOException("Отсутствует строка заголовков");
            }

            String nameHeader = formatter.formatCellValue(header.getCell(0)).trim();
            String gradeHeader = formatter.formatCellValue(header.getCell(1)).trim();

            if (!nameHeader.equalsIgnoreCase("ФИО") || !gradeHeader.equalsIgnoreCase("Оценка")) {
                throw new IOException("Неверный формат таблицы. " +
                        "Ожидаются столбцы ФИО и Оценка");
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String fullName = formatter.formatCellValue(row.getCell(0), evaluator).trim();
                String gradeValue = formatter.formatCellValue(row.getCell(1), evaluator).trim();

                if (fullName.isEmpty() && gradeValue.isEmpty()) {
                    continue;
                }

                if (fullName.isEmpty()) {
                    throw new IllegalArgumentException("Не указано ФИО в строке " + (i + 1));
                }

                Integer grade;

                if (gradeValue.equalsIgnoreCase("Не допущен") ||
                        gradeValue.equalsIgnoreCase("Не допущен к экзамену")) {
                    grade = null;
                } else {
                    try {
                        grade = new BigDecimal(gradeValue).intValueExact();
                    } catch (NumberFormatException | ArithmeticException e) {
                        throw new IllegalArgumentException(
                                "Некорректная оценка в строке " + (i + 1) + ": " + gradeValue);
                    }

                    if (grade < 3 || grade > 5) {
                        throw new IllegalArgumentException(
                                "Оценка должна быть 3, 4 или 5. Строка: " + (i + 1));
                    }
                }

                Student student = new Student(fullName, grade);
                students.add(student);
            }
        }

        return students;
    }
}
