package com.example.psp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
        assertEquals(0.954496574, size.correlation(), 1e-8);
        assertEquals(0.91106371, size.coefficientOfDetermination(), 1e-8);
        assertEquals(1.77517e-5, size.significanceTailArea(), 2e-8);
        assertEquals(-22.55253275, size.intercept(), 1e-7);
        assertEquals(1.727932426, size.slope(), 1e-8);
        assertEquals(644.4293838, size.prediction(), 1e-6);
        assertEquals(230.0017197, size.predictionRange(), 1e-6);
        assertEquals(874.4311035, size.upperPredictionInterval(), 1e-6);
        assertEquals(414.427664, size.lowerPredictionInterval(), 1e-6);

        ProbeCalculator.Analysis time = calculator.analyze(PROXY_SIZE, ACTUAL_HOURS, 386);
        assertEquals(0.933306898, time.correlation(), 1e-8);
        assertEquals(0.871061766, time.coefficientOfDetermination(), 1e-8);
        assertEquals(7.98203e-5, time.significanceTailArea(), 2e-8);
        assertEquals(-4.038881575, time.intercept(), 1e-8);
        assertEquals(0.16812665, time.slope(), 1e-8);
        assertEquals(60.85800528, time.prediction(), 1e-7);
        assertEquals(27.55764748, time.predictionRange(), 1e-7);
        assertEquals(88.41565276, time.upperPredictionInterval(), 1e-7);
        assertEquals(33.3003578, time.lowerPredictionInterval(), 1e-7);
    }

    @Test
    void analyzesTheTwoSubsetScenarios() {
        double[] estimates = {99, 150, 128, 302};
        double[] actualSize = {132, 272, 291, 331};
        double[] actualHours = {6.5, 22.4, 28.4, 65.9};

        ProbeCalculator.Analysis size = calculator.analyze(estimates, actualSize, 95);
        ProbeCalculator.Analysis time = calculator.analyze(estimates, actualHours, 95);

        assertEquals(205.16329493, size.prediction(), 1e-8);
        assertEquals(10.68567528, time.prediction(), 1e-8);
        assertEquals(size.prediction(), size.lowerPredictionInterval() + size.predictionRange(), 1e-10);
        assertEquals(time.prediction(), time.upperPredictionInterval() - time.predictionRange(), 1e-10);
    }

    @Test
    void rejectsMissingMismatchedShortAndNonFiniteInputs() {
        IllegalArgumentException missingX =
                assertThrows(IllegalArgumentException.class, () -> calculator.analyze(null, new double[]{1, 2, 3}, 1));
        assertEquals("Los conjuntos x e y son obligatorios.", missingX.getMessage());
        assertThrows(IllegalArgumentException.class, () -> calculator.analyze(new double[]{1, 2, 3}, null, 1));
        assertThrows(IllegalArgumentException.class, () -> calculator.analyze(new double[]{1, 2}, new double[]{1, 2, 3}, 1));
        assertThrows(IllegalArgumentException.class, () -> calculator.analyze(new double[]{1, 2}, new double[]{1, 2}, 1));
        assertThrows(IllegalArgumentException.class, () -> calculator.analyze(new double[]{1, 2, 3}, new double[]{1, 2, 3}, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> calculator.analyze(
                new double[]{1, Double.POSITIVE_INFINITY, 3}, new double[]{1, 2, 3}, 1));
        assertThrows(IllegalArgumentException.class, () -> calculator.analyze(
                new double[]{1, 2, 3}, new double[]{1, Double.NEGATIVE_INFINITY, 3}, 1));
    }

    @Test
    void rejectsInputsWithoutVariationAndHandlesPerfectCorrelation() {
        assertThrows(IllegalArgumentException.class, () -> calculator.analyze(
                new double[]{2, 2, 2}, new double[]{1, 2, 3}, 4));
        assertThrows(IllegalArgumentException.class, () -> calculator.analyze(
                new double[]{1, 2, 3}, new double[]{2, 2, 2}, 4));

        ProbeCalculator.Analysis perfect = calculator.analyze(
                new double[]{1, 2, 3}, new double[]{3, 5, 7}, 4);
        assertEquals(1.0, perfect.correlation(), 0.0);
        assertEquals(0.0, perfect.significanceTailArea(), 0.0);
        assertEquals(9.0, perfect.prediction(), 0.0);
        assertEquals(0.0, perfect.predictionRange(), 0.0);
    }
}
