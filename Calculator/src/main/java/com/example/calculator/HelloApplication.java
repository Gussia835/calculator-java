package com.example.calculator;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    private TextField display;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Калькулятор");

        // Создаем текстовое поле для ввода
        display = new TextField();
        display.setEditable(false);

        // Создаем кнопки
        String[][] buttons = {
                {"7", "8", "9", "/"},
                {"4", "5", "6", "*"},
                {"1", "2", "3", "-"},
                {"0", "C", "=", "+"}
        };

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(5);
        grid.setVgap(5);

        // Добавляем текстовое поле
        grid.add(display, 0, 0, 4, 1);

        // Добавляем кнопки в сетку
        for (int row = 0; row < buttons.length; row++) {
            for (int col = 0; col < buttons[row].length; col++) {
                Button btn = new Button(buttons[row][col]);
                btn.setPrefWidth(50);
                grid.add(btn, col, row + 1);
                setButtonHandler(btn);
            }
        }

        // Настройка сцены
        Scene scene = new Scene(grid, 250, 250);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void setButtonHandler(Button btn) {
        btn.setOnAction(e -> {
            String value = btn.getText();
            switch (value) {
                case "C":
                    display.clear();
                    break;
                case "=":
                    calculate();
                    break;
                default:
                    display.setText(display.getText() + value);
            }
        });
    }

    private void calculate() {
        try {
            String expression = display.getText();
            double result = eval(expression);
            display.setText(String.valueOf(result));
        } catch (Exception e) {
            display.setText("Ошибка");
        }
    }

    // Простой расчет выражения (для учебных целей)
    private double eval(String expression) {
        return new Object() {
            int pos = -1, ch;
            void nextChar() {
                ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
            }
            boolean isDigit() { return Character.isDigit(ch); }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expression.length()) throw new RuntimeException("Ошибка");
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = this.pos;
                while (isDigit()) nextChar();
                x = Double.parseDouble(expression.substring(startPos, this.pos));
                return x;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }
        }.parse();
    }

    public static void main(String[] args) {
        launch(args);
    }
}