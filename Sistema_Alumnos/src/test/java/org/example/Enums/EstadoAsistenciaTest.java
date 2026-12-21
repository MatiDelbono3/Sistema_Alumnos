package org.example.Enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EstadoAsistenciaTest {
    @Test
    void exposesTheSupportedAttendanceStates() {
        assertEquals("Presente", EstadoAsistencia.PRESENTE.getValor());
        assertEquals("Ausente", EstadoAsistencia.AUSENTE.getValor());
        assertEquals("Justificada", EstadoAsistencia.JUSTIFICADA.getValor());
        assertEquals(EstadoAsistencia.PRESENTE, EstadoAsistencia.desdeValor("presente"));
        assertNull(EstadoAsistencia.desdeValor("otro"));
    }
}
