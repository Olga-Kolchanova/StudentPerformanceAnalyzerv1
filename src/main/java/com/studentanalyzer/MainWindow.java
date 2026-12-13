package com.studentanalyzer;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.List;

/**
 * Главное окно приложения для анализа успеваемости студентов.
 * Обеспечивает выбор Excel-файлов, запуск анализа и отображение результатов.
 * Использует JavaFX для создания графического интерфейса.
 */
public class MainWindow {

    private static final Logger logger =
            LogManager.getLogger(MainWindow.class);

    private final Stage stage;

    private TextField inputField;
    private TextField outputField;
    private TextArea resultArea;

    private Button inputButton;
    private Button outputButton;
    private Button analyzeButton;

    /**
     * Создаёт главное окно приложения.
     *
     * @param stage основное окно JavaFX
     */
    public MainWindow(Stage stage) {
        this.stage = stage;

        logger.info("Открытие главного окна приложения");

        createInterface();
    }

    /**
     * Создаёт и настраивает элементы интерфейса.
     */
    private void createInterface() {

        stage.setTitle("Анализ успеваемости студентов");
        stage.setResizable(false);

        Label title = new Label(
                "АНАЛИЗ УСПЕВАЕМОСТИ СТУДЕНТОВ"
        );
        title.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #24476b;"
        );

        Label subtitle = new Label(
                "Система обработки ведомостей Excel"
        );
        subtitle.setStyle("-fx-font-size: 14px;");

        VBox header = new VBox(7, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 15, 0));

        inputField = new TextField();
        outputField = new TextField();

        inputField.setEditable(false);
        outputField.setEditable(false);

        inputButton = new Button("Выбрать файл");
        outputButton = new Button("Куда сохранить");

        HBox inputPanel = new HBox(
                10,
                new Label("Исходный файл:"),
                inputField,
                inputButton
        );
        inputPanel.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        HBox outputPanel = new HBox(
                10,
                new Label("Итоговый отчёт:"),
                outputField,
                outputButton
        );
        outputPanel.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(outputField, Priority.ALWAYS);

        VBox filePanel = new VBox(15, inputPanel, outputPanel);
        filePanel.setPadding(new Insets(15));
        filePanel.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #d0d7de;" +
                        "-fx-border-radius: 5;" +
                        "-fx-background-radius: 5;"
        );

        TitledPane fileSection = new TitledPane(
                "Работа с файлами",
                filePanel
        );
        fileSection.setCollapsible(false);

        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setStyle("-fx-font-size: 14px;");

        TitledPane resultSection = new TitledPane(
                "Результаты анализа",
                resultArea
        );
        resultSection.setCollapsible(false);
        VBox.setVgrow(resultSection, Priority.ALWAYS);

        analyzeButton = new Button("СФОРМИРОВАТЬ ОТЧЁТ");
        analyzeButton.setPrefSize(250, 45);
        analyzeButton.setStyle(
                "-fx-background-color: #24476b;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 5;"
        );

        HBox buttonPanel = new HBox(analyzeButton);
        buttonPanel.setAlignment(Pos.CENTER);
        buttonPanel.setPadding(new Insets(10, 0, 0, 0));

        VBox mainPanel = new VBox(
                15,
                header,
                fileSection,
                resultSection,
                buttonPanel
        );

        mainPanel.setPadding(new Insets(20, 25, 20, 25));
        mainPanel.setStyle("-fx-background-color: #f0f4f8;");

        inputButton.setOnAction(event -> chooseInputFile());
        outputButton.setOnAction(event -> chooseOutputFile());
        analyzeButton.setOnAction(event -> analyzeFile());

        Scene scene = new Scene(mainPanel, 750, 620);

        stage.setScene(scene);
        stage.centerOnScreen();
    }

    /**
     * Отображает главное окно.
     */
    public void show() {
        stage.show();
    }

    /**
     * Открывает диалог выбора исходного Excel-файла.
     */
    private void chooseInputFile() {

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Выбор исходного Excel-файла");

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Excel файлы (*.xlsx, *.xls)",
                        "*.xlsx", "*.xls"
                )
        );

        File file = chooser.showOpenDialog(stage);

        if (file != null) {

            inputField.setText(file.getAbsolutePath());

            File output = new File(
                    file.getParentFile(),
                    "StudentReport.xlsx"
            );

            outputField.setText(output.getAbsolutePath());

            resultArea.setText(
                    "Исходный файл выбран:\n" + file.getName()
            );

            logger.info(
                    "Выбран исходный файл: {}",
                    file.getAbsolutePath()
            );
        }
    }

    /**
     * Открывает диалог выбора места сохранения отчёта.
     */
    private void chooseOutputFile() {

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Сохранение отчёта");

        chooser.setInitialFileName("StudentReport.xlsx");

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Excel файл (*.xlsx)",
                        "*.xlsx"
                )
        );

        File file = chooser.showSaveDialog(stage);

        if (file != null) {

            String path = file.getAbsolutePath();

            if (!path.toLowerCase().endsWith(".xlsx")) {
                path += ".xlsx";
            }

            outputField.setText(path);

            logger.info(
                    "Выбран путь сохранения отчёта: {}",
                    path
            );
        }
    }

    /**
     * Проверяет введённые пути и запускает анализ данных
     * в фоновом потоке.
     */
    private void analyzeFile() {

        String inputPath = inputField.getText().trim();
        String outputPath = outputField.getText().trim();

        if (inputPath.isEmpty()) {
            showError("Сначала выберите исходный Excel-файл!");
            return;
        }

        if (outputPath.isEmpty()) {
            showError("Укажите место сохранения отчёта!");
            return;
        }

        File inputFile = new File(inputPath);
        File outputFile = new File(outputPath);

        if (!inputFile.isFile()) {
            showError("Исходный файл не найден!");
            return;
        }

        try {
            if (inputFile.getCanonicalFile().equals(
                    outputFile.getCanonicalFile())) {
                showError(
                        "Нельзя сохранять отчёт поверх исходного файла!"
                );
                return;
            }
        } catch (Exception ex) {
            logger.error("Ошибка проверки путей к файлам", ex);
            showError("Не удалось проверить пути к файлам.");
            return;
        }

        analyzeButton.setDisable(true);
        resultArea.setText("Выполняется анализ данных...");

        logger.info("Начало анализа файла: {}", inputPath);
        logger.info("Путь сохранения отчёта: {}", outputPath);

        Task<AnalysisResult> task = new Task<>() {

            @Override
            protected AnalysisResult call() throws Exception {

                List<Student> students =
                        ExcelReader.readStudents(inputPath);

                logger.info(
                        "Из Excel-файла загружено студентов: {}",
                        students.size()
                );

                if (students.isEmpty()) {
                    throw new IllegalArgumentException(
                            "В файле нет данных о студентах."
                    );
                }

                PerformanceAnalyzer analyzer =
                        new PerformanceAnalyzer(students);

                ExcelWriter.writeReport(
                        outputPath,
                        students,
                        analyzer
                );

                logger.info(
                        "Отчёт успешно создан: {}",
                        outputPath
                );

                return new AnalysisResult(students, analyzer);
            }
        };

        task.setOnSucceeded(event -> {

            analyzeButton.setDisable(false);

            AnalysisResult result = task.getValue();

            logger.info("Анализ успешно завершён");

            List<Student> students = result.students;
            PerformanceAnalyzer analyzer = result.analyzer;

            StringBuilder report = new StringBuilder();

            report.append("АНАЛИЗ УСПЕВАЕМОСТИ СТУДЕНТОВ\n\n");

            report.append("Всего студентов: ")
                    .append(students.size()).append("\n");

            report.append("Отличников: ")
                    .append(analyzer.getExcellentCount()).append("\n");

            report.append("Хорошистов: ")
                    .append(analyzer.getGoodCount()).append("\n");

            report.append("Троечников: ")
                    .append(analyzer.getSatisfactoryCount()).append("\n");

            report.append("Не допущены: ")
                    .append(analyzer.getNotAdmittedCount()).append("\n\n");

            report.append(String.format(
                    "Средний балл: %.2f%n",
                    analyzer.getAverageGrade()
            ));

            report.append("Максимальная оценка: ")
                    .append(analyzer.getMaxGrade()).append("\n\n");

            report.append("Отчёт создан\n\n");
            report.append("Файл сохранён:\n");
            report.append(outputPath);

            resultArea.setText(report.toString());

            showInformation("Отчёт успешно сформирован!");
        });

        task.setOnFailed(event -> {

            analyzeButton.setDisable(false);

            Throwable error = task.getException();

            logger.error(
                    "Ошибка при обработке Excel-файла",
                    error
            );

            String message = error != null
                    ? error.getMessage()
                    : "Неизвестная ошибка.";

            if (message == null || message.isBlank()) {
                message = "Произошла неизвестная ошибка.";
            }

            resultArea.setText(
                    "Ошибка при обработке файла:\n" + message
            );

            showError(message);
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Отображает сообщение об ошибке.
     *
     * @param message текст ошибки
     */
    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Отображает сообщение об успешном выполнении операции.
     *
     * @param message текст сообщения
     */
    private void showInformation(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Готово");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Хранит результаты анализа успеваемости студентов.
     */
    private static class AnalysisResult {

        private final List<Student> students;
        private final PerformanceAnalyzer analyzer;

        /**
         * Создаёт объект результатов анализа.
         *
         * @param students список обработанных студентов
         * @param analyzer объект с результатами анализа
         */
        public AnalysisResult(
                List<Student> students,
                PerformanceAnalyzer analyzer
        ) {
            this.students = students;
            this.analyzer = analyzer;
        }
    }
}
