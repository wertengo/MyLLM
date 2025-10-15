package org.example;

import java.util.Random;

public class OurNeuralNetwork {
    private Neuron h1;
    private Neuron h2;
    private Neuron o1;
    private Random random;

    public OurNeuralNetwork() {
        this.random = new Random();
        initializeRandomWeights();
    }

    private void initializeRandomWeights() {
        double[] h1Weights = {random.nextGaussian(), random.nextGaussian()};
        double[] h2Weights = {random.nextGaussian(), random.nextGaussian()};
        double[] o1Weights = {random.nextGaussian(), random.nextGaussian()};

        this.h1 = new Neuron(h1Weights, random.nextGaussian());
        this.h2 = new Neuron(h2Weights, random.nextGaussian());
        this.o1 = new Neuron(o1Weights, random.nextGaussian());
    }

    public double feedForward(double[] x) {
        if (x.length != 2) {
            throw new IllegalArgumentException("Ожидалось 2 входных значения");
        }

        double outH1 = h1.feedForward(x);
        double outH2 = h2.feedForward(x);

        double[] hiddenOutput = {outH1, outH2};
        return o1.feedForward(hiddenOutput);
    }

    public double predict(double[] x) {
        if (x.length != 2) {
            throw new IllegalArgumentException("Ожидалось 2 входных значения");
        }

        double outH1 = h1.feedForward(x);
        double outH2 = h2.feedForward(x);

        double[] hiddenOutput = {outH1, outH2};
        return o1.feedForward(hiddenOutput);
    }

    public double trainSingleExample(double[] inputs, double target, double learningRate) {
        double prediction = predict(inputs);

        o1.calculateOutputDelta(target);

        double[] o1Weights = o1.getWeights();
        double[] nextDeltas = {o1.getDelta()};

        h1.calculateHiddenDelta(new double[]{o1Weights[0]}, nextDeltas);
        h2.calculateHiddenDelta(new double[]{o1Weights[1]}, nextDeltas);

        double[] hiddenOutputs = {h1.getOutput(), h2.getOutput()};
        o1.updateWeights(hiddenOutputs, learningRate);
        h1.updateWeights(inputs, learningRate);
        h2.updateWeights(inputs, learningRate);

        return Math.pow(prediction - target, 2);
    }

    public void trainSGD(double[][] inputs, double[] targets, double learningRate, int epochs) {
        System.out.println("Стохастический градиентный спуск (SGD)...");
        System.out.println("Начальные веса:");
        printWeights();

        int dataSize = inputs.length;

        for (int epoch = 0; epoch < epochs; epoch++) {
            double totalLoss = 0.0;

            int[] indices = getShuffledIndices(dataSize);

            for (int i = 0; i < dataSize; i++) {
                int idx = indices[i];
                double loss = trainSingleExample(inputs[idx], targets[idx], learningRate);
                totalLoss += loss;
            }

            double averageLoss = totalLoss / dataSize;
            System.out.printf("Эпоха %d: Средняя потеря = %.6f%n", epoch + 1, averageLoss);

            if ((epoch + 1) % 10 == 0) {
                printWeights();
            }
        }

        System.out.println("SGD обучение завершено!");
        System.out.println("Финальные веса:");
        printWeights();
    }

    public void trainMinibatch(double[][] inputs, double[] targets, double learningRate,
                               int epochs, int batchSize) {
        System.out.println("Minibatch Gradient Descent...");
        System.out.println("Начальные веса:");
        printWeights();

        int dataSize = inputs.length;

        for (int epoch = 0; epoch < epochs; epoch++) {
            double totalLoss = 0.0;

            int[] indices = getShuffledIndices(dataSize);

            for (int batchStart = 0; batchStart < dataSize; batchStart += batchSize) {
                double[] h1Gradients = new double[2];
                double[] h2Gradients = new double[2];
                double[] o1Gradients = new double[2];
                double h1BiasGrad = 0, h2BiasGrad = 0, o1BiasGrad = 0;
                double batchLoss = 0.0;

                int batchEnd = Math.min(batchStart + batchSize, dataSize);
                int actualBatchSize = batchEnd - batchStart;

                for (int i = batchStart; i < batchEnd; i++) {
                    int idx = indices[i];
                    double loss = accumulateGradients(inputs[idx], targets[idx]);
                    batchLoss += loss;
                }

                updateWeightsFromGradients(learningRate / actualBatchSize);
                totalLoss += batchLoss / actualBatchSize;
            }

            double averageLoss = totalLoss / (dataSize / batchSize);
            System.out.printf("Эпоха %d: Средняя потеря = %.6f%n", epoch + 1, averageLoss);

            if ((epoch + 1) % 10 == 0) {
                printWeights();
            }
        }

        System.out.println("Minibatch обучение завершено!");
    }

    private double accumulateGradients(double[] inputs, double target) {
        double prediction = predict(inputs);

        o1.calculateOutputDelta(target);

        double[] o1Weights = o1.getWeights();
        double[] nextDeltas = {o1.getDelta()};

        h1.calculateHiddenDelta(new double[]{o1Weights[0]}, nextDeltas);
        h2.calculateHiddenDelta(new double[]{o1Weights[1]}, nextDeltas);


        return Math.pow(prediction - target, 2);
    }

    private void updateWeightsFromGradients(double learningRate) {

    }

    private int[] getShuffledIndices(int size) {
        int[] indices = new int[size];
        for (int i = 0; i < size; i++) {
            indices[i] = i;
        }

        for (int i = size - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int temp = indices[i];
            indices[i] = indices[j];
            indices[j] = temp;
        }

        return indices;
    }

    public void trainBatch(double[][] inputs, double[] targets, double learningRate, int epochs) {
        System.out.println("Batch Gradient Descent...");

        for (int epoch = 0; epoch < epochs; epoch++) {
            double totalLoss = 0.0;

            for (int i = 0; i < inputs.length; i++) {
                double prediction = predict(inputs[i]);
                totalLoss += Math.pow(prediction - targets[i], 2);

                o1.calculateOutputDelta(targets[i]);
                double[] o1Weights = o1.getWeights();
                double[] nextDeltas = {o1.getDelta()};
                h1.calculateHiddenDelta(new double[]{o1Weights[0]}, nextDeltas);
                h2.calculateHiddenDelta(new double[]{o1Weights[1]}, nextDeltas);
            }

            double averageLoss = totalLoss / inputs.length;
            System.out.printf("Эпоха %d: Средняя потеря = %.6f%n", epoch + 1, averageLoss);
        }
    }

    public void printWeights() {
        System.out.printf("h1: w1=%.4f, w2=%.4f, bias=%.4f%n",
                h1.getWeights()[0], h1.getWeights()[1], h1.getBias());
        System.out.printf("h2: w1=%.4f, w2=%.4f, bias=%.4f%n",
                h2.getWeights()[0], h2.getWeights()[1], h2.getBias());
        System.out.printf("o1: w1=%.4f, w2=%.4f, bias=%.4f%n",
                o1.getWeights()[0], o1.getWeights()[1], o1.getBias());
    }

    public String getNetworkInfo() {
        return String.format(
                "h1: weights=[%.4f, %.4f], bias=%.4f\n" +
                        "h2: weights=[%.4f, %.4f], bias=%.4f\n" +
                        "o1: weights=[%.4f, %.4f], bias=%.4f",
                h1.getWeights()[0], h1.getWeights()[1], h1.getBias(),
                h2.getWeights()[0], h2.getWeights()[1], h2.getBias(),
                o1.getWeights()[0], o1.getWeights()[1], o1.getBias()
        );
    }
}