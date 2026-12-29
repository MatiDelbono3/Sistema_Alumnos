package org.example.DTO;

public class PorcentajeAsistenciaAlumno {
    private final String idAlumno;
    private final String nombre;
    private final String apellido;
    private final int totalAsistencias;
    private final int asistenciasPresentes;

    public PorcentajeAsistenciaAlumno(
            String idAlumno, String nombre, String apellido, int totalAsistencias, int asistenciasPresentes) {
        this.idAlumno = idAlumno;
        this.nombre = nombre;
        this.apellido = apellido;
        this.totalAsistencias = totalAsistencias;
        this.asistenciasPresentes = asistenciasPresentes;
    }

    public String getIdAlumno() {
        return idAlumno;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public int getTotalAsistencias() {
        return totalAsistencias;
    }

    public int getAsistenciasPresentes() {
        return asistenciasPresentes;
    }

    public double getPorcentajeAsistencia() {
        if (totalAsistencias == 0) {
            return 0.0;
        }
        return asistenciasPresentes * 100.0 / totalAsistencias;
    }
}
