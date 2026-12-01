package com.example.psp;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ProbeCalculatorTest {
    private static final double[] PROXY_SIZE = {
            130, 650, 99, 150, 128, 302, 95, 945, 368, 961
    };
    private static final double[] ACTUAL_SIZE = {
            186, 699, 132, 272, 291, 331, 199, 1890, 788, 1601
    };
    private static final double[] ACTUAL_HOURS = {
            15.0, 69.9, 6.5, 22.4, 28.4, 65.9, 19.4, 198.7, 38.8, 138.2
    };

    private final ProbeCalculator calculator = new ProbeCalculator();

    @Test
    void matchesProgramSevenReferenceValuesForSizeAndTime() {
        ProbeCalculator.Analysis size = calculator.analyze(PROXY_SIZE, ACTUAL_SIZE, 386);
        ProbeCalculator.Analysis time = calculator.analyze(PROXY_SIZE, ACTUAL_HOURS, 386);

        assertTrue(matches(size, new double[]{
                0.954496574, 0.91106371, 1.77517e-5, -22.55253275,
                1.727932426, 644.4293838, 230.0017197, 874.4311035, 414.427664
        }) && matches(time, new double[]{
                0.933306898, 0.871061766, 7.98203e-5, -4.038881575,
                0.16812665, 60.85800528, 27.55764748, 88.41565276, 33.3003578
        }));
    }

    @Test
    void analyzesTheTwoSubsetScenarios() {
        double[] estimates = {99, 150, 128, 302};
        double[] actualSize = {132, 272, 291, 331};
        double[] actualHours = {6.5, 22.4, 28.4, 65.9};

        ProbeCalculator.Analysis size = calculator.analyze(estimates, actualSize, 95);
        ProbeCalculator.Analysis time = calculator.analyze(estimates, actualHours, 95);

        assertTrue(closeTo(size.prediction(), 205.16329493, 1e-8)
                && closeTo(time.prediction(), 10.68567528, 1e-8)
                && closeTo(size.prediction(), size.lowerPredictionInterval() + size.predictionRange(), 1e-10)
                && closeTo(time.prediction(), time.upperPredictionInterval() - time.predictionRange(), 1e-10));
    }

    @Test
    void rejectsMissingMismatchedShortAndNonFiniteInputs() {
        assertTrue(allThrowIllegalArgument(
                () -> calculator.analyze(null, new double[]{1, 2, 3}, 1),
                () -> calculator.analyze(new double[]{1, 2, 3}, null, 1),
                () -> calculator.analyze(new double[]{1, 2, 3}, new double[]{1, 2}, 1),
                () -> calculator.analyze(new double[]{1, 2}, new double[]{1, 2}, 1),
                () -> calculator.analyze(new double[]{1, 2, 3}, new double[]{1, 2, 3}, Double.NaN),
                () -> calculator.analyze(
                        new double[]{1, Double.POSITIVE_INFINITY, 3}, new double[]{1, 2, 3}, 1),
                () -> calculator.analyze(
                        new double[]{1, 2, 3}, new double[]{1, Double.NEGATIVE_INFINITY, 3}, 1)));
    }

    @Test
    void rejectsInputsWithoutVariationAndHandlesPerfectCorrelation() {
        ProbeCalculator.Analysis perfect = calculator.analyze(
                new double[]{1, 2, 3}, new double[]{3, 5, 7}, 4);

        assertTrue(allThrowIllegalArgument(
                () -> calculator.analyze(new double[]{2, 2, 2}, new double[]{1, 2, 3}, 4),
                () -> calculator.analyze(new double[]{1, 2, 3}, new double[]{2, 2, 2}, 4))
                && matches(perfect, new double[]{1.0, 1.0, 0.0, 1.0, 2.0, 9.0, 0.0, 9.0, 9.0}));
    }

    private static boolean allThrowIllegalArgument(Runnable... actions) {
        boolean allThrown = true;
        for (Runnable action : actions) {
            boolean thrown = false;
            try {
                action.run();
            } catch (IllegalArgumentException expected) {
                thrown = true;
            }
            allThrown = allThrown && thrown;
        }
        return allThrown;
    }

    private static boolean matches(ProbeCalculator.Analysis actual, double[] expected) {
        double[] values = {
                actual.correlation(),
                actual.coefficientOfDetermination(),
                actual.significanceTailArea(),
                actual.intercept(),
                actual.slope(),
                actual.prediction(),
                actual.predictionRange(),
                actual.upperPredictionInterval(),
                actual.lowerPredictionInterval()
        };
        double[] tolerances = {1e-8, 1e-8, 2e-8, 1e-7, 1e-8, 1e-6, 1e-6, 1e-6, 1e-6};
        for (int i = 0; i < values.length; i++) {
            if (!closeTo(values[i], expected[i], tolerances[i])) {
                return false;
            }
        }
        return true;
    }

    private static boolean closeTo(double actual, double expected, double tolerance) {
        return Math.abs(actual - expected) <= tolerance;
    }
}
