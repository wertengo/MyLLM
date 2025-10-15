package org.example;

public class MathUtils {

    public static double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }

    // Производная сигмоиды: σ'(x) = σ(x) * (1 - σ(x))
    public static double sigmoidDerivative(double x) {
        return x * (1 - x);
    }

    public static double dot(double[] x, double[] y) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("должно быть два массива одной длинны");
        }

        double result = 0.0;
        for (int i = 0; i < x.length; i++) {
            result += x[i] * y[i];
        }
        return result;
    }
}