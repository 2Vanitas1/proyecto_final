package pe.agenciatours.dao;

import pe.agenciatours.config.ConexionBD;
import pe.agenciatours.model.*;
import java.sql.*;
import java.util.ArrayList;

public class ProductoDAO {
    public ArrayList<Producto> buscar(String texto) throws SQLException {
        ArrayList<Producto> productos = new ArrayList<>();
        String consulta = "SELECT * FROM productos WHERE activo = TRUE AND (nombre LIKE ? OR codigo LIKE ?)";
        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, "%" + texto + "%");
            sentencia.setString(2, "%" + texto + "%");
            ResultSet resultado = sentencia.executeQuery();
            while (resultado.next()) {
                productos.add(new Producto(resultado.getInt("id"), resultado.getString("codigo"),
                        resultado.getString("nombre"), resultado.getDouble("precio"),
                        resultado.getInt("stock"), resultado.getInt("id_categoria")));
            }
        }
        return productos;
    }

    public void registrar(Producto producto) throws SQLException {
        validar(producto);
        ejecutar("INSERT INTO productos (codigo, nombre, precio, stock, id_categoria) VALUES (?, ?, ?, ?, ?)",
                producto.getCodigo(), producto.getNombre(), producto.getPrecio(),
                producto.getStock(), producto.getIdCategoria());
    }

    public void modificar(Producto producto) throws SQLException {
        validar(producto);
        ejecutar("UPDATE productos SET codigo = ?, nombre = ?, precio = ?, stock = ?, id_categoria = ? WHERE id = ?",
                producto.getCodigo(), producto.getNombre(), producto.getPrecio(),
                producto.getStock(), producto.getIdCategoria(), producto.getId());
    }

    public void darDeBaja(int id) throws SQLException {
        ejecutar("UPDATE productos SET activo = FALSE WHERE id = ?", id);
    }

    private void validar(Producto producto) {
        if (producto.getCodigo().isBlank() || producto.getNombre().isBlank()) {
            throw new IllegalArgumentException("Código y nombre son obligatorios");
        }
        if (producto.getPrecio() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        if (producto.getStock() < 0 || producto.getStock() > 15) {
            throw new IllegalArgumentException("Los cupos deben estar entre 0 y 15");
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
