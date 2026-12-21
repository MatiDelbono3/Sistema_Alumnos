package org.example.Repositories;

import org.example.Connections.Connections;
import org.example.DTO.Cursos;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class CursoDAO {
    private final Connections cn=new Connections();

    public int insertarCurso(Cursos curso) throws SQLException {
        String sql="insert into cursos (nombre_curso, nivel, cupo_maximo) VALUES (?, ?, ?)";

        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ((Connection) conexion).prepareStatement(sql)){
            ps.setString(1, curso.getNombre_curso());
            ps.setString(2, curso.getNivel());
            ps.setInt(3, curso.getCupo_Maximo() );


            int n=ps.executeUpdate();
            return n;
        }
    }
    public boolean existeCurso(String idCurso) throws SQLException {
        String Sql="Select * from cursos WHERE Id= ? LIMIT 1 ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql))){;

             ps.setString(1, idCurso);
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
        }
    }
    public List<Cursos> ListarCursos() throws SQLException {
        List<Cursos>ListaCursos=new ArrayList<>();
        String Sql="Select * from Cursos";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = ( conexion.prepareStatement(Sql));
             ResultSet rs=ps.executeQuery()){
            while (rs.next()){
                Cursos curso=new Cursos();
                curso.setId(String.valueOf(rs.getInt(1)));
                curso.setNombre_curso(rs.getString(2));
                curso.setNivel(rs.getString(3));
                curso.setCupo_Maximo(rs.getInt(4));
                ListaCursos.add(curso);
            }

        }
        return ListaCursos;
    }
    public boolean editarCurso(Cursos curso) throws SQLException {
        String Sql="update Cursos set Cupo_Maximo = ? where Id= ? ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = (conexion.prepareStatement(Sql))){
            ps.setInt(1, curso.getCupo_Maximo());
            ps.setString(2, curso.getId());
            int filasAfectadas= ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }
    public boolean eliminarCurso(Cursos curso) throws SQLException {
        String sql="delete from cursos where Id =?";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = (conexion.prepareStatement(sql))){
            ps.setString(1, curso.getId());

            int filasAfectadas= ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }
    public Cursos ObtenerCursoPorId(int id) throws SQLException {
        String sql = "SELECT * FROM cursos WHERE Id = ?";
        try (Connection conexion = cn.Connect();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cursos curso = new Cursos();
                    curso.setId(String.valueOf(rs.getInt("Id")));
                    curso.setNombre_curso(rs.getString("nombre_curso"));
                    curso.setNivel(rs.getString("nivel"));
                    curso.setCupo_Maximo(rs.getInt("cupo_maximo"));
                    return curso;
                }
            }
        }
        return null;
    }
    public Cursos BuscarCurso(Cursos curso) throws SQLException {
        String Sql="select Id, nombre_curso, nivel, cupo_maximo from Cursos  where Id= ? ";
        try (Connection conexion= cn.Connect();
             PreparedStatement ps = (conexion.prepareStatement(Sql))){
            ps.setString(1, curso.getId());
            ResultSet rs=ps.executeQuery();
            if (rs. next() ){
                curso.setId(String.valueOf(rs.getInt(1)));
                curso.setNombre_curso(rs.getString(2));
                curso.setNivel(rs.getString(3));
                curso.setCupo_Maximo(rs.getInt(4));
                return curso;
            }
            return null;
        }
    }
    }


