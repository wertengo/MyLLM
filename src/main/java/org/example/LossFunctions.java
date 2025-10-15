package org.example;

public class LossFunctions {

    public LossFunctions() {
    }

    public static double MSELoss(double[] yTrue, double[] yPred) {
        if (yTrue.length != yPred.length) {
            throw new IllegalArgumentException(
                    String.format("Массивы должны быть одинаковой длины: yTrue=%d, yPred=%d",
                            yTrue.length, yPred.length)
            );
        }

        if (yTrue.length == 0) throw new IllegalArgumentException("Массивы не могут быть пустыми");

        double result = 0.0;
        for (int i = 0; i < yTrue.length; i++) {
            double diff = Math.pow(yTrue[i] - yPred[i], 2);
            result += diff;
        }
        return ((double) 1 / yTrue.length) * result;
    }
}
