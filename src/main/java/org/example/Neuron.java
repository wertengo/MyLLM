package org.example;

public class Neuron {
    private double[] weights;
    private double bias;
    private double output;
    private double delta;

    public Neuron(double[] weights, double bias) {
        this.weights = weights.clone();
        this.bias = bias;
    }

    public double feedForward(double[] inputs) {
        validateInput(inputs);

        double total = MathUtils.dot(weights, inputs) + bias;
        this.output = MathUtils.sigmoid(total);
        return this.output;
    }

    public void calculateOutputDelta(double target) {
        // δ = (output - target) * sigmoid_derivative(output)
        this.delta = (output - target) * MathUtils.sigmoidDerivative(output);
    }

    public void calculateHiddenDelta(double[] nextWeights, double[] nextDeltas) {
        // δ = (Σ(weight * delta_next)) * sigmoid_derivative(output)
        double sum = 0.0;
        for (int i = 0; i < nextWeights.length; i++) {
            sum += nextWeights[i] * nextDeltas[i];
        }
        this.delta = sum * MathUtils.sigmoidDerivative(output);
    }

    public void updateWeights(double[] inputs, double learningRate) {
        for (int i = 0; i < weights.length; i++) {
            weights[i] -= learningRate * delta * inputs[i];
        }
        bias -= learningRate * delta;
    }

    public double getBias() {
        return bias;
    }

    public double[] getWeights() {
        return weights.clone();
    }

    public double getOutput() {
        return output;
    }

    public double getDelta() {
        return delta;
    }

    public void setWeights(double[] weights) {
        this.weights = weights.clone();
    }

    public void setBias(double bias) {
        this.bias = bias;
    }

    private void validateInput(double[] inputs) {
        if (inputs.length != weights.length) {
            throw new IllegalArgumentException(
                    String.format("Ожидалось %d входов, получено %d",
                            weights.length, inputs.length)
            );
        }
    }
}
