package org.example.DTO;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PorcentajeAsistenciaAlumnoTest {
    @Test
    void reportsZeroPercentWhenThereAreNoAttendanceRecords() {
        PorcentajeAsistenciaAlumno resumen =
                new PorcentajeAsistenciaAlumno("1", "Ana", "Pérez", 0, 0);

        assertEquals(0.0, resumen.getPorcentajeAsistencia());
    }

    @Test
    void calculatesAttendancePercentageFromPresentRecords() {
        PorcentajeAsistenciaAlumno resumen =
                new PorcentajeAsistenciaAlumno("1", "Ana", "Pérez", 3, 2);

        assertEquals(200.0 / 3.0, resumen.getPorcentajeAsistencia());
    }
}
