package org.example.DTO;
import java.time.LocalDate;
import java.math.BigDecimal;

public class Inscripciones {
    private String id;
    private String id_Alumno;
    private String id_Curso;
    private LocalDate fechaInscripcion;
    private String estado;
    private BigDecimal notaExamen;

    public String getId() {
        return id;
    }

    public void setId(int id) {
        this.id = String.valueOf(id);
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId_Alumno() {
        return id_Alumno;
    }

    public void setId_Alumno(String id_Alumno) {
        this.id_Alumno = id_Alumno;
    }

    public String getId_Curso() {
        return id_Curso;
    }

    public void setId_Curso(String id_Curso) {
        this.id_Curso = id_Curso;
    }

    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getNotaExamen() {
        return notaExamen;
    }

    public void setNotaExamen(BigDecimal notaExamen) {
        this.notaExamen = notaExamen;
    }
}
