package pe.agenciatours.vista;

import pe.agenciatours.dao.*;
import pe.agenciatours.model.*;
import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.ArrayList;

public class FrmVenta {
    private JPanel panelPrincipal = new JPanel();
    private JComboBox cboCliente = new JComboBox();
    private JTextField txtCodigo = new JTextField();
    private JTextField txtCantidad = new JTextField();
    private JTable tblCarrito = new JTable();
    private JLabel lblSubtotal = new JLabel();
    private JLabel lblIgv = new JLabel();
    private JLabel lblTotal = new JLabel();
    private JButton btnAgregar = new JButton("Agregar");
    private JButton btnCambiar = new JButton("Cambiar cantidad");
    private JButton btnQuitar = new JButton("Quitar");
    private JButton btnConfirmar = new JButton("Confirmar venta");

    private ProductoDAO productoDAO = new ProductoDAO();
    private ClienteDAO clienteDAO = new ClienteDAO();
    private VentaDAO ventaDAO = new VentaDAO();
    private ArrayList<DetalleVenta> carrito = new ArrayList<>();
    private double subtotal;
    private double igv;
    private double total;
    private JFrame ventana = new JFrame("Ventas");

    public FrmVenta() {
        armarVentana();
        ventana.setContentPane(panelPrincipal);
        ventana.setSize(750, 500);
        ventana.setLocationRelativeTo(null);
        btnAgregar.addActionListener(evento -> agregar());
        btnCambiar.addActionListener(evento -> cambiarCantidad());
        btnQuitar.addActionListener(evento -> quitar());
        btnConfirmar.addActionListener(evento -> confirmar());
        try {
            for (Cliente cliente : clienteDAO.listar()) {
                cboCliente.addItem(cliente);
            }
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
        }
        actualizarCarrito();
        ventana.setVisible(true);
    }

    private int leerCantidad() {
        try {
            return Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException error) {
            return 0;
        }
    }

    private void agregar() {
        int cantidad = leerCantidad();
        String codigo = txtCodigo.getText().trim();
        try {
            for (Producto tour : productoDAO.buscar(codigo)) {
                if (tour.getCodigo().equalsIgnoreCase(codigo)) {
                    DetalleVenta existente = null;
                    for (DetalleVenta detalle : carrito) {
                        if (detalle.getProducto().getId() == tour.getId()) {
                            existente = detalle;
                        }
                    }
                    int nuevaCantidad = cantidad;
                    if (existente != null) {
                        nuevaCantidad = existente.getCantidad() + cantidad;
                    }
                    if (cantidad <= 0 || nuevaCantidad > tour.getStock()) {
                        JOptionPane.showMessageDialog(ventana, "Cantidad no válida. Cupos: " + tour.getStock());
                    } else if (existente != null) {
                        existente.setCantidad(nuevaCantidad);
                    } else {
                        carrito.add(new DetalleVenta(tour, cantidad));
                    }
                    actualizarCarrito();
                    return;
                }
            }
            JOptionPane.showMessageDialog(ventana, "No existe un tour con ese código");
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
        }
    }

    private void cambiarCantidad() {
        int fila = tblCarrito.getSelectedRow();
        int cantidad = leerCantidad();
        if (fila < 0 || cantidad <= 0 || cantidad > carrito.get(fila).getProducto().getStock()) {
            JOptionPane.showMessageDialog(ventana, "Selecciona un renglón y una cantidad válida");
            return;
        }
        carrito.get(fila).setCantidad(cantidad);
        actualizarCarrito();
    }

    private void quitar() {
        int fila = tblCarrito.getSelectedRow();
        if (fila >= 0) {
            carrito.remove(fila);
            actualizarCarrito();
        }
    }

    private void actualizarCarrito() {
        DefaultTableModel modelo = new DefaultTableModel(new String[]{"Tour", "Cantidad", "Precio", "Importe"}, 0);
        subtotal = 0;
        for (DetalleVenta detalle : carrito) {
            modelo.addRow(new Object[]{detalle.getProducto().getNombre(), detalle.getCantidad(),
                    detalle.getProducto().getPrecio(), detalle.calcularImporte()});
            subtotal = subtotal + detalle.calcularImporte();
        }
        igv = Math.round(subtotal * 0.18 * 100) / 100.0;
        total = subtotal + igv;
        tblCarrito.setModel(modelo);
        lblSubtotal.setText(String.format("Subtotal: S/ %.2f", subtotal));
        lblIgv.setText(String.format("IGV 18%%: S/ %.2f", igv));
        lblTotal.setText(String.format("Total: S/ %.2f", total));
    }

    private void confirmar() {
        Cliente cliente = (Cliente) cboCliente.getSelectedItem();
        if (carrito.isEmpty() || cliente == null) {
            JOptionPane.showMessageDialog(ventana, "Agrega tours y elige un cliente");
            return;
        }
        try {
            int numero = ventaDAO.registrar(cliente.getId(), carrito, subtotal, igv, total);
            String boleta = "AGENCIA DE TOURS - PUNO\nBoleta N° " + numero
                    + "\nFecha: " + java.time.LocalDate.now()
                    + "\nCliente: " + cliente.getNombre() + "\n\n";
            for (DetalleVenta detalle : carrito) {
                boleta = boleta + String.format("%d x %s   S/ %.2f%n", detalle.getCantidad(),
                        detalle.getProducto().getNombre(), detalle.calcularImporte());
            }
            boleta = boleta + String.format("%nSubtotal: S/ %.2f%nIGV: S/ %.2f%nTotal: S/ %.2f", subtotal, igv, total);
            new FrmBoleta(boleta);
            carrito.clear();
            actualizarCarrito();
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
        }
    }

    // Diseño de la ventana
    private void armarVentana() {
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDatos.add(new JLabel("Cliente"));
        panelDatos.add(cboCliente);
        panelDatos.add(new JLabel("Código del tour"));
        panelDatos.add(txtCodigo);
        panelDatos.add(new JLabel("Cantidad"));
        panelDatos.add(txtCantidad);
        panelDatos.add(new JLabel(""));
        panelDatos.add(btnAgregar);
        panelPrincipal.add(panelDatos, BorderLayout.NORTH);
        panelPrincipal.add(new JScrollPane(tblCarrito), BorderLayout.CENTER);
        JPanel panelBotones = new JPanel();
        panelBotones.add(lblSubtotal);
        panelBotones.add(lblIgv);
        panelBotones.add(lblTotal);
        panelBotones.add(btnCambiar);
        panelBotones.add(btnQuitar);
        panelBotones.add(btnConfirmar);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
    }
}
