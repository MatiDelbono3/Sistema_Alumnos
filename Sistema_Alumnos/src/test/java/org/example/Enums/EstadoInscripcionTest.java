package org.example.Enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EstadoInscripcionTest {
    @Test
    void enrollmentStatesUseTheExpectedLabelsAndCapacityRules() {
        assertEquals("Pendiente", EstadoInscripcion.PENDIENTE.getValor());
        assertEquals("Activa", EstadoInscripcion.ACTIVA.getValor());
        assertEquals("Cancelada", EstadoInscripcion.CANCELADA.getValor());
        assertTrue(EstadoInscripcion.PENDIENTE.ocupaCupo());
        assertTrue(EstadoInscripcion.ACTIVA.ocupaCupo());
        assertFalse(EstadoInscripcion.CANCELADA.ocupaCupo());
    }

    @Test
    void stateLabelsAreMatchedWithoutCaseSensitivity() {
        assertEquals(EstadoInscripcion.ACTIVA, EstadoInscripcion.desdeValor("activa"));
        assertNull(EstadoInscripcion.desdeValor("APROBADO"));
    }
}
