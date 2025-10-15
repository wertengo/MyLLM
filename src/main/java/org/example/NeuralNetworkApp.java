package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class NeuralNetworkApp extends Application {

    private OurNeuralNetwork network;
    private TextField input1Field;
    private TextField input2Field;
    private Label resultLabel;
    private Label trainingLabel;
    private TextArea networkInfoArea;
    private TextArea trainingLogArea;
    private ComboBox<String> algorithmComboBox;
    private TextField learningRateField;
    private TextField epochsField;
    private TextField batchSizeField;

    @Override
    public void start(Stage primaryStage) {
        initializeNetwork();
        setupPrimaryStage(primaryStage);
    }

    private void initializeNetwork() {
        network = new OurNeuralNetwork();
    }

    private void setupPrimaryStage(Stage stage) {
        VBox root = createMainInterface();
        Scene scene = new Scene(root, 800, 700);

        stage.setTitle("Обучаемая Нейронная Сеть с SGD");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(700);
        stage.show();

        refreshUI();
    }

    private VBox createMainInterface() {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(25));
        mainContainer.setAlignment(Pos.TOP_CENTER);
        mainContainer.setStyle("-fx-background-color: #f8f9fa;");

        VBox headerSection = createHeaderSection();

        VBox testingSection = createTestingSection();

        VBox trainingSection = createTrainingSection();

        VBox infoSection = createInfoSection();

        mainContainer.getChildren().addAll(
                headerSection,
                testingSection,
                trainingSection,
                infoSection
        );

        return mainContainer;
    }

    private VBox createHeaderSection() {
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Обучаемая Нейронная Сеть");
        titleLabel.setFont(new Font(28));
        titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label subtitleLabel = new Label("Реализация с стохастическим градиентным спуском и другими алгоритмами оптимизации");
        subtitleLabel.setWrapText(true);
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14;");
        subtitleLabel.setAlignment(Pos.CENTER);
        subtitleLabel.setMaxWidth(600);

        header.getChildren().addAll(titleLabel, subtitleLabel);
        return header;
    }

    private VBox createTestingSection() {
        VBox section = new VBox(15);
        section.setAlignment(Pos.CENTER_LEFT);
        section.setStyle(createSectionStyle());

        Label sectionTitle = createSectionTitle("Тестирование сети");

        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(15);
        inputGrid.setVgap(10);
        inputGrid.setAlignment(Pos.CENTER_LEFT);

        input1Field = createInputField("2");
        input2Field = createInputField("3");

        inputGrid.add(createInputLabel("Вход 1 (x₁):"), 0, 0);
        inputGrid.add(input1Field, 1, 0);
        inputGrid.add(createInputLabel("Вход 2 (x₂):"), 0, 1);
        inputGrid.add(input2Field, 1, 1);

        Button calculateButton = createPrimaryButton("Рассчитать");
        calculateButton.setOnAction(e -> calculateResult());

        HBox inputBox = new HBox(20);
        inputBox.setAlignment(Pos.CENTER_LEFT);
        inputBox.getChildren().addAll(inputGrid, calculateButton);

        resultLabel = new Label();
        resultLabel.setWrapText(true);
        resultLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
        resultLabel.setMinHeight(25);

        section.getChildren().addAll(sectionTitle, inputBox, resultLabel);
        return section;
    }

    private VBox createTrainingSection() {
        VBox section = new VBox(15);
        section.setAlignment(Pos.CENTER_LEFT);
        section.setStyle(createSectionStyle());

        Label sectionTitle = createSectionTitle("Обучение сети");

        GridPane paramsGrid = createParamsGrid();

        HBox algorithmBox = createAlgorithmSelector();

        HBox controlButtons = createControlButtons();

        trainingLabel = new Label();
        trainingLabel.setWrapText(true);
        trainingLabel.setStyle("-fx-font-size: 12; -fx-min-height: 20;");

        VBox logSection = createLogSection();

        section.getChildren().addAll(
                sectionTitle, paramsGrid, algorithmBox,
                controlButtons, trainingLabel, logSection
        );

        return section;
    }

    private GridPane createParamsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER_LEFT);

        learningRateField = createParamField("0.5");
        epochsField = createParamField("1000");
        batchSizeField = createParamField("4");

        grid.add(createParamLabel("Скорость обучения (η):"), 0, 0);
        grid.add(learningRateField, 1, 0);
        grid.add(createParamLabel("Количество эпох:"), 0, 1);
        grid.add(epochsField, 1, 1);
        grid.add(createParamLabel("Размер батча:"), 0, 2);
        grid.add(batchSizeField, 1, 2);

        return grid;
    }

    private HBox createAlgorithmSelector() {
        HBox algorithmBox = new HBox(15);
        algorithmBox.setAlignment(Pos.CENTER_LEFT);

        Label algorithmLabel = createParamLabel("Алгоритм оптимизации:");

        algorithmComboBox = new ComboBox<>();
        algorithmComboBox.getItems().addAll(
                "SGD - Стохастический градиентный спуск",
                "Minibatch - Мини-батч градиентный спуск",
                "Batch - Пакетный градиентный спуск"
        );
        algorithmComboBox.setValue("SGD - Стохастический градиентный спуск");
        algorithmComboBox.setPrefWidth(300);

        algorithmBox.getChildren().addAll(algorithmLabel, algorithmComboBox);
        return algorithmBox;
    }

    private HBox createControlButtons() {
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        Button trainXORButton = createPrimaryButton("Обучить на XOR");
        trainXORButton.setOnAction(e -> startTraining());

        Button trainAndButton = createSecondaryButton("Обучить на AND");
        trainAndButton.setOnAction(e -> trainLogicGate("AND"));

        Button trainOrButton = createSecondaryButton("Обучить на OR");
        trainOrButton.setOnAction(e -> trainLogicGate("OR"));

        Button resetButton = createDangerButton("Сбросить веса");
        resetButton.setOnAction(e -> resetNetwork());

        buttonBox.getChildren().addAll(trainXORButton, trainAndButton, trainOrButton, resetButton);
        return buttonBox;
    }

    private VBox createLogSection() {
        VBox logSection = new VBox(5);

        Label logTitle = new Label("Лог обучения:");
        logTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        trainingLogArea = new TextArea();
        trainingLogArea.setEditable(false);
        trainingLogArea.setWrapText(true);
        trainingLogArea.setPrefRowCount(10);
        trainingLogArea.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-radius: 5;");

        logSection.getChildren().addAll(logTitle, trainingLogArea);
        return logSection;
    }

    private VBox createInfoSection() {
        VBox section = new VBox(15);
        section.setAlignment(Pos.CENTER_LEFT);
        section.setStyle(createSectionStyle());

        Label sectionTitle = createSectionTitle("Архитектура и параметры сети");

        networkInfoArea = new TextArea();
        networkInfoArea.setEditable(false);
        networkInfoArea.setWrapText(true);
        networkInfoArea.setPrefRowCount(8);
        networkInfoArea.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-radius: 5;");

        section.getChildren().addAll(sectionTitle, networkInfoArea);
        return section;
    }

    private String createSectionStyle() {
        return "-fx-padding: 20; -fx-background-color: white; -fx-border-color: #ecf0f1; -fx-border-radius: 10;";
    }

    private Label createSectionTitle(String text) {
        Label title = new Label(text);
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 18; -fx-text-fill: #2c3e50;");
        return title;
    }

    private Label createInputLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-weight: bold;");
        return label;
    }

    private Label createParamLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-weight: bold; -fx-min-width: 180;");
        return label;
    }

    private TextField createInputField(String defaultValue) {
        TextField field = new TextField(defaultValue);
        field.setPrefWidth(80);
        field.setStyle("-fx-border-color: #bdc3c7; -fx-border-radius: 3;");
        return field;
    }

    private TextField createParamField(String defaultValue) {
        TextField field = new TextField(defaultValue);
        field.setPrefWidth(100);
        field.setStyle("-fx-border-color: #bdc3c7; -fx-border-radius: 3;");
        return field;
    }

    private Button createPrimaryButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        return button;
    }

    private Button createSecondaryButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        return button;
    }

    private Button createDangerButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        return button;
    }

    private void refreshUI() {
        calculateResult();
        updateNetworkInfo();
    }

    private void calculateResult() {
        try {
            double input1 = Double.parseDouble(input1Field.getText());
            double input2 = Double.parseDouble(input2Field.getText());

            double[] inputs = {input1, input2};
            double result = network.feedForward(inputs);

            String formattedResult = String.format("Вход: [%.2f, %.2f] → Выход: %.6f", input1, input2, result);
            resultLabel.setText(formattedResult);
            resultLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");

        } catch (NumberFormatException e) {
            resultLabel.setText("❌ Ошибка: введите корректные числовые значения");
            resultLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        }
    }

    private void startTraining() {
        try {
            double learningRate = Double.parseDouble(learningRateField.getText());
            int epochs = Integer.parseInt(epochsField.getText());
            int batchSize = Integer.parseInt(batchSizeField.getText());
            String algorithm = algorithmComboBox.getValue();

            trainingLabel.setText("🔄 Обучение XOR...");
            trainingLabel.setStyle("-fx-text-fill: #3498db;");

            double[][] inputs = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
            double[] targets = {0, 1, 1, 0};

            trainingLogArea.appendText("\n=== Начало обучения XOR ===\n");
            trainingLogArea.appendText(String.format("Алгоритм: %s\n", algorithm));
            trainingLogArea.appendText(String.format("Скорость обучения: %.3f, Эпох: %d\n", learningRate, epochs));

            if (algorithm.contains("SGD")) {
                network.trainSGD(inputs, targets, learningRate, epochs);
            } else if (algorithm.contains("Minibatch")) {
                network.trainMinibatch(inputs, targets, learningRate, epochs, batchSize);
            } else {
                network.trainBatch(inputs, targets, learningRate, epochs);
            }

            showTrainingResults(inputs, targets);

        } catch (Exception e) {
            trainingLabel.setText("❌ Ошибка при обучении: " + e.getMessage());
            trainingLabel.setStyle("-fx-text-fill: #e74c3c;");
        }
    }

    private void trainLogicGate(String gateType) {
        try {
            double learningRate = Double.parseDouble(learningRateField.getText());
            int epochs = Integer.parseInt(epochsField.getText());

            double[][] inputs = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
            double[] targets;

            switch (gateType) {
                case "AND": targets = new double[]{0, 0, 0, 1}; break;
                case "OR": targets = new double[]{0, 1, 1, 1}; break;
                default: targets = new double[]{0, 1, 1, 0}; break;
            }

            trainingLabel.setText("🔄 Обучение " + gateType + "...");
            trainingLabel.setStyle("-fx-text-fill: #3498db;");

            trainingLogArea.appendText(String.format("\n=== Обучение %s ===\n", gateType));
            network.trainSGD(inputs, targets, learningRate, epochs);

            showTrainingResults(inputs, targets);

        } catch (Exception e) {
            trainingLabel.setText("❌ Ошибка: " + e.getMessage());
            trainingLabel.setStyle("-fx-text-fill: #e74c3c;");
        }
    }

    private void showTrainingResults(double[][] inputs, double[] targets) {
        trainingLogArea.appendText("\n--- Результаты после обучения ---\n");
        for (int i = 0; i < inputs.length; i++) {
            double prediction = network.feedForward(inputs[i]);
            double error = Math.abs(prediction - targets[i]);
            String status = error < 0.1 ? "✓" : "✗";
            trainingLogArea.appendText(String.format(
                    "%s Вход: [%.0f, %.0f] → Выход: %.4f (ожидалось: %.0f, ошибка: %.4f)%n",
                    status, inputs[i][0], inputs[i][1], prediction, targets[i], error
            ));
        }

        trainingLabel.setText("✅ Обучение завершено!");
        trainingLabel.setStyle("-fx-text-fill: #27ae60;");
        updateNetworkInfo();
        calculateResult();
    }

    private void resetNetwork() {
        network = new OurNeuralNetwork();
        trainingLogArea.clear();
        trainingLabel.setText("🔄 Веса сброшены к случайным значениям");
        trainingLabel.setStyle("-fx-text-fill: #f39c12;");
        updateNetworkInfo();
        calculateResult();
    }

    private void updateNetworkInfo() {
        String info =
                "Архитектура сети:\n" +
                        "• Входной слой: 2 нейрона\n" +
                        "• Скрытый слой: 2 нейрона (h1, h2)\n" +
                        "• Выходной слой: 1 нейрон (o1)\n" +
                        "• Функция активации: Сигмоида\n\n" +
                        "Текущие параметры:\n" + network.getNetworkInfo();

        networkInfoArea.setText(info);
    }

    public static void main(String[] args) {
        launch(args);
    }
}