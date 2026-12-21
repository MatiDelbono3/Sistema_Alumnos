package org.example.Connections;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Connections {
    private static final String URL = "jdbc:mysql://127.0.0.1:3307/BdAlumnos";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public Connection Connect() {
        try {
            Connection conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            conexion.setAutoCommit(true);
            return conexion;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo conectar con la base de datos.", e);
        }
    }

    public void closeConnection(Connection conexion) throws SQLException {
        if (conexion != null && !conexion.isClosed()) {
            conexion.close();
        }
    }

    public boolean probarConexion() {
        try (Connection ignored = Connect()) {
            return true;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo probar la conexión con la base de datos.", e);
        }
    }
}
