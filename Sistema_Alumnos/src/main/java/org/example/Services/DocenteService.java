package org.example.Services;

import org.example.DTO.Cursos;
import org.example.DTO.Docentes;
import org.example.Repositories.DocenteDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.List;

public class DocenteService {
    private final DocenteDAO docenteDAO = new DocenteDAO();

    public boolean CrearDocente(Docentes docente) throws SQLException {
        return CrearDocente(docente, null, null);
    }

    public boolean CrearDocente(Docentes docente, String fechaNacimiento, String fechaContratacion)
            throws SQLException {
        if (docente != null && fechaNacimiento != null && fechaContratacion != null) {
            try {
                docente.setFecha_nacimiento(java.sql.Date.valueOf(LocalDate.parse(fechaNacimiento)));
                docente.setFecha_contratacion(java.sql.Date.valueOf(LocalDate.parse(fechaContratacion)));
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Las fechas deben tener el formato YYYY-MM-DD.", ex);
            }
        }
        validarDocente(docente);
        docente.setCorreo_electronico(normalizarCorreo(docente.getCorreo_electronico()));
        if (docenteDAO.existeCorreo(docente.getCorreo_electronico())) {
            throw new IllegalArgumentException("Ya existe un docente con ese correo.");
        }
        if (!docenteDAO.insertarDocentes(docente)) {
            throw new IllegalStateException("No se pudo registrar el docente.");
        }
        return true;
    }

    public boolean editarCorreo(String nuevoCorreo, String idDocente) throws SQLException {
        validarCorreo(nuevoCorreo);
        nuevoCorreo = normalizarCorreo(nuevoCorreo);
        validarId(idDocente);
        if (!docenteDAO.existeDocente(idDocente)) {
            throw new IllegalArgumentException("El docente no existe.");
        }
        if (docenteDAO.existeCorreo(nuevoCorreo)) {
            throw new IllegalArgumentException("Ya existe un docente con ese correo.");
        }
        if (!docenteDAO.editarCorreo(nuevoCorreo, idDocente)) {
            throw new IllegalStateException("No se pudo actualizar el correo del docente.");
        }
        return true;
    }

    public List<Docentes> listarDocentes() throws SQLException {
        return docenteDAO.ListarDocentes();
    }

    public Docentes ObtenerDocentePorId(int id) throws SQLException {
        validarId(String.valueOf(id));
        Docentes docente = docenteDAO.ObtenerDocentePorId(id);
        if (docente == null) {
            throw new IllegalArgumentException("Docente inexistente.");
        }
        return docente;
    }

    public Docentes ObtenerDocentePorId(String id) throws SQLException {
        validarId(id);
        return ObtenerDocentePorId(Integer.parseInt(id));
    }

    public List<Docentes> buscarDocentesPorNombre(String nombre) throws SQLException {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Ingrese el nombre del docente.");
        }
        return docenteDAO.DocentesPorNombre(nombre.trim());
    }

    public List<Cursos> listarCursosPorDocente(String idDocente) throws SQLException {
        validarId(idDocente);
        if (!docenteDAO.existeDocente(idDocente)) {
            throw new IllegalArgumentException("El docente no existe.");
        }
        return docenteDAO.CursosAsignados(idDocente);
    }

    public List<Docentes> listarActivos() throws SQLException {
        return docenteDAO.ListarActivos();
    }

    public boolean eliminarDocente(String idDocente) throws SQLException {
        validarId(idDocente);
        if (!docenteDAO.existeDocente(idDocente)) {
            throw new IllegalArgumentException("El docente no existe.");
        }
        if (!docenteDAO.eliminarDocente(idDocente)) {
            throw new IllegalStateException("No se pudo eliminar el docente.");
        }
        return true;
    }

    private void validarDocente(Docentes docente) {
        if (docente == null) {
            throw new IllegalArgumentException("Los datos del docente son obligatorios.");
        }
        validarTexto(docente.getNombre(), "El nombre es obligatorio.");
        validarTexto(docente.getApellido(), "El apellido es obligatorio.");
        validarCorreo(docente.getCorreo_electronico());

        Date nacimiento = docente.getFecha_nacimiento();
        Date contratacion = docente.getFecha_contratacion();
        if (nacimiento == null || contratacion == null) {
            throw new IllegalArgumentException("Las fechas de nacimiento y contratación son obligatorias.");
        }
        if (nacimiento.after(new Date())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        if (contratacion.before(nacimiento)) {
            throw new IllegalArgumentException("La contratación no puede ser anterior al nacimiento.");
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

    private void validarId(String id) {
        try {
            if (id == null || Integer.parseInt(id) <= 0) {
                throw new IllegalArgumentException("El ID del docente debe ser mayor que cero.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El ID del docente debe ser numérico.", e);
        }
    }
}
