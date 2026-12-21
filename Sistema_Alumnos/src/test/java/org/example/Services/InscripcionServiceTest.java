package org.example.Services;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InscripcionServiceTest {
    @Test
    void examResultUsesSixAsThePassingGradeAndKeepsMissingGradesPending() {
        assertEquals("NO APROBADO",
                InscripcionService.determinarEstadoAcademico(new BigDecimal("5.99")));
        assertEquals("APROBADO",
                InscripcionService.determinarEstadoAcademico(new BigDecimal("6")));
        assertEquals("Sin nota", InscripcionService.determinarEstadoAcademico(null));
    }

    @Test
    void parsesExamGradesWithinTheAllowedRange() {
        assertEquals(new BigDecimal("7.5"), InscripcionService.parseNotaExamen("7,5"));
        assertNull(InscripcionService.parseNotaExamen(""));
        assertThrows(IllegalArgumentException.class, () -> InscripcionService.parseNotaExamen("0"));
        assertThrows(IllegalArgumentException.class, () -> InscripcionService.parseNotaExamen("11"));
        assertThrows(IllegalArgumentException.class, () -> InscripcionService.parseNotaExamen("6.123"));
        assertThrows(IllegalArgumentException.class, () -> InscripcionService.parseNotaExamen("no válida"));
    }
}
