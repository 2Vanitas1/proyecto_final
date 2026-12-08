package pe.agenciatours.dao;

import pe.agenciatours.config.ConexionBD;
import pe.agenciatours.model.*;
import java.sql.*;
import java.util.ArrayList;

public class ClienteDAO {
    public ArrayList<Cliente> listar() throws SQLException {
        ArrayList<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = ConexionBD.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery("SELECT * FROM clientes WHERE activo = TRUE ORDER BY id")) {
            while (resultado.next()) {
                clientes.add(new Cliente(resultado.getInt("id"), resultado.getString("nombre"),
                        resultado.getString("documento")));
            }
        }
        return clientes;
    }

    public void registrar(String nombre, String documento) throws SQLException {
        ejecutar("INSERT INTO clientes (nombre, documento) VALUES (?, ?)", nombre, documento);
    }

    public void modificar(int id, String nombre, String documento) throws SQLException {
        ejecutar("UPDATE clientes SET nombre = ?, documento = ? WHERE id = ? AND nombre <> 'Público en general'",
                nombre, documento, id);
    }

    // Se desactiva para no romper las ventas que ya tiene el cliente
    public void eliminar(int id) throws SQLException {
        ejecutar("UPDATE clientes SET activo = FALSE WHERE id = ? AND nombre <> 'Público en general'", id);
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
