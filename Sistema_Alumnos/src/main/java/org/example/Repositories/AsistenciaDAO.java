package org.example.Repositories;
import org.example.Connections.Connections;
import org.example.DTO.Asistencias;
import org.example.DTO.PorcentajeAsistenciaAlumno;
import org.example.Enums.EstadoAsistencia;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AsistenciaDAO {
    private final Connections cn=new Connections();

    public int normalizarEstadosConocidos() throws SQLException {
        String sql = "UPDATE asistencias SET estado = CASE LOWER(TRIM(estado)) "
                + "WHEN 'presente' THEN ? WHEN 'ausente' THEN ? WHEN 'justificada' THEN ? END "
                + "WHERE LOWER(TRIM(estado)) IN ('presente', 'ausente', 'justificada') "
                + "AND CAST(TRIM(estado) AS BINARY) NOT IN "
                + "(CAST(? AS BINARY), CAST(? AS BINARY), CAST(? AS BINARY))";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, EstadoAsistencia.PRESENTE.getValor());
            statement.setString(2, EstadoAsistencia.AUSENTE.getValor());
            statement.setString(3, EstadoAsistencia.JUSTIFICADA.getValor());
            statement.setString(4, EstadoAsistencia.PRESENTE.getValor());
            statement.setString(5, EstadoAsistencia.AUSENTE.getValor());
            statement.setString(6, EstadoAsistencia.JUSTIFICADA.getValor());
            return statement.executeUpdate();
        }
    }
public boolean CrearAsistencia(Asistencias asistencia) throws SQLException {
    String Sql="Insert into asistencias (alumno_id, curso_id, fecha, estado) VALUES (?, ?, ?, ?)";
    try (Connection conexion=cn.Connect();
         PreparedStatement ps=conexion.prepareStatement(Sql)){
         ps.setString(1, asistencia.getIdAlumno());
         ps.setString(2, asistencia.getIdCurso());
         ps.setDate(3, Date.valueOf(asistencia.getFecha()));
         ps.setString(4, asistencia.getEstado());
        return ps.executeUpdate() == 1;
    }
}

    public boolean existeOtraAsistencia(String idAlumno, String idCurso, LocalDate fecha, int idExcluir)
            throws SQLException {
        String sql = "SELECT 1 FROM asistencias WHERE alumno_id = ? AND curso_id = ? "
                + "AND fecha = ? AND id <> ? LIMIT 1";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, idAlumno);
            statement.setString(2, idCurso);
            statement.setDate(3, Date.valueOf(fecha));
            statement.setInt(4, idExcluir);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean EditarAsistencia(Asistencias asistencia) throws SQLException {
        String sql = "UPDATE asistencias SET alumno_id = ?, curso_id = ?, fecha = ?, estado = ? WHERE id = ?";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, asistencia.getIdAlumno());
            statement.setString(2, asistencia.getIdCurso());
            statement.setDate(3, Date.valueOf(asistencia.getFecha()));
            statement.setString(4, asistencia.getEstado());
            statement.setInt(5, Integer.parseInt(asistencia.getId()));
            int filasActualizadas = statement.executeUpdate();
            if (filasActualizadas > 0) {
                return true;
            }
            try (PreparedStatement verificacion = conexion.prepareStatement(
                    "SELECT 1 FROM asistencias WHERE id = ? LIMIT 1")) {
                verificacion.setInt(1, Integer.parseInt(asistencia.getId()));
                try (ResultSet rs = verificacion.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    public List<Asistencias> BuscarAsistencias(String idAlumno, String idCurso, LocalDate fecha)
            throws SQLException {
        List<Asistencias> asistencias = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id, alumno_id, curso_id, fecha, estado FROM asistencias WHERE 1 = 1");
        if (idAlumno != null) {
            sql.append(" AND alumno_id = ?");
        }
        if (idCurso != null) {
            sql.append(" AND curso_id = ?");
        }
        if (fecha != null) {
            sql.append(" AND fecha = ?");
        }
        sql.append(" ORDER BY fecha DESC, id DESC");

        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql.toString())) {
            int parameter = 1;
            if (idAlumno != null) {
                statement.setString(parameter++, idAlumno);
            }
            if (idCurso != null) {
                statement.setString(parameter++, idCurso);
            }
            if (fecha != null) {
                statement.setDate(parameter, Date.valueOf(fecha));
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    asistencias.add(mapAsistencia(rs));
                }
            }
        }
        return asistencias;
    }

    private Asistencias mapAsistencia(ResultSet rs) throws SQLException {
        Asistencias asistencia = new Asistencias();
        asistencia.setId(rs.getString("id"));
        asistencia.setIdAlumno(rs.getString("alumno_id"));
        asistencia.setIdCurso(rs.getString("curso_id"));
        asistencia.setFecha(rs.getDate("fecha").toLocalDate());
        String estado = rs.getString("estado");
        EstadoAsistencia estadoConocido = EstadoAsistencia.desdeValor(estado);
        asistencia.setEstado(estadoConocido == null ? estado : estadoConocido.getValor());
        return asistencia;
    }

    public String BuscarAsistencia(String idAlumno, String idCurso, LocalDate fecha) throws SQLException {
    String sql="select estado from asistencias WHERE alumno_id= ? AND curso_id = ? AND fecha= ?";
    try (Connection conexion=cn.Connect();
         PreparedStatement ps= conexion.prepareStatement(sql)){
         ps.setString(1,idAlumno);
         ps.setString(2, idCurso);
         ps.setDate(3, Date.valueOf(fecha));
        try (ResultSet rs = ps.executeQuery()) {
        if (rs. next() ){
            return rs.getString(1);
        }
        }
        return null;
    }
    }

    public boolean existeAsistencia(String idAlumno, String idCurso, LocalDate fecha) throws SQLException {
        String sql = "SELECT 1 FROM asistencias WHERE alumno_id = ? AND curso_id = ? AND fecha = ? LIMIT 1";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, idAlumno);
            statement.setString(2, idCurso);
            statement.setDate(3, Date.valueOf(fecha));
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Asistencias BuscarPorId(int id) throws SQLException {
        Asistencias asistencia = null;
        String sql = "SELECT * FROM asistencias WHERE Id = ?";
        try (Connection conexion = cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                asistencia = mapAsistencia(rs);
            }
            }
        }
        return asistencia;
    }
    public int contarAsistencias(String idAlumno, String idCurso) throws SQLException {
        return contar("SELECT COUNT(*) FROM asistencias WHERE alumno_id = ? AND curso_id = ?",
                idAlumno, idCurso);
    }

    public int contarAsistenciasPresentes(String idAlumno, String idCurso) throws SQLException {
        return contar("SELECT COUNT(*) FROM asistencias WHERE alumno_id = ? AND curso_id = ? "
                        + "AND LOWER(TRIM(estado)) = LOWER('Presente')",
                idAlumno, idCurso);
    }

    public List<PorcentajeAsistenciaAlumno> listarPorcentajeAsistenciaPorCurso(
            int idCurso, LocalDate inicio, LocalDate finExclusivo, String estadoPendiente, String estadoActivo)
            throws SQLException {
        String sql = "SELECT e.Id, e.Nombre, e.Apellido, COUNT(a.id) AS total_asistencias, "
                + "SUM(CASE WHEN LOWER(TRIM(a.estado)) = 'presente' THEN 1 ELSE 0 END) "
                + "AS asistencias_presentes "
                + "FROM (SELECT DISTINCT estudiante_id FROM inscripciones "
                + "WHERE curso_id = ? AND estado IN (?, ?)) i "
                + "INNER JOIN estudiantes e ON e.Id = i.estudiante_id "
                + "LEFT JOIN asistencias a ON a.alumno_id = e.Id AND a.curso_id = ? "
                + "AND a.fecha >= ? AND a.fecha < ? "
                + "GROUP BY e.Id, e.Nombre, e.Apellido "
                + "ORDER BY e.Apellido, e.Nombre, e.Id";
        List<PorcentajeAsistenciaAlumno> resultados = new ArrayList<>();
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setInt(1, idCurso);
            statement.setString(2, estadoPendiente);
            statement.setString(3, estadoActivo);
            statement.setInt(4, idCurso);
            statement.setDate(5, Date.valueOf(inicio));
            statement.setDate(6, Date.valueOf(finExclusivo));
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    resultados.add(new PorcentajeAsistenciaAlumno(
                            rs.getString("Id"),
                            rs.getString("Nombre"),
                            rs.getString("Apellido"),
                            rs.getInt("total_asistencias"),
                            rs.getInt("asistencias_presentes")));
                }
            }
        }
        return resultados;
    }

    private int contar(String sql, String idAlumno, String idCurso) throws SQLException {
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, idAlumno);
            statement.setString(2, idCurso);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
    public List<Asistencias>ListarAsistencias() throws SQLException {
        List<Asistencias>ListaAsistencias=new ArrayList<>();
        String Sql="Select * from asistencias ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql));
             ResultSet rs=ps.executeQuery()){
             while (rs.next()){
                 ListaAsistencias.add(mapAsistencia(rs));

            }
        }
        return ListaAsistencias;
    }

    public boolean eliminarAsistencia(int id) throws SQLException {
        String sql = "DELETE FROM asistencias WHERE Id = ?";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
