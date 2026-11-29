package com.example.psp;

import java.util.Locale;

public class Main {
    private static final double[] ESTIMATED_PROXY_SIZE = {
            130, 650, 99, 150, 128, 302, 95, 945, 368, 961
    };
    private static final double[] ACTUAL_ADDED_MODIFIED_SIZE = {
            186, 699, 132, 272, 291, 331, 199, 1890, 788, 1601
    };
    private static final double[] ACTUAL_DEVELOPMENT_HOURS = {
            15.0, 69.9, 6.5, 22.4, 28.4, 65.9, 19.4, 198.7, 38.8, 138.2
    };

    public static void main(String[] args) {
        ProbeCalculator calculator = new ProbeCalculator();
        double[] estimatedProgramsThreeToSix = {99, 150, 128, 302};
        double[] actualSizesProgramsThreeToSix = {132, 272, 291, 331};
        double[] actualHoursProgramsThreeToSix = {6.5, 22.4, 28.4, 65.9};

        System.out.println("PSP Programa 7 - PROBE (estimación para programa 7: 386 LOC)");
        printAnalysis("Prueba 1 - tamaño real", calculator.analyze(
                ESTIMATED_PROXY_SIZE, ACTUAL_ADDED_MODIFIED_SIZE, 386));
        printAnalysis("Prueba 2 - horas reales", calculator.analyze(
                ESTIMATED_PROXY_SIZE, ACTUAL_DEVELOPMENT_HOURS, 386));
        printAnalysis("Prueba 3 - tamaño, programas 3-6", calculator.analyze(
                estimatedProgramsThreeToSix, actualSizesProgramsThreeToSix, 95));
        printAnalysis("Prueba 4 - horas, programas 3-6", calculator.analyze(
                estimatedProgramsThreeToSix, actualHoursProgramsThreeToSix, 95));
    }

    private static void printAnalysis(String title, ProbeCalculator.Analysis analysis) {
        System.out.printf(Locale.ROOT, "%n%s%n", title);
        System.out.printf(Locale.ROOT, "r = %.9f, r^2 = %.9f, significancia = %.9g%n",
                analysis.correlation(),
                analysis.coefficientOfDetermination(),
                analysis.significanceTailArea());
        System.out.printf(Locale.ROOT, "a = %.9f, b = %.9f, predicción = %.9f%n",
                analysis.intercept(),
                analysis.slope(),
                analysis.prediction());
        System.out.printf(Locale.ROOT, "Rango 70%% = %.9f, LPI = %.9f, UPI = %.9f%n",
                analysis.predictionRange(),
                analysis.lowerPredictionInterval(),
                analysis.upperPredictionInterval());
    }
}
