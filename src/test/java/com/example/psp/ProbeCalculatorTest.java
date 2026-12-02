package com.example.psp;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProbeCalculatorTest {
    private final ProbeCalculator calculator = new ProbeCalculator();
    private final TestInputs inputs = loadTestInputs();

    @Test
    void pdfTest1CalculatesAddedModifiedSize() {
        ProbeCalculator.Analysis result = analyzeScenario(1);

        assertTrue(matches(result, new double[]{
                0.954496574, 0.91106371, 1.77517e-5, -22.55253275,
                1.727932426, 644.4293838, 230.0017197, 874.4311035, 414.427664
        }));
    }

    @Test
    void pdfTest2CalculatesDevelopmentHours() {
        ProbeCalculator.Analysis result = analyzeScenario(2);

        assertTrue(matches(result, new double[]{
                0.933306898, 0.871061766, 7.98203e-5, -4.038881575,
                0.16812665, 60.85800528, 27.55764748, 88.41565276, 33.3003578
        }));
    }

    @Test
    void pdfTest3CalculatesSizeUsingProgramsThreeToSix() {
        ProbeCalculator.Analysis result = analyzeScenario(3);

        assertTrue(matches(result, new double[]{
                0.718836575, 0.516726022, 0.281163425, 139.919321931,
                0.686778663, 205.16329493, 124.16203771, 329.32533264, 81.00125722
        }));
    }

    @Test
    void pdfTest4CalculatesHoursUsingProgramsThreeToSix() {
        ProbeCalculator.Analysis result = analyzeScenario(4);

        assertTrue(matches(result, new double[]{
                0.969111052, 0.939176231, 0.0308889478, -14.877680556,
                0.269087956, 10.685675278, 12.801559357, 23.487234635, -2.115884080
        }));
    }

    @Test
    void rejectsInvalidInputsAndConstantData() {
        assertTrue(allThrowIllegalArgument(
                () -> calculator.analyze(null, new double[]{1, 2, 3}, 1),
                () -> calculator.analyze(new double[]{1, 2, 3}, null, 1),
                () -> calculator.analyze(new double[]{1, 2, 3}, new double[]{1, 2}, 1),
                () -> calculator.analyze(new double[]{1, 2}, new double[]{1, 2}, 1),
                () -> calculator.analyze(new double[]{1, 2, 3}, new double[]{1, 2, 3}, Double.NaN),
                () -> calculator.analyze(
                        new double[]{1, Double.POSITIVE_INFINITY, 3}, new double[]{1, 2, 3}, 1),
                () -> calculator.analyze(
                        new double[]{1, 2, 3}, new double[]{1, Double.NEGATIVE_INFINITY, 3}, 1),
                () -> calculator.analyze(new double[]{2, 2, 2}, new double[]{1, 2, 3}, 4),
                () -> calculator.analyze(new double[]{1, 2, 3}, new double[]{2, 2, 2}, 4)));
    }

    @Test
    void handlesPerfectCorrelation() {
        ProbeCalculator.Analysis result = calculator.analyze(
                new double[]{1, 2, 3}, new double[]{3, 5, 7}, 4);

        assertTrue(matches(result, new double[]{1.0, 1.0, 0.0, 1.0, 2.0, 9.0, 0.0, 9.0, 9.0}));
    }

    private ProbeCalculator.Analysis analyzeScenario(int scenarioId) {
        InputCase scenario = inputs.cases().stream()
                .filter(testCase -> testCase.id() == scenarioId)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing test case " + scenarioId));
        List<ProgramInput> programs = inputs.programs().stream()
                .filter(program -> program.number() >= scenario.firstProgram()
                        && program.number() <= scenario.lastProgram())
                .toList();
        double[] x = programs.stream().mapToDouble(ProgramInput::estimatedProxySize).toArray();
        double[] y = programs.stream()
                .mapToDouble(program -> scenario.useHours()
                        ? program.actualHours()
                        : program.actualAddedModifiedSize())
                .toArray();
        return calculator.analyze(x, y, scenario.estimate());
    }

    private static TestInputs loadTestInputs() {
        InputStream resource = ProbeCalculatorTest.class.getResourceAsStream("probe-tests.txt");
        if (resource == null) {
            throw new IllegalStateException("Missing probe-tests.txt test input resource.");
        }

        List<InputCase> cases = new ArrayList<>();
        List<ProgramInput> programs = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] fields = line.split("\\|");
                switch (fields[0]) {
                    case "CASE" -> cases.add(new InputCase(
                            Integer.parseInt(fields[1]),
                            Double.parseDouble(fields[2]),
                            Integer.parseInt(fields[3]),
                            Integer.parseInt(fields[4]),
                            fields[5].equals("HOURS")));
                    case "PROGRAM" -> programs.add(new ProgramInput(
                            Integer.parseInt(fields[1]),
                            Double.parseDouble(fields[2]),
                            Double.parseDouble(fields[3]),
                            Double.parseDouble(fields[4])));
                    default -> throw new IllegalStateException("Unknown test input row: " + line);
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read probe-tests.txt.", exception);
        }
        return new TestInputs(List.copyOf(cases), List.copyOf(programs));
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
            if (Math.abs(values[i] - expected[i]) > tolerances[i]) {
                return false;
            }
        }
        return true;
    }

    private record InputCase(
            int id, double estimate, int firstProgram, int lastProgram, boolean useHours) {
    }

    private record ProgramInput(
            int number, double estimatedProxySize, double actualAddedModifiedSize, double actualHours) {
    }

    private record TestInputs(List<InputCase> cases, List<ProgramInput> programs) {
    }
}
