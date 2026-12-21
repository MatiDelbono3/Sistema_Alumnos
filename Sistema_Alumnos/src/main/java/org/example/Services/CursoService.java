package org.example.Services;

import org.example.DTO.Cursos;
import org.example.Repositories.CursoDAO;
import org.example.Repositories.InscripcionDAO;

import java.sql.SQLException;
import java.util.List;

public class CursoService {
    private final CursoDAO cursoDAO = new CursoDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();

    public void registrarCurso(String nombre, String nivel, String cupo) throws SQLException {
        Cursos curso = new Cursos();
        curso.setNombre_curso(nombre);
        curso.setNivel(nivel);
        curso.setCupo_Maximo(parseCupo(cupo));
        registrarCurso(curso);
    }

    public void registrarCurso(Cursos curso) throws SQLException {
        validarCurso(curso);
        if (cursoDAO.insertarCurso(curso) != 1) {
            throw new IllegalStateException("No se pudo registrar el curso.");
        }
    }

    public List<Cursos> listarCursos() throws SQLException {
        return cursoDAO.ListarCursos();
    }

    public void editarCurso(Cursos curso) throws SQLException {
        if (curso == null) {
            throw new IllegalArgumentException("Debe indicar el curso a modificar.");
        }
        validarId(curso.getId());
        if (curso.getCupo_Maximo() <= 0) {
            throw new IllegalArgumentException("El cupo debe ser mayor que cero.");
        }
        if (!cursoDAO.existeCurso(curso.getId())) {
            throw new IllegalArgumentException("El curso no existe.");
        }
        if (!cursoDAO.editarCurso(curso)) {
            throw new IllegalStateException("No se pudo modificar el curso.");
        }
    }

    public void editarCupo(String id, String cupo) throws SQLException {
        if (cupo == null || cupo.isBlank()) {
            throw new IllegalArgumentException("Ingrese el nuevo cupo.");
        }
        Cursos curso = new Cursos();
        curso.setId(id);
        curso.setCupo_Maximo(parseCupo(cupo));
        editarCurso(curso);
    }

    public void eliminarCurso(Cursos curso) throws SQLException {
        if (curso == null) {
            throw new IllegalArgumentException("Debe seleccionar un curso.");
        }
        validarId(curso.getId());
        if (!cursoDAO.existeCurso(curso.getId())) {
            throw new IllegalArgumentException("El curso no existe.");
        }
        if (inscripcionDAO.tieneAlumnosInscriptos(Integer.parseInt(curso.getId()))) {
            throw new IllegalArgumentException("No se puede eliminar un curso con inscripciones.");
        }
        if (!cursoDAO.eliminarCurso(curso)) {
            throw new IllegalStateException("No se pudo eliminar el curso.");
        }
    }

    public Cursos BuscarCurso(Cursos curso) throws SQLException {
        if (curso == null) {
            throw new IllegalArgumentException("Debe indicar el curso a buscar.");
        }
        validarId(curso.getId());
        Cursos encontrado = cursoDAO.BuscarCurso(curso);
        if (encontrado == null) {
            throw new IllegalArgumentException("El curso no existe.");
        }
        return encontrado;
    }

    private void validarCurso(Cursos curso) {
        if (curso == null) {
            throw new IllegalArgumentException("Los datos del curso son obligatorios.");
        }
        if (curso.getNombre_curso() == null || curso.getNombre_curso().isBlank()) {
            throw new IllegalArgumentException("El nombre del curso es obligatorio.");
        }
        if (curso.getNivel() == null || curso.getNivel().isBlank()) {
            throw new IllegalArgumentException("El nivel del curso es obligatorio.");
        }
        if (curso.getCupo_Maximo() <= 0) {
            throw new IllegalArgumentException("El cupo debe ser mayor que cero.");
        }
    }

    private void validarId(String id) {
        try {
            if (id == null || Integer.parseInt(id) <= 0) {
                throw new IllegalArgumentException("El ID del curso debe ser mayor que cero.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El ID del curso debe ser numérico.", e);
        }
    }

    private int parseCupo(String cupo) {
        if (cupo == null || cupo.isBlank()) {
            throw new IllegalArgumentException("El cupo es obligatorio.");
        }
        try {
            return Integer.parseInt(cupo);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El cupo debe ser un número entero.", ex);
        }
    }
}
