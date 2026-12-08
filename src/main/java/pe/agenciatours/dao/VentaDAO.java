package pe.agenciatours.dao;

import pe.agenciatours.config.ConexionBD;
import pe.agenciatours.model.*;
import java.sql.*;
import java.util.ArrayList;

public class VentaDAO {
    public int registrar(int idCliente, ArrayList<DetalleVenta> carrito,
                         double subtotal, double igv, double total) throws SQLException {
        try (Connection conexion = ConexionBD.conectar()) {
            conexion.setAutoCommit(false);
            try {
                PreparedStatement venta = conexion.prepareStatement(
                        "INSERT INTO ventas (id_cliente, subtotal, igv, total) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                venta.setInt(1, idCliente);
                venta.setDouble(2, subtotal);
                venta.setDouble(3, igv);
                venta.setDouble(4, total);
                venta.executeUpdate();
                ResultSet claves = venta.getGeneratedKeys();
                claves.next();
                int idVenta = claves.getInt(1);

                for (DetalleVenta detalle : carrito) {
                    PreparedStatement descuento = conexion.prepareStatement(
                            "UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?");
                    descuento.setInt(1, detalle.getCantidad());
                    descuento.setInt(2, detalle.getProducto().getId());
                    descuento.setInt(3, detalle.getCantidad());
                    if (descuento.executeUpdate() == 0) {
                        throw new SQLException("Cupos insuficientes: " + detalle.getProducto().getNombre());
                    }
                    PreparedStatement renglon = conexion.prepareStatement(
                            "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio) VALUES (?, ?, ?, ?)");
                    renglon.setInt(1, idVenta);
                    renglon.setInt(2, detalle.getProducto().getId());
                    renglon.setInt(3, detalle.getCantidad());
                    renglon.setDouble(4, detalle.getProducto().getPrecio());
                    renglon.executeUpdate();
                }
                conexion.commit();
                return idVenta;
            } catch (SQLException error) {
                conexion.rollback();
                throw error;
            }
        }
    }
}
