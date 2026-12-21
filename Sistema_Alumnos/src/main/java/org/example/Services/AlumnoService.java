package org.example.Services;

import org.example.DTO.Alumnos;
import org.example.Repositories.AlumnoDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.List;

public class AlumnoService {
    private final AlumnoDAO alumnoDAO = new AlumnoDAO();

    public boolean registrarAlumno(Alumnos alumno) throws SQLException {
        return registrarAlumno(alumno, null);
    }

    public boolean registrarAlumno(Alumnos alumno, String fechaNacimiento) throws SQLException {
        if (alumno != null && fechaNacimiento != null) {
            try {
                alumno.setFecha_Nacimiento(java.sql.Date.valueOf(LocalDate.parse(fechaNacimiento)));
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("La fecha de nacimiento debe tener el formato YYYY-MM-DD.", ex);
            }
        }
        validarAlumno(alumno);
        alumno.setCorreo_electronico(normalizarCorreo(alumno.getCorreo_electronico()));
        if (alumnoDAO.existeCorreo(alumno.getCorreo_electronico())) {
            throw new IllegalArgumentException("Ya existe un alumno con ese correo.");
        }
        return alumnoDAO.insertarAlumnos(alumno) == 1;
    }

    public boolean editarCorreo(String nuevoCorreo, int idAlumno) throws SQLException {
        validarCorreo(nuevoCorreo);
        nuevoCorreo = normalizarCorreo(nuevoCorreo);
        if (!alumnoDAO.existeAlumno(idAlumno)) {
            throw new IllegalArgumentException("El alumno no existe.");
        }
        if (alumnoDAO.existeCorreo(nuevoCorreo)) {
            throw new IllegalArgumentException("Ya existe un alumno con ese correo.");
        }
        if (!alumnoDAO.editarCorreo(nuevoCorreo, idAlumno)) {
            throw new IllegalArgumentException("No se pudo actualizar el correo del alumno.");
        }
        return true;
    }

    public boolean editarCorreo(String nuevoCorreo, String idAlumno) throws SQLException {
        return editarCorreo(nuevoCorreo, parseId(idAlumno));
    }

    public List<Alumnos> listarAlumnos() throws SQLException {
        return alumnoDAO.ListarAlumnos();
    }

    public Alumnos ObtenerAlumnosPorId(int id) throws SQLException {
        validarId(id, "alumno");
        Alumnos alumno = alumnoDAO.ObtenerAlumnosPorId(id);
        if (alumno == null) {
            throw new IllegalArgumentException("Alumno inexistente.");
        }
        return alumno;
    }

    public Alumnos ObtenerAlumnosPorId(String id) throws SQLException {
        return ObtenerAlumnosPorId(parseId(id));
    }

    public boolean eliminarAlumno(int idAlumno) throws SQLException {
        validarId(idAlumno, "alumno");
        if (!alumnoDAO.existeAlumno(idAlumno)) {
            throw new IllegalArgumentException("El alumno no existe.");
        }
        return alumnoDAO.eliminarAlumno(idAlumno);
    }

    public boolean eliminarAlumno(String idAlumno) throws SQLException {
        return eliminarAlumno(parseId(idAlumno));
    }

    private void validarAlumno(Alumnos alumno) {
        if (alumno == null) {
            throw new IllegalArgumentException("Los datos del alumno son obligatorios.");
        }
        validarTexto(alumno.getNombre(), "El nombre es obligatorio.");
        validarTexto(alumno.getApellido(), "El apellido es obligatorio.");
        validarCorreo(alumno.getCorreo_electronico());
        Date nacimiento = alumno.getFecha_Nacimiento();
        if (nacimiento == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
        }
        if (nacimiento.after(new Date())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
    }

    private void validarCorreo(String correo) {
        if (correo == null || correo.isBlank() || !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Ingrese un correo electrónico válido.");
        }
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private void validarTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private void validarId(int id, String entidad) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del " + entidad + " debe ser mayor que cero.");
        }
    }

    private int parseId(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El ID del alumno debe ser un número entero.", ex);
        }
    }
}
