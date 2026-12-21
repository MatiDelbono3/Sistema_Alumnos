package org.example.Services;

import org.example.DTO.Alumnos;
import org.example.DTO.Cursos;
import org.example.DTO.Inscripciones;
import org.example.DTO.ResultadoAcademico;
import org.example.Enums.EstadoInscripcion;
import org.example.Repositories.AlumnoDAO;
import org.example.Repositories.CursoDAO;
import org.example.Repositories.InscripcionDAO;

import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class InscripcionService {
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final AlumnoDAO alumnoDAO = new AlumnoDAO();
    private final CursoDAO cursoDAO = new CursoDAO();

    public void insertarInscripciones(String idAlumno, String idCurso, String fecha, String estado)
            throws SQLException {
        Inscripciones inscripcion = new Inscripciones();
        inscripcion.setId_Alumno(idAlumno);
        inscripcion.setId_Curso(idCurso);
        inscripcion.setFechaInscripcion(parseFechaInscripcion(fecha));
        inscripcion.setEstado(estado);
        insertarInscripciones(inscripcion);
    }

    public void insertarInscripciones(Inscripciones inscripcion) throws SQLException {
        if (inscripcion == null) {
            throw new IllegalArgumentException("Los datos de la inscripción son obligatorios.");
        }
        int idAlumno = validarId(inscripcion.getId_Alumno(), "alumno");
        int idCurso = validarId(inscripcion.getId_Curso(), "curso");
        if (inscripcion.getFechaInscripcion() == null) {
            throw new IllegalArgumentException("La fecha de inscripción es obligatoria.");
        }
        EstadoInscripcion estado = validarEstado(inscripcion.getEstado());
        inscripcion.setEstado(estado.getValor());
        if (!alumnoDAO.existeAlumno(idAlumno)) {
            throw new IllegalArgumentException("El alumno no existe.");
        }
        if (!cursoDAO.existeCurso(String.valueOf(idCurso))) {
            throw new IllegalArgumentException("El curso no existe.");
        }
        List<String> estadosQueOcupanCupo = estadosQueOcupanCupo();
        if (inscripcionDAO.estaInscripto(idAlumno, idCurso, estadosQueOcupanCupo)) {
            throw new IllegalArgumentException("El alumno ya está inscripto al curso.");
        }
        Cursos curso = cursoDAO.ObtenerCursoPorId(idCurso);
        if (curso == null) {
            throw new IllegalArgumentException("El curso no existe.");
        }
        if (curso.getCupo_Maximo()
                <= inscripcionDAO.ContarAlumnosInscriptos(idCurso, estadosQueOcupanCupo)) {
            throw new IllegalArgumentException("El curso no tiene cupos disponibles.");
        }
        if (inscripcion.getFechaInscripcion().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de inscripción no puede ser futura.");
        }
        inscripcionDAO.insertarInscripciones(
                idAlumno, idCurso, inscripcion.getFechaInscripcion(), inscripcion.getEstado());
    }

    public Inscripciones ObtenerInscripcionesPorId(String id) throws SQLException {
        int idInscripcion = validarId(id, "inscripción");
        Inscripciones inscripcion = inscripcionDAO.ObtenerInscripcionesPorId(idInscripcion);
        if (inscripcion == null) {
            throw new IllegalArgumentException("La inscripción no existe.");
        }
        return inscripcion;
    }

    public void editarInscripcion(Inscripciones inscripcion, String notaExamen) throws SQLException {
        if (inscripcion == null) {
            throw new IllegalArgumentException("Debe seleccionar una inscripción.");
        }
        int id = validarId(inscripcion.getId(), "inscripción");
        Inscripciones existente = inscripcionDAO.ObtenerInscripcionesPorId(id);
        if (existente == null) {
            throw new IllegalArgumentException("La inscripción no existe.");
        }
        EstadoInscripcion estado = validarEstado(inscripcion.getEstado());
        BigDecimal nota = parseNotaExamen(notaExamen);
        EstadoInscripcion estadoAnterior = EstadoInscripcion.desdeValor(existente.getEstado());
        if (estado.ocupaCupo() && (estadoAnterior == null || !estadoAnterior.ocupaCupo())) {
            int idAlumno = validarId(existente.getId_Alumno(), "alumno");
            int idCurso = validarId(existente.getId_Curso(), "curso");
            List<String> estadosQueOcupanCupo = estadosQueOcupanCupo();
            if (inscripcionDAO.existeOtraInscripcionActiva(idAlumno, idCurso, id, estadosQueOcupanCupo)) {
                throw new IllegalArgumentException("El alumno ya tiene una inscripción activa para este curso.");
            }
            Cursos curso = cursoDAO.ObtenerCursoPorId(idCurso);
            if (curso == null) {
                throw new IllegalArgumentException("El curso no existe.");
            }
            if (curso.getCupo_Maximo()
                    <= inscripcionDAO.ContarAlumnosInscriptos(idCurso, estadosQueOcupanCupo)) {
                throw new IllegalArgumentException("El curso no tiene cupos disponibles.");
            }
        }
        inscripcion.setEstado(estado.getValor());
        inscripcion.setNotaExamen(nota);
        if (!inscripcionDAO.editarInscripcion(id, inscripcion.getEstado(), nota)) {
            throw new IllegalStateException("No se pudo modificar la inscripción.");
        }
    }

    public List<Inscripciones> BuscarInscripcionesPorAlumno(String idAlumno) throws SQLException {
        int id = validarId(idAlumno, "alumno");
        if (!alumnoDAO.existeAlumno(id)) {
            throw new IllegalArgumentException("Alumno no encontrado.");
        }
        return inscripcionDAO.BuscarInscripcionesPorAlumno(id);
    }

    public List<Inscripciones> BuscarInscripcionesPorCurso(String idCurso) throws SQLException {
        int id = validarId(idCurso, "curso");
        if (!cursoDAO.existeCurso(String.valueOf(id))) {
            throw new IllegalArgumentException("Curso no encontrado.");
        }
        return inscripcionDAO.BuscarInscripcionesPorCurso(id);
    }

    public List<ResultadoAcademico> BuscarCursosPorAlumno(String idAlumno) throws SQLException {
        int id = validarId(idAlumno, "alumno");
        if (!alumnoDAO.existeAlumno(id)) {
            throw new IllegalArgumentException("Alumno no encontrado.");
        }
        return agregarEstadoAcademico(inscripcionDAO.buscarCursosPorAlumno(id));
    }

    public List<ResultadoAcademico> BuscarAlumnosPorCurso(String idCurso) throws SQLException {
        int id = validarId(idCurso, "curso");
        if (!cursoDAO.existeCurso(String.valueOf(id))) {
            throw new IllegalArgumentException("Curso no encontrado.");
        }
        return agregarEstadoAcademico(inscripcionDAO.buscarAlumnosPorCurso(id));
    }

    public List<Inscripciones> ListarInscripciones() throws SQLException {
        return inscripcionDAO.ListarInscripciones();
    }

    public void EliminarInscripcion(String id) throws SQLException {
        int idInscripcion = validarId(id, "inscripción");
        if (!inscripcionDAO.existeInscripcion(idInscripcion)) {
            throw new IllegalArgumentException("La inscripción no existe.");
        }
        if (!inscripcionDAO.eliminarInscripcion(idInscripcion)) {
            throw new IllegalStateException("No se pudo eliminar la inscripción.");
        }
    }

    private int validarId(String valor, String entidad) {
        try {
            int id = Integer.parseInt(valor);
            if (id <= 0) {
                throw new IllegalArgumentException("El ID del " + entidad + " debe ser mayor que cero.");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El ID del " + entidad + " debe ser numérico.", e);
        }
    }

    private EstadoInscripcion validarEstado(String valor) {
        EstadoInscripcion estado = EstadoInscripcion.desdeValor(valor);
        if (estado == null) {
            throw new IllegalArgumentException(
                    "Seleccione un estado válido: Pendiente, Activa o Cancelada.");
        }
        return estado;
    }

    private List<ResultadoAcademico> agregarEstadoAcademico(List<ResultadoAcademico> resultados) {
        for (ResultadoAcademico resultado : resultados) {
            resultado.setEstadoAcademico(determinarEstadoAcademico(resultado.getNotaExamen()));
        }
        return resultados;
    }

    public static String determinarEstadoAcademico(BigDecimal nota) {
        if (nota == null) {
            return "Sin nota";
        }
        return nota.compareTo(BigDecimal.valueOf(6)) >= 0 ? "APROBADO" : "NO APROBADO";
    }

    public static BigDecimal parseNotaExamen(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String normalizado = valor.trim().replace(',', '.');
        try {
            BigDecimal nota = new BigDecimal(normalizado);
            if (nota.compareTo(BigDecimal.ONE) < 0 || nota.compareTo(BigDecimal.TEN) > 0) {
                throw new IllegalArgumentException("La nota del examen debe estar entre 1 y 10.");
            }
            if (nota.stripTrailingZeros().scale() > 2) {
                throw new IllegalArgumentException("La nota puede tener como máximo dos decimales.");
            }
            return nota;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingrese una nota numérica válida.", ex);
        }
    }

    private List<String> estadosQueOcupanCupo() {
        return Arrays.stream(EstadoInscripcion.values())
                .filter(EstadoInscripcion::ocupaCupo)
                .map(EstadoInscripcion::getValor)
                .collect(Collectors.toList());
    }

    public static LocalDate parseFechaInscripcion(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            throw new IllegalArgumentException("La fecha de inscripción es obligatoria.");
        }
        try {
            return LocalDate.parse(fecha);
        } catch (DateTimeParseException ignored) {
            DateTimeFormatter formatoDiaMesAnio = DateTimeFormatter.ofPattern("d/M/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);
            try {
                return LocalDate.parse(fecha, formatoDiaMesAnio);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException(
                        "Ingrese una fecha válida en formato dd/MM/aaaa o aaaa-MM-dd.", ex);
            }
        }
    }
}
