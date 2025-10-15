package org.example;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class NeuralNetworkController {

    private OurNeuralNetwork network;

    @FXML
    private TextField input1Field;

    @FXML
    private TextField input2Field;

    @FXML
    private Label resultLabel;

    @FXML
    private Label mseLabel;

    @FXML
    private VBox mainContainer;

    @FXML
    private Button calculateButton;

    @FXML
    private Button testMSEButton;

    @FXML
    private TextArea networkInfoArea;

    @FXML
    public void initialize() {
        network = new OurNeuralNetwork();
        updateNetworkInfo();

        // Устанавливаем начальные значения
        input1Field.setText("2");
        input2Field.setText("3");

        // Первоначальный расчет
        calculateResult();
    }

    @FXML
    private void calculateResult() {
        try {
            double input1 = Double.parseDouble(input1Field.getText());
            double input2 = Double.parseDouble(input2Field.getText());

            double[] inputs = {input1, input2};
            double result = network.feedForward(inputs);

            resultLabel.setText(String.format("Вход: [%.2f, %.2f] → Выход: %.15f",
                    input1, input2, result));
            resultLabel.setStyle("-fx-text-fill: #2E8B57; -fx-font-weight: bold;");

        } catch (NumberFormatException e) {
            resultLabel.setText("Ошибка: введите корректные числа");
            resultLabel.setStyle("-fx-text-fill: #FF0000; -fx-font-weight: bold;");
        } catch (IllegalArgumentException e) {
            resultLabel.setText("Ошибка: " + e.getMessage());
            resultLabel.setStyle("-fx-text-fill: #FF0000; -fx-font-weight: bold;");
        }
    }

    @FXML
    private void testMSE() {
        try {
            double[] yTrue = {1, 0, 0, 1};
            double[] yPred = {0, 0, 0, 0};
            double mse = LossFunctions.MSELoss(yTrue, yPred);

            mseLabel.setText(String.format(
                    "yTrue = [1, 0, 0, 1]\n" +
                            "yPred = [0, 0, 0, 0]\n" +
                            "MSE Loss = %.4f", mse
            ));
            mseLabel.setStyle("-fx-text-fill: #4169E1;");
        } catch (Exception e) {
            mseLabel.setText("Ошибка при расчете MSE: " + e.getMessage());
            mseLabel.setStyle("-fx-text-fill: #FF0000;");
        }
    }

    private void updateNetworkInfo() {
        String info =
                "Структура сети:\n" +
                        "• 2 входных нейрона\n" +
                        "• 2 скрытых нейрона (h1, h2)\n" +
                        "• 1 выходной нейрон (o1)\n\n" +
                        "Параметры:\n" +
                        "• Активационная функция: сигмоида\n" +
                        "• Веса: [0, 1] для всех нейронов\n" +
                        "• Смещение: 0 для всех нейронов\n\n" +
                        "Функция потерь: MSE (Mean Squared Error)";

        networkInfoArea.setText(info);
    }
}