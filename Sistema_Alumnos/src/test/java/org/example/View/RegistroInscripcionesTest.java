package org.example.View;

import org.example.Services.InscripcionService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegistroInscripcionesTest {
    @Test
    void parseFechaInscripcionAcceptsDayFirstAndIsoFormats() {
        assertEquals(
                LocalDate.of(2026, 11, 7),
                InscripcionService.parseFechaInscripcion("7/11/2026"));
        assertEquals(
                LocalDate.of(2026, 11, 7),
                InscripcionService.parseFechaInscripcion("2026-11-07"));
    }

    @Test
    void parseFechaInscripcionRejectsIncompleteDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> InscripcionService.parseFechaInscripcion("2"));
    }
}
