
package com.studentanalyzer;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Главный класс приложения для анализа успеваемости студентов.
 * Обеспечивает запуск JavaFX-приложения.
 */
public class Main extends Application {

    /**
     * Главный метод программы.
     * Запускает JavaFX-приложение.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Создаёт и отображает главное окно приложения.
     *
     * @param primaryStage основная сцена приложения
     */
    @Override
    public void start(Stage primaryStage) {
        MainWindow window = new MainWindow(primaryStage);
        window.show();
    }
}
