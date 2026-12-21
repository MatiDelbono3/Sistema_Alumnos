package org.example.Repositories;

import org.example.Connections.Connections;
import org.example.DTO.Usuarios;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private final Connections cn = new Connections();

    public boolean RegistrarUsuario(Usuarios nuevoUsuario) throws SQLException {
        String sql = "INSERT INTO usuarios (Nombre, Apellido, Usuario, Contrasena) VALUES (?, ?, ?, ?)";
        try (Connection conn = cn.Connect();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, nuevoUsuario.getNombre());
            statement.setString(2, nuevoUsuario.getApellido());
            statement.setString(3, nuevoUsuario.getUsuario());
            statement.setString(4, nuevoUsuario.getContrasena());
            return statement.executeUpdate() == 1;
        }
    }

    public Usuarios login(String username) throws SQLException {
        String sql = "SELECT Id, Nombre, Apellido, Usuario, Contrasena, Estado "
                + "FROM Usuarios WHERE Usuario = ? AND Estado = 'activo'";
        try (Connection connection = cn.Connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Usuarios usuario = new Usuarios();
                usuario.setId(rs.getInt("Id"));
                usuario.setNombre(rs.getString("Nombre"));
                usuario.setApellido(rs.getString("Apellido"));
                usuario.setUsuario(rs.getString("Usuario"));
                usuario.setContrasena(rs.getString("Contrasena"));
                usuario.setEstado(rs.getString("Estado"));
                return usuario;
            }
        }
    }

    public boolean desactivarUsuario(int idUsuario) throws SQLException {
        String sql = "UPDATE Usuarios SET estado = 'inactivo' WHERE id = ?";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            return statement.executeUpdate() == 1;
        }
    }

    public Usuarios BuscarUsuarioPorId(int id) throws SQLException {
        String sql = "SELECT Id, nombre, apellido, usuario, Contrasena, estado FROM Usuarios WHERE Id = ?";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Usuarios usuario = new Usuarios();
                usuario.setId(rs.getInt("Id"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setApellido(rs.getString("apellido"));
                usuario.setUsuario(rs.getString("usuario"));
                usuario.setContrasena(rs.getString("Contrasena"));
                usuario.setEstado(rs.getString("estado"));
                return usuario;
            }
        }
    }

    public boolean existeUsuario(String username) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE Usuario = ? LIMIT 1";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Usuarios> ListarUsuarios() throws SQLException {
        List<Usuarios> usuarios = new ArrayList<>();
        String sql = "SELECT Id, Nombre, Apellido, Usuario, Contrasena, Estado FROM Usuarios";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Usuarios usuario = new Usuarios();
                usuario.setId(rs.getInt("Id"));
                usuario.setNombre(rs.getString("Nombre"));
                usuario.setApellido(rs.getString("Apellido"));
                usuario.setUsuario(rs.getString("Usuario"));
                usuario.setContrasena(rs.getString("Contrasena"));
                usuario.setEstado(rs.getString("Estado"));
                usuarios.add(usuario);
            }
        }
        return usuarios;
    }

    public boolean editarContrasena(int idUsuario, String nuevaContrasena) throws SQLException {
        String sql = "UPDATE Usuarios SET Contrasena = ? WHERE Id = ?";
        try (Connection conexion = cn.Connect();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, nuevaContrasena);
            statement.setInt(2, idUsuario);
            return statement.executeUpdate() == 1;
        }
    }
}
