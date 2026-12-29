package org.example.Services;

import org.example.DTO.Asistencias;
import org.example.DTO.PorcentajeAsistenciaAlumno;
import org.example.Enums.EstadoAsistencia;
import org.example.Enums.EstadoInscripcion;
import org.example.Repositories.AlumnoDAO;
import org.example.Repositories.AsistenciaDAO;
import org.example.Repositories.CursoDAO;
import org.example.Repositories.InscripcionDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class AsistenciaService {
    private final AsistenciaDAO asistenciaDAO = new AsistenciaDAO();
    private final AlumnoDAO alumnoDAO = new AlumnoDAO();
    private final CursoDAO cursoDAO = new CursoDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();

    public boolean CrearAsistencia(String idCurso, String idAlumno, String fecha, String estado)
            throws SQLException {
        Asistencias asistencia = new Asistencias();
        asistencia.setIdCurso(idCurso);
        asistencia.setIdAlumno(idAlumno);
        asistencia.setEstado(estado);
        try {
            asistencia.setFecha(LocalDate.parse(fecha));
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new IllegalArgumentException("La fecha debe tener el formato YYYY-MM-DD.", ex);
        }
        return CrearAsistencia(asistencia);
    }

    public boolean CrearAsistencia(Asistencias asistencia) throws SQLException {
        validarYNormalizarAsistencia(asistencia);
        if (!alumnoDAO.existeAlumno(Integer.parseInt(asistencia.getIdAlumno()))) {
            throw new IllegalArgumentException("El alumno no existe.");
        }
        if (!cursoDAO.existeCurso(asistencia.getIdCurso())) {
            throw new IllegalArgumentException("El curso no existe.");
        }
        validarInscripcionActiva(asistencia);
        if (asistenciaDAO.existeAsistencia(
                asistencia.getIdAlumno(),
                asistencia.getIdCurso(),
                asistencia.getFecha())) {
            throw new IllegalArgumentException("Ya existe una asistencia registrada para este alumno, curso y fecha.");
        }
        if (!asistenciaDAO.CrearAsistencia(asistencia)) {
            throw new IllegalStateException("No se pudo registrar la asistencia.");
        }
        return true;
    }

    public void editarAsistencia(Asistencias asistencia) throws SQLException {
        validarYNormalizarAsistencia(asistencia);
        int id = parseId(asistencia.getId(), "asistencia");
        validarId(id);
        if (asistenciaDAO.BuscarPorId(id) == null) {
            throw new IllegalArgumentException("La asistencia no existe.");
        }
        if (!alumnoDAO.existeAlumno(Integer.parseInt(asistencia.getIdAlumno()))) {
            throw new IllegalArgumentException("El alumno no existe.");
        }
        if (!cursoDAO.existeCurso(asistencia.getIdCurso())) {
            throw new IllegalArgumentException("El curso no existe.");
        }
        validarInscripcionActiva(asistencia);
        if (asistenciaDAO.existeOtraAsistencia(
                asistencia.getIdAlumno(), asistencia.getIdCurso(), asistencia.getFecha(), id)) {
            throw new IllegalArgumentException("Ya existe otra asistencia para este alumno, curso y fecha.");
        }
        if (!asistenciaDAO.EditarAsistencia(asistencia)) {
            throw new IllegalStateException("No se pudo modificar la asistencia.");
        }
    }

    public List<Asistencias> buscarAsistencias(String idAlumno, String idCurso, String fecha)
            throws SQLException {
        String alumnoNormalizado = normalizarFiltroId(idAlumno, "alumno");
        String cursoNormalizado = normalizarFiltroId(idCurso, "curso");
        if (alumnoNormalizado != null
                && !alumnoDAO.existeAlumno(Integer.parseInt(alumnoNormalizado))) {
            throw new IllegalArgumentException("El alumno seleccionado no existe.");
        }
        if (cursoNormalizado != null && !cursoDAO.existeCurso(cursoNormalizado)) {
            throw new IllegalArgumentException("El curso seleccionado no existe.");
        }
        LocalDate fechaNormalizada = null;
        if (fecha != null && !fecha.isBlank()) {
            try {
                fechaNormalizada = LocalDate.parse(fecha.trim());
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("La fecha debe tener el formato YYYY-MM-DD.", ex);
            }
        }
        return asistenciaDAO.BuscarAsistencias(alumnoNormalizado, cursoNormalizado, fechaNormalizada);
    }

    public Asistencias BuscarAsistenciaPorId(int id) throws SQLException {
        validarId(id);
        Asistencias asistencia = asistenciaDAO.BuscarPorId(id);
        if (asistencia == null) {
            throw new IllegalArgumentException("No se encontró la asistencia.");
        }
        return asistencia;
    }

    public Asistencias BuscarAsistenciaPorId(String id) throws SQLException {
        return BuscarAsistenciaPorId(parseId(id, "asistencia"));
    }

    public String BuscarAsistencia(String idAlumno, String idCurso, Date fecha) throws SQLException {
        validarIds(idAlumno, idCurso);
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de asistencia no puede ser nula.");
        }
        return asistenciaDAO.BuscarAsistencia(
                idAlumno,
                idCurso,
                new java.sql.Date(fecha.getTime()).toLocalDate());
    }

    public double calcularPorcentajeAsistencia(String idAlumno, String idCurso) throws SQLException {
        validarIds(idAlumno, idCurso);
        if (!alumnoDAO.existeAlumno(Integer.parseInt(idAlumno))) {
            throw new IllegalArgumentException("El alumno no existe.");
        }
        if (!cursoDAO.existeCurso(idCurso)) {
            throw new IllegalArgumentException("El curso no existe.");
        }
        int total = asistenciaDAO.contarAsistencias(idAlumno, idCurso);
        if (total == 0) {
            return 0.0;
        }
        int presentes = asistenciaDAO.contarAsistenciasPresentes(idAlumno, idCurso);
        return presentes * 100.0 / total;
    }

    public List<PorcentajeAsistenciaAlumno> reportePorcentajeAsistenciaCurso(String idCurso, int anio)
            throws SQLException {
        validarId(idCurso, "curso");
        int cursoId = Integer.parseInt(idCurso);
        if (!cursoDAO.existeCurso(String.valueOf(cursoId))) {
            throw new IllegalArgumentException("El curso seleccionado no existe.");
        }
        Year cicloLectivo;
        try {
            cicloLectivo = Year.of(anio);
        } catch (java.time.DateTimeException ex) {
            throw new IllegalArgumentException("El año del ciclo lectivo no es válido.", ex);
        }
        LocalDate inicioCiclo = cicloLectivo.atDay(1);
        LocalDate inicioSiguienteCiclo = inicioCiclo.plusYears(1);
        return asistenciaDAO.listarPorcentajeAsistenciaPorCurso(
                cursoId,
                inicioCiclo,
                inicioSiguienteCiclo,
                EstadoInscripcion.PENDIENTE.getValor(),
                EstadoInscripcion.ACTIVA.getValor());
    }

    public List<Asistencias> ListarAsistencias() throws SQLException {
        return asistenciaDAO.ListarAsistencias();
    }

    public int normalizarEstadosAnteriores() throws SQLException {
        return asistenciaDAO.normalizarEstadosConocidos();
    }

    public Asistencias BuscarPorId(int id) throws SQLException {
        return BuscarAsistenciaPorId(id);
    }

    public void eliminarAsistencia(int id) throws SQLException {
        validarId(id);
        if (asistenciaDAO.BuscarPorId(id) == null) {
            throw new IllegalArgumentException("La asistencia no existe.");
        }
        if (!asistenciaDAO.eliminarAsistencia(id)) {
            throw new IllegalStateException("No se pudo eliminar la asistencia.");
        }
    }

    public void eliminarAsistencia(String id) throws SQLException {
        eliminarAsistencia(parseId(id, "asistencia"));
    }

    private void validarYNormalizarAsistencia(Asistencias asistencia) {
        if (asistencia == null) {
            throw new IllegalArgumentException("Los datos de la asistencia son obligatorios.");
        }
        validarIds(asistencia.getIdAlumno(), asistencia.getIdCurso());
        if (asistencia.getFecha() == null) {
            throw new IllegalArgumentException("La fecha de asistencia no puede ser nula.");
        }
        if (asistencia.getFecha().isAfter(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de asistencia no puede ser futura.");
        }
        EstadoAsistencia estado = EstadoAsistencia.desdeValor(asistencia.getEstado());
        if (estado == null) {
            throw new IllegalArgumentException("Seleccione un estado: Presente, Ausente o Justificada.");
        }
        asistencia.setEstado(estado.getValor());
    }

    private void validarInscripcionActiva(Asistencias asistencia) throws SQLException {
        boolean inscripto = inscripcionDAO.estaInscripto(
                Integer.parseInt(asistencia.getIdAlumno()),
                Integer.parseInt(asistencia.getIdCurso()),
                estadosQueOcupanCupo());
        if (!inscripto) {
            throw new IllegalArgumentException(
                    "El alumno no tiene una inscripción vigente en el curso seleccionado.");
        }
    }

    private List<String> estadosQueOcupanCupo() {
        return Arrays.stream(EstadoInscripcion.values())
                .filter(EstadoInscripcion::ocupaCupo)
                .map(EstadoInscripcion::getValor)
                .collect(Collectors.toList());
    }

    private String normalizarFiltroId(String valor, String entidad) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        validarId(valor.trim(), entidad);
        return valor.trim();
    }

    private void validarIds(String idAlumno, String idCurso) {
        validarId(idAlumno, "alumno");
        validarId(idCurso, "curso");
    }

    private void validarId(String valor, String entidad) {
        try {
            if (Integer.parseInt(valor) <= 0) {
                throw new IllegalArgumentException("El ID del " + entidad + " debe ser mayor que cero.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El ID del " + entidad + " debe ser un número válido.", e);
        }
    }

    private int parseId(String valor, String entidad) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El ID de " + entidad + " debe ser numérico.", ex);
        }
    }

    private void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de asistencia debe ser mayor que cero.");
        }
    }
}
