package org.example.Services;

import org.example.DTO.Usuarios;
import org.example.Repositories.UsuarioDAO;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.List;

public class UsuarioService {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public boolean RegistrarUsuario(Usuarios usuario) throws SQLException {
        return RegistrarUsuario(usuario, usuario == null ? null : usuario.getContrasena());
    }

    public boolean RegistrarUsuario(Usuarios usuario, String confirmacionContrasena) throws SQLException {
        validarUsuario(usuario);
        if (!usuario.getContrasena().equals(confirmacionContrasena)) {
            throw new IllegalArgumentException("Las contraseñas ingresadas no coinciden.");
        }
        if (usuarioDAO.existeUsuario(usuario.getUsuario().trim())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese nombre.");
        }
        usuario.setUsuario(usuario.getUsuario().trim());
        usuario.setContrasena(BCrypt.hashpw(usuario.getContrasena(), BCrypt.gensalt()));
        if (!usuarioDAO.RegistrarUsuario(usuario)) {
            throw new IllegalStateException("No se pudo registrar el usuario.");
        }
        return true;
    }

    public Usuarios login(String username, String contrasena) throws SQLException {
        if (username == null || username.isBlank() || contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException("Ingrese el usuario y la contraseña.");
        }
        Usuarios usuario = usuarioDAO.login(username.trim());
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
        }
        if (!coincideContrasena(contrasena, usuario.getContrasena())) {
            throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
        }
        if (usuario.getContrasena() == null || !usuario.getContrasena().startsWith("$2")) {
            String hashNuevo = BCrypt.hashpw(contrasena, BCrypt.gensalt());
            if (!usuarioDAO.editarContrasena(usuario.getId(), hashNuevo)) {
                throw new IllegalStateException("No se pudo actualizar la contraseña almacenada.");
            }
            usuario.setContrasena(hashNuevo);
        }
        return usuario;
    }

    public void editarContrasena(int id, String contrasena, String nuevaContrasena) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del usuario debe ser mayor que cero.");
        }
        if (contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException("Ingrese la contraseña actual.");
        }
        validarContrasena(nuevaContrasena);
        Usuarios usuario = usuarioDAO.BuscarUsuarioPorId(id);
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no existe.");
        }
        if (!coincideContrasena(contrasena, usuario.getContrasena())) {
            throw new IllegalArgumentException("La contraseña actual es incorrecta.");
        }
        if (coincideContrasena(nuevaContrasena, usuario.getContrasena())) {
            throw new IllegalArgumentException("La nueva contraseña debe ser diferente.");
        }
        String hash = BCrypt.hashpw(nuevaContrasena, BCrypt.gensalt());
        if (!usuarioDAO.editarContrasena(id, hash)) {
            throw new IllegalStateException("No se pudo actualizar la contraseña.");
        }
    }

    public void desactivarUsuario(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del usuario debe ser mayor que cero.");
        }
        Usuarios usuario = usuarioDAO.BuscarUsuarioPorId(id);
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no existe.");
        }
        if ("inactivo".equalsIgnoreCase(usuario.getEstado())) {
            throw new IllegalArgumentException("El usuario ya se encuentra desactivado.");
        }
        if (!usuarioDAO.desactivarUsuario(id)) {
            throw new IllegalStateException("No se pudo desactivar el usuario.");
        }
    }

    public Usuarios BuscarUsuarioPorId(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del usuario debe ser mayor que cero.");
        }
        Usuarios usuario = usuarioDAO.BuscarUsuarioPorId(id);
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no existe.");
        }
        return usuario;
    }

    public List<Usuarios> ListarUsuarios() throws SQLException {
        return usuarioDAO.ListarUsuarios();
    }

    private void validarUsuario(Usuarios usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Los datos del usuario son obligatorios.");
        }
        validarTexto(usuario.getNombre(), "El nombre del usuario es obligatorio.");
        validarTexto(usuario.getApellido(), "El apellido del usuario es obligatorio.");
        validarTexto(usuario.getUsuario(), "El nombre de usuario es obligatorio.");
        if (usuario.getUsuario().trim().length() < 4) {
            throw new IllegalArgumentException("El usuario debe tener un mínimo de 4 caracteres.");
        }
        validarContrasena(usuario.getContrasena());
    }

    private void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener un mínimo de 8 caracteres.");
        }
    }

    private boolean coincideContrasena(String password, String storedHash) {
        if (storedHash == null || storedHash.isBlank()) {
            return false;
        }
        if (storedHash.startsWith("$2")) {
            try {
                return BCrypt.checkpw(password, storedHash);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return password.equals(storedHash);
    }

    private void validarTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
    }
}
