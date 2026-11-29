package com.example.psp;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class MainTest {
    @Test
    void printsAllFourAssignmentScenarios() {
        new Main();
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            Main.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Prueba 1 - tamaño real"));
        assertTrue(text.contains("Prueba 2 - horas reales"));
        assertTrue(text.contains("Prueba 3 - tamaño, programas 3-6"));
        assertTrue(text.contains("Prueba 4 - horas, programas 3-6"));
    }
}
