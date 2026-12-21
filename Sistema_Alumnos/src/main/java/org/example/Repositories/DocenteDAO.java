package org.example.Repositories;
import org.example.Connections.Connections;
import org.example.DTO.Alumnos;
import org.example.DTO.Cursos;
import org.example.DTO.Docentes;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class DocenteDAO {
    private final Connections cn=new Connections();
    private static final String COLUMNAS_DOCENTE =
            "Id, Nombre, Apellido, Correo_electronico, Fecha_nacimiento, Fecha_Contratacion, Activo";
    private Docentes mapearDocente(ResultSet rs) throws SQLException {
        Docentes docente = new Docentes();
        docente.setId(rs.getString("Id"));
        docente.setNombre(rs.getString("Nombre"));
        docente.setApellido(rs.getString("Apellido"));
        docente.setCorreo_electronico(rs.getString("Correo_electronico"));
        docente.setFecha_nacimiento(rs.getDate("Fecha_nacimiento"));
        docente.setFecha_contratacion(rs.getDate("Fecha_Contratacion"));
        docente.setActivo(rs.getBoolean("Activo"));
        return docente;
    }
    public boolean insertarDocentes(Docentes docente ) throws SQLException {
        String Sql="insert into docentes (Nombre, Apellido, Correo_electronico, Fecha_nacimiento, Fecha_Contratacion, Activo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ((Connection) conexion).prepareStatement(Sql)){
            ps.setString(1, docente.getNombre());
            ps.setString(2, docente.getApellido());
            ps.setString(3, docente.getCorreo_electronico());
            ps.setDate(4, new java.sql.Date(docente.getFecha_nacimiento().getTime()));
            ps.setDate(5, new java.sql.Date(docente.getFecha_contratacion().getTime()));
            ps.setBoolean(6, docente.isActivo());
            int n=ps.executeUpdate();
            return n > 0;
        }
    }
    public List<Docentes> ListarDocentes() throws SQLException {
        List<Docentes>ListaDocentes=new ArrayList<>();
        String Sql="Select " + COLUMNAS_DOCENTE + " from docentes";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql));
             ResultSet rs=ps.executeQuery()){
            while (rs.next()){
                ListaDocentes.add(mapearDocente(rs));
            }
        }
        return ListaDocentes;
    }
    public Docentes ObtenerDocentePorId(int id) throws SQLException {
        String Sql="Select " + COLUMNAS_DOCENTE + " from docentes WHERE Id= ? ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(Sql)){
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDocente(rs);
                }
            }
        }
        return null;
    }
    public List<Docentes>DocentesPorNombre(String nombre) throws SQLException {
        List<Docentes>ListaDocentes=new ArrayList<>();
        String Sql="Select " + COLUMNAS_DOCENTE + " from docentes WHERE Nombre LIKE ? ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql))){
            ps.setString(1, "%" + nombre + "%");
            ResultSet rs=ps.executeQuery();
            while (rs.next()){
                ListaDocentes.add(mapearDocente(rs));
            }
        }
        return ListaDocentes;
    }
    public boolean existeCorreo(String correo) throws SQLException {
        String Sql="Select * from docentes WHERE Correo_electronico= ? LIMIT 1 ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql))){
            ps.setString(1, correo);
            ResultSet rs=ps.executeQuery();
            return rs.next();
        }
    }
    public boolean existeDocente(String Id) throws SQLException {
        String Sql="Select 1 from docentes WHERE Id= ? LIMIT 1 ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql)))
        {


            ps.setString(1, Id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        }
    }
    public List<Cursos> CursosAsignados(String idDocente) throws SQLException {
        List<Cursos>CursosAsignados=new ArrayList<>();
        String Sql="SELECT id, nombre_curso, nivel, cupo_maximo FROM cursos WHERE docente_id = ?";

        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql))){
            ps.setString(1, idDocente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cursos curso = new Cursos();
                    curso.setId(rs.getString("id"));
                    curso.setNombre_curso(rs.getString("nombre_curso"));
                    curso.setNivel(rs.getString("nivel"));
                    curso.setCupo_Maximo(rs.getInt("cupo_maximo"));
                    CursosAsignados.add(curso);
                }
            }
        }
        return CursosAsignados;
    }

    public boolean editarCorreo(String nuevoCorreo, String idDocente) throws SQLException {
        String sql ="update docentes set Correo_electronico = ? where Id= ?";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = (conexion.prepareStatement(sql))){
            ps.setString(1, nuevoCorreo);
            ps.setString(2, idDocente);
            int filasAfectadas=ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }
    public List<Docentes>ListarActivos() throws SQLException {
        List<Docentes>ListaDocentes=new ArrayList<>();
        String Sql="Select " + COLUMNAS_DOCENTE + " from docentes WHERE Activo=1";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql));
             ResultSet rs=ps.executeQuery()){
             while (rs.next()){
                 ListaDocentes.add(mapearDocente(rs));
            }
        }
        return ListaDocentes;
    }
    public boolean eliminarDocente(String id) throws SQLException {

        String sql="delete from docentes where Id=?";
        try (Connection conexion =cn.Connect();
             PreparedStatement ps=conexion.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

}
