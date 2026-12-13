package com.studentanalyzer;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xddf.usermodel.chart.*;
import org.apache.poi.xssf.usermodel.*;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Предназначен для формирования и сохранения отчёта
 * об успеваемости студентов в Excel-файл.
 */
public class ExcelWriter {
    /**
     * Формирует Excel-отчёт с результатами анализа успеваемости студентов.
     * Создаёт листы со статистикой и списками студентов,
     * а также диаграмму распределения оценок.
     *
     * @param outputPath путь для сохранения Excel-файла
     * @param students список всех студентов
     * @param analyzer объект с результатами анализа успеваемости
     * @throws IOException если произошла ошибка при записи файла
     */
    public static void writeReport(
            String outputPath,
            List<Student> students,
            PerformanceAnalyzer analyzer
    ) throws IOException {

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet statisticsSheet =
                    workbook.createSheet("Статистика");
            XSSFSheet listsSheet =
                    workbook.createSheet("Списки студентов");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(
                    VerticalAlignment.CENTER);
            headerStyle.setFillForegroundColor(
                    IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(
                    FillPatternType.SOLID_FOREGROUND);


            Row titleRow = statisticsSheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(
                    "РЕЗУЛЬТАТЫ УСПЕВАЕМОСТИ ГРУППЫ");
            titleCell.setCellStyle(headerStyle);

            statisticsSheet.addMergedRegion(
                    new CellRangeAddress(0, 0, 0, 2));

            String[] names = {
                    "Всего студентов",
                    "Отличники",
                    "Хорошисты",
                    "Троечники",
                    "Не допущены",
                    "Средний балл",
                    "Максимальная оценка"
            };
            double[] values = {
                    students.size(),
                    analyzer.getExcellentCount(),
                    analyzer.getGoodCount(),
                    analyzer.getSatisfactoryCount(),
                    analyzer.getNotAdmittedCount(),
                    analyzer.getAverageGrade(),
                    analyzer.getMaxGrade()
            };
            CellStyle averageStyle = workbook.createCellStyle();

            DataFormat format = workbook.createDataFormat();
            averageStyle.setDataFormat(format.getFormat("0.00"));

            for (int i = 0; i < names.length; i++) {
                Row row = statisticsSheet.createRow(i + 2);
                row.createCell(0).setCellValue(names[i]);

                Cell valueCell = row.createCell(1);
                valueCell.setCellValue(values[i]);

                if (i == 5) {
                    valueCell.setCellStyle(averageStyle);
                }
            }

            CellStyle chartHeaderStyle = workbook.createCellStyle();

            Font chartHeaderFont = workbook.createFont();
            chartHeaderFont.setBold(true);
            chartHeaderFont.setFontHeightInPoints((short) 12);
            chartHeaderStyle.setFillForegroundColor(
                    IndexedColors.LIGHT_ORANGE.getIndex()
            );

            chartHeaderStyle.setFillPattern(
                    FillPatternType.SOLID_FOREGROUND
            );

            chartHeaderStyle.setAlignment(
                    HorizontalAlignment.CENTER
            );

            chartHeaderStyle.setVerticalAlignment(
                    VerticalAlignment.CENTER
            );
            chartHeaderStyle.setBorderBottom(
                    BorderStyle.THIN
            );

            chartHeaderStyle.setBorderTop(
                    BorderStyle.THIN
            );

            chartHeaderStyle.setBorderLeft(
                    BorderStyle.THIN
            );

            chartHeaderStyle.setBorderRight(
                    BorderStyle.THIN
            );

            Row chartHeader = statisticsSheet.createRow(10);

            Cell categoryCell = chartHeader.createCell(0);
            categoryCell.setCellValue("Категория");
            categoryCell.setCellStyle(chartHeaderStyle);

            Cell countCell = chartHeader.createCell(1);
            countCell.setCellValue("Количество");
            countCell.setCellStyle(chartHeaderStyle);
            chartHeader.setHeightInPoints(25);

            String[] categories = {
                    "Отличники",
                    "Хорошисты",
                    "Троечники",
                    "Не допущены"
            };
            int[] counts = {
                    analyzer.getExcellentCount(),
                    analyzer.getGoodCount(),
                    analyzer.getSatisfactoryCount(),
                    analyzer.getNotAdmittedCount()
            };
            for (int i = 0; i < categories.length; i++) {
                Row row = statisticsSheet.createRow(i + 11);
                row.createCell(0).setCellValue(categories[i]);
                row.createCell(1).setCellValue(counts[i]);
            }
            XSSFDrawing drawing =
                    statisticsSheet.createDrawingPatriarch();
            XSSFClientAnchor anchor =
                    drawing.createAnchor(0, 0, 0, 0,
                            3, 0, 12, 18);
            XSSFChart chart = drawing.createChart(anchor);
            chart.setTitleText("Распределение студентов по оценкам");
            chart.setTitleOverlay(false);
            XDDFChartLegend legend = chart.getOrAddLegend();
            legend.setPosition(LegendPosition.BOTTOM);

            XDDFCategoryAxis categoryAxis =
                    chart.createCategoryAxis(AxisPosition.BOTTOM);

            categoryAxis.setTitle("Категории студентов");

            XDDFValueAxis valueAxis =
                    chart.createValueAxis(AxisPosition.LEFT);

            valueAxis.setTitle("Количество студентов");
            valueAxis.setCrosses(AxisCrosses.AUTO_ZERO);

            XDDFDataSource<String> categoryData =
                    XDDFDataSourcesFactory.fromStringCellRange(
                            statisticsSheet,
                            new CellRangeAddress(11, 14, 0, 0));

            XDDFNumericalDataSource<Double> valueData =
                    XDDFDataSourcesFactory.fromNumericCellRange(
                            statisticsSheet,
                            new CellRangeAddress(11, 14, 1, 1));

            XDDFChartData data = chart.createData(
                    ChartTypes.BAR, categoryAxis, valueAxis);

            ((XDDFBarChartData) data).setBarDirection(
                    BarDirection.COL);

            ((XDDFBarChartData) data).setBarGrouping(
                    BarGrouping.CLUSTERED);

            XDDFChartData.Series series =
                    data.addSeries(categoryData, valueData);

            series.setTitle("Количество студентов", null);

            chart.plot(data);
            Row listHeader = listsSheet.createRow(0);

            String[] headers = {
                    "Оценка 5",
                    "Оценка 4",
                    "Оценка 3",
                    "Не допущены"
            };

            for (int i = 0; i < headers.length; i++) {
                Cell cell = listHeader.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            writeStudentList(listsSheet, 0,
                    analyzer.getExcellentStudents());
            writeStudentList(listsSheet, 1,
                    analyzer.getGoodStudents());
            writeStudentList(listsSheet, 2,
                    analyzer.getSatisfactoryStudents());
            writeStudentList(listsSheet, 3,
                    analyzer.getNotAdmittedStudents());

            for (int i = 0; i < 4; i++) {
                listsSheet.autoSizeColumn(i);
            }
            statisticsSheet.autoSizeColumn(0);
            statisticsSheet.autoSizeColumn(1);

            try (FileOutputStream output =
                         new FileOutputStream(outputPath)) {

                workbook.write(output);
            }
        }
    }
    /**
     * Записывает список студентов в указанный столбец листа Excel.
     *
     * @param sheet лист Excel, в который записываются данные
     * @param column номер столбца для записи
     * @param students список студентов для добавления
     */
    private static void writeStudentList(
            Sheet sheet,
            int column,
            List<Student> students
    ) {

        for (int i = 0; i < students.size(); i++) {

            Row row = sheet.getRow(i + 1);

            if (row == null) {
                row = sheet.createRow(i + 1);
            }

            row.createCell(column).setCellValue(
                    students.get(i).getFullName());
        }
    }
}
