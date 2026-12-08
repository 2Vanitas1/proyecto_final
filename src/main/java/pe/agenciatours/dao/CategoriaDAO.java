package pe.agenciatours.dao;

import pe.agenciatours.config.ConexionBD;
import pe.agenciatours.model.*;
import java.sql.*;
import java.util.ArrayList;

public class CategoriaDAO {
    public ArrayList<Categoria> listar() throws SQLException {
        ArrayList<Categoria> categorias = new ArrayList<>();
        try (Connection conexion = ConexionBD.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery("SELECT id, nombre FROM categorias WHERE activo = TRUE")) {
            while (resultado.next()) {
                categorias.add(new Categoria(resultado.getInt("id"), resultado.getString("nombre")));
            }
        }
        return categorias;
    }

    public void registrar(String nombre) throws SQLException {
        ejecutar("INSERT INTO categorias (nombre) VALUES (?)", nombre);
    }

    public void modificar(int id, String nombre) throws SQLException {
        ejecutar("UPDATE categorias SET nombre = ? WHERE id = ?", nombre, id);
    }

    public void darDeBaja(int id) throws SQLException {
        ejecutar("UPDATE categorias SET activo = FALSE WHERE id = ?", id);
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
