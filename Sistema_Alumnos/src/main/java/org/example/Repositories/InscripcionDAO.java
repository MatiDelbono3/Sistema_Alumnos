package org.example.Repositories;
import org.example.Connections.Connections;
import org.example.DTO.Alumnos;
import org.example.DTO.Cursos;
import org.example.DTO.Inscripciones;
import org.example.DTO.ResultadoAcademico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InscripcionDAO {
    private final Connections cn=new Connections();

    public void insertarInscripciones(
            int idAlumno, int idCurso, java.time.LocalDate fechaInscripcion, String estado) throws SQLException {
        String Sql="insert into inscripciones ( estudiante_id, curso_id, fecha_inscripcion, estado) VALUES (?, ?, ?, ?)";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(Sql)){
            ps.setInt(1, idAlumno);
            ps.setInt(2, idCurso);
            ps.setDate(3, Date.valueOf(fechaInscripcion));
            ps.setString(4, estado);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas != 1) {
                throw new SQLException("No se insertó la inscripción en la base de datos.");
            }
        }
    }
    public List<Inscripciones> ListarInscripciones() throws SQLException {
        List<Inscripciones>ListaInscripciones=new ArrayList<>();
        String Sql="Select * from inscripciones ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql));
             ResultSet rs=ps.executeQuery()){
            while (rs.next()){
                Inscripciones inscripcion=new Inscripciones();
                inscripcion.setId(rs.getInt("id"));
                inscripcion.setId_Alumno(rs.getString("estudiante_id"));
                inscripcion.setId_Curso(rs.getString("curso_id"));
                inscripcion.setFechaInscripcion(rs.getDate("fecha_inscripcion").toLocalDate());
                inscripcion.setEstado(rs.getString("estado"));
                inscripcion.setNotaExamen(rs.getBigDecimal("nota_examen"));
                ListaInscripciones.add(inscripcion);

            }
        }
        return ListaInscripciones;
    }
public int ContarAlumnosInscriptos(int idCurso, List<String> estados) throws SQLException {
    String placeholders = String.join(",", java.util.Collections.nCopies(estados.size(), "?"));
    String Sql = "SELECT COUNT(*) FROM inscripciones WHERE curso_id = ? AND estado IN (" + placeholders + ")";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(Sql)) {
            ps.setInt(1, idCurso);
            for (int i = 0; i < estados.size(); i++) {
                ps.setString(i + 2, estados.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo contar las inscripciones del curso.");
}
    public Inscripciones ObtenerInscripcionesPorId(int id) throws SQLException {
        Inscripciones inscripcionPorId=new Inscripciones();
        String Sql="Select * from inscripciones WHERE Id= ? ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(Sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    inscripcionPorId.setId(rs.getInt("id"));
                    inscripcionPorId.setId_Alumno(rs.getString("estudiante_id"));
                    inscripcionPorId.setId_Curso(rs.getString("curso_id"));
                    inscripcionPorId.setFechaInscripcion(rs.getDate("fecha_inscripcion").toLocalDate());
                    inscripcionPorId.setEstado(rs.getString("estado"));
                    inscripcionPorId.setNotaExamen(rs.getBigDecimal("nota_examen"));
                    return inscripcionPorId;
                }
            }
        }
        return null;
    }
    public boolean estaInscripto(int idAlumno, int idCurso, List<String> estadosActivos) throws SQLException {
        String placeholders = String.join(",", java.util.Collections.nCopies(estadosActivos.size(), "?"));
        String Sql = "SELECT 1 FROM inscripciones WHERE estudiante_id = ? AND curso_id = ? "
                + "AND estado IN (" + placeholders + ") LIMIT 1";
        try (Connection conexion = cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(Sql)) {

            ps.setInt(1, idAlumno);
            ps.setInt(2, idCurso);
            for (int i = 0; i < estadosActivos.size(); i++) {
                ps.setString(i + 3, estadosActivos.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        }
    }

    public boolean existeOtraInscripcionActiva(
            int idAlumno, int idCurso, int idInscripcion, List<String> estadosActivos) throws SQLException {
        String placeholders = String.join(",", java.util.Collections.nCopies(estadosActivos.size(), "?"));
        String sql = "SELECT 1 FROM inscripciones WHERE estudiante_id = ? AND curso_id = ? AND id <> ? "
                + "AND estado IN (" + placeholders + ") LIMIT 1";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setInt(1, idAlumno);
            statement.setInt(2, idCurso);
            statement.setInt(3, idInscripcion);
            for (int i = 0; i < estadosActivos.size(); i++) {
                statement.setString(i + 4, estadosActivos.get(i));
            }
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }
    public boolean tieneAlumnosInscriptos( int idCurso) throws SQLException {
        String Sql="SELECT 1\n" +
                "FROM inscripciones\n" +
                "WHERE curso_id = ?\n" +
                "LIMIT 1; ";
        try (Connection conexion = cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(Sql)) {

            ps.setInt(1, idCurso);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    public List<ResultadoAcademico> buscarAlumnosPorCurso(int idCurso) throws SQLException {
        List<ResultadoAcademico> alumnosPorCurso = new ArrayList<>();
        String sql = "SELECT e.id AS alumno_id, e.Nombre AS alumno_nombre, "
                + "e.Apellido AS alumno_apellido, e.Correo_electronico AS alumno_correo, "
                + "c.id AS curso_id, c.nombre_curso, c.nivel, c.cupo_maximo, i.nota_examen "
                + "FROM estudiantes e "
                + "INNER JOIN inscripciones i ON e.id = i.estudiante_id "
                + "INNER JOIN cursos c ON c.id = i.curso_id "
                + "WHERE i.curso_id = ?";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
             ps.setInt(1, idCurso);
             try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alumnosPorCurso.add(mapResultadoAcademico(rs));
                }
            }
        }
        return alumnosPorCurso;
    }
    public List<Inscripciones>BuscarInscripcionesPorAlumno(int idAlumno) throws SQLException {
        List<Inscripciones>inscripcionesPorAlumno=new ArrayList<>();
        String Sql=" SELECT i.*\n" +
                "        FROM inscripciones i\n" +
                "        INNER JOIN estudiantes e\n" +
                "            ON e.id = i.estudiante_id\n" +
                "        WHERE i.estudiante_id = ? ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql))){
            ps.setInt(1, idAlumno);
            ResultSet rs=ps.executeQuery();
            while (rs.next()){
                Inscripciones inscripcion =new Inscripciones();
                inscripcion.setId(rs.getInt("id"));
                inscripcion.setId_Alumno(rs.getString("estudiante_id"));
                inscripcion.setId_Curso(rs.getString("curso_id"));
                inscripcion.setFechaInscripcion(rs.getDate("fecha_inscripcion").toLocalDate());
                inscripcion.setEstado(rs.getString("estado"));
                inscripcion.setNotaExamen(rs.getBigDecimal("nota_examen"));
                inscripcionesPorAlumno.add(inscripcion);
            }
            rs.close();
        }
        return inscripcionesPorAlumno ;
    }
    public List<Inscripciones>BuscarInscripcionesPorCurso(int idCurso) throws SQLException {
        List<Inscripciones>inscripcionesPorAlumno=new ArrayList<>();
        String Sql=" SELECT i.*\n" +
                "        FROM inscripciones i\n" +
                "        INNER JOIN cursos c\n" +
                "            ON c.id = i.curso_id\n" +
                "        WHERE i.curso_id = ? ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql))){
            ps.setInt(1, idCurso);
            ResultSet rs=ps.executeQuery();
            while (rs.next()){
                Inscripciones inscripcion =new Inscripciones();
                inscripcion.setId(rs.getInt("id"));
                inscripcion.setId_Alumno(rs.getString("estudiante_id"));
                inscripcion.setId_Curso(rs.getString("curso_id"));
                inscripcion.setFechaInscripcion(rs.getDate("fecha_inscripcion").toLocalDate());
                inscripcion.setEstado(rs.getString("estado"));
                inscripcion.setNotaExamen(rs.getBigDecimal("nota_examen"));
                inscripcionesPorAlumno.add(inscripcion);
            }
            rs.close();
        }
        return inscripcionesPorAlumno ;
    }
    public List<ResultadoAcademico> buscarCursosPorAlumno(int idAlumno) throws SQLException {
        List<ResultadoAcademico> cursosPorAlumno = new ArrayList<>();
        String sql = "SELECT e.id AS alumno_id, e.Nombre AS alumno_nombre, "
                + "e.Apellido AS alumno_apellido, e.Correo_electronico AS alumno_correo, "
                + "c.id AS curso_id, c.nombre_curso, c.nivel, c.cupo_maximo, i.nota_examen "
                + "FROM cursos c "
                + "INNER JOIN inscripciones i ON c.id = i.curso_id "
                + "INNER JOIN estudiantes e ON e.id = i.estudiante_id "
                + "WHERE i.estudiante_id = ?";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idAlumno);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cursosPorAlumno.add(mapResultadoAcademico(rs));
                }
            }
        }
        return cursosPorAlumno;
    }

    private ResultadoAcademico mapResultadoAcademico(ResultSet rs) throws SQLException {
        ResultadoAcademico resultado = new ResultadoAcademico();
        resultado.setIdAlumno(rs.getString("alumno_id"));
        resultado.setNombreAlumno(rs.getString("alumno_nombre"));
        resultado.setApellidoAlumno(rs.getString("alumno_apellido"));
        resultado.setCorreoAlumno(rs.getString("alumno_correo"));
        resultado.setIdCurso(rs.getString("curso_id"));
        resultado.setNombreCurso(rs.getString("nombre_curso"));
        resultado.setNivel(rs.getString("nivel"));
        resultado.setCupoMaximo(rs.getInt("cupo_maximo"));
        resultado.setNotaExamen(rs.getBigDecimal("nota_examen"));
        return resultado;
    }
    public boolean existeInscripcion(int idInscripcion) throws SQLException {
        String Sql2="Select 1 from inscripciones WHERE id= ? LIMIT 1 ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(Sql2)) {
             ps.setInt(1, idInscripcion);
             try (ResultSet rs = ps.executeQuery()) {
                 return rs.next();
             }
        }
    }
    public boolean aproboNivel(int idAlumno, String nivel) throws SQLException {
        String Sql3="SELECT 1\n" +
                "FROM inscripciones i\n" +
                "JOIN cursos c ON i.curso_id = c.id\n" +
                "WHERE i.estudiante_id = ?\n" +
                "  AND c.nivel = ?\n" +
                "  AND i.nota_examen >= 6\n" +
                "LIMIT 1; ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql3))){
             ps.setInt(1,idAlumno);
             ps.setString(2, nivel);
             try (ResultSet rs = ps.executeQuery()) {
                 return rs.next();
             }
        }
    }


    public boolean editarInscripcion(int idInscripcion, String estado, java.math.BigDecimal notaExamen)
            throws SQLException {
        String sql = "UPDATE inscripciones SET estado = ?, nota_examen = ? WHERE id = ?";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = (conexion.prepareStatement(sql))){
            ps.setString(1, estado);
            if (notaExamen == null) {
                ps.setNull(2, Types.DECIMAL);
            } else {
                ps.setBigDecimal(2, notaExamen);
            }
            ps.setInt(3, idInscripcion);
            int filasAfectadas=ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    public boolean eliminarInscripcion(int id) throws SQLException {
        String sql="delete from inscripciones where Id=?";
        try (Connection conexion =cn.Connect();
             PreparedStatement ps = (conexion.prepareStatement(sql))){
            ps.setInt( 1, id);

            int filasAfectadas= ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }
}
