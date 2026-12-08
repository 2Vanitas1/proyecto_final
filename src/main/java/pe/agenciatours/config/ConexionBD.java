package pe.agenciatours.config;

import java.io.*;
import java.sql.*;
import java.util.Properties;

public class ConexionBD {
    public static Connection conectar() throws SQLException {
        Properties datos = new Properties();
        try (InputStream archivo = ConexionBD.class.getResourceAsStream("/db.properties")) {
            datos.load(archivo);
        } catch (IOException error) {
            throw new SQLException("No se pudo leer db.properties");
        }
        return DriverManager.getConnection(datos.getProperty("db.url"),
                datos.getProperty("db.usuario"), datos.getProperty("db.clave"));
    }
}
