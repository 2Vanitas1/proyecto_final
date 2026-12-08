package pe.agenciatours.dao;

import pe.agenciatours.config.ConexionBD;
import pe.agenciatours.model.*;
import java.sql.*;
import java.util.ArrayList;

public class UsuarioDAO {
    public Usuario iniciarSesion(String username, String password) throws SQLException {
        String consulta = "SELECT rol, bloqueado, password = SHA2(?, 256) AS correcta FROM usuarios WHERE username = ?";
        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, password);
            sentencia.setString(2, username);
            ResultSet resultado = sentencia.executeQuery();
            if (!resultado.next()) {
                return null;
            }
            if (resultado.getBoolean("bloqueado")) {
                throw new IllegalStateException("Usuario bloqueado");
            }
            if (resultado.getBoolean("correcta")) {
                ejecutar("UPDATE usuarios SET intentos_fallidos = 0 WHERE username = ?", username);
                return new Usuario(username, resultado.getString("rol"));
            }
            ejecutar("UPDATE usuarios SET intentos_fallidos = intentos_fallidos + 1 WHERE username = ?", username);
            ejecutar("UPDATE usuarios SET bloqueado = TRUE WHERE username = ? AND intentos_fallidos >= 3", username);
            return null;
        }
    }

    private void ejecutar(String sql, Object... valores) throws SQLException {
        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                sentencia.setObject(i + 1, valores[i]);
            }
            sentencia.executeUpdate();
        }
    }
}
