package pe.agenciatours.vista;

import pe.agenciatours.dao.*;
import pe.agenciatours.model.*;
import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;

public class FrmProducto {
    private JPanel panelPrincipal = new JPanel();
    private JTable tblTours = new JTable();
    private JTextField txtBuscar = new JTextField();
    private JTextField txtCodigo = new JTextField();
    private JTextField txtNombre = new JTextField();
    private JTextField txtPrecio = new JTextField();
    private JTextField txtCupos = new JTextField();
    private JComboBox cboCategoria = new JComboBox();
    private JButton btnBuscar = new JButton("Buscar");
    private JButton btnRegistrar = new JButton("Registrar");
    private JButton btnModificar = new JButton("Modificar");
    private JButton btnBaja = new JButton("Dar de baja");

    private ProductoDAO productoDAO = new ProductoDAO();
    private CategoriaDAO categoriaDAO = new CategoriaDAO();
    private ArrayList<Producto> tours = new ArrayList<>();
    private JFrame ventana = new JFrame("Tours");

    public FrmProducto() {
        armarVentana();
        ventana.setContentPane(panelPrincipal);
        ventana.setSize(750, 500);
        ventana.setLocationRelativeTo(null);
        btnBuscar.addActionListener(evento -> cargarTabla());
        btnRegistrar.addActionListener(evento -> guardar("registrar"));
        btnModificar.addActionListener(evento -> guardar("modificar"));
        btnBaja.addActionListener(evento -> guardar("baja"));
        tblTours.getSelectionModel().addListSelectionListener(evento -> mostrarSeleccion());
        cargarCategorias();
        cargarTabla();
        ventana.setVisible(true);
    }

    private void cargarCategorias() {
        try {
            for (Categoria categoria : categoriaDAO.listar()) {
                cboCategoria.addItem(categoria);
            }
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            tours = productoDAO.buscar(txtBuscar.getText().trim());
            DefaultTableModel modelo = new DefaultTableModel(new String[]{"Código", "Nombre", "Precio", "Cupos"}, 0);
            for (Producto tour : tours) {
                modelo.addRow(new Object[]{tour.getCodigo(), tour.getNombre(), tour.getPrecio(), tour.getStock()});
            }
            tblTours.setModel(modelo);
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
        }
    }

    private void mostrarSeleccion() {
        int fila = tblTours.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Producto tour = tours.get(fila);
        txtCodigo.setText(tour.getCodigo());
        txtNombre.setText(tour.getNombre());
        txtPrecio.setText(String.valueOf(tour.getPrecio()));
        txtCupos.setText(String.valueOf(tour.getStock()));
        for (int i = 0; i < cboCategoria.getItemCount(); i++) {
            Categoria categoria = (Categoria) cboCategoria.getItemAt(i);
            if (categoria.getId() == tour.getIdCategoria()) {
                cboCategoria.setSelectedIndex(i);
            }
        }
    }

    private void guardar(String accion) {
        int fila = tblTours.getSelectedRow();
        if (!accion.equals("registrar") && fila < 0) {
            JOptionPane.showMessageDialog(ventana, "Selecciona un tour");
            return;
        }
        try {
            if (accion.equals("baja")) {
                productoDAO.darDeBaja(tours.get(fila).getId());
            } else {
                Categoria categoria = (Categoria) cboCategoria.getSelectedItem();
                if (categoria == null) {
                    JOptionPane.showMessageDialog(ventana, "Primero registra una categoría");
                    return;
                }
                int id = accion.equals("modificar") ? tours.get(fila).getId() : 0;
                Producto tour = new Producto(id, txtCodigo.getText().trim(), txtNombre.getText().trim(),
                        Double.parseDouble(txtPrecio.getText()), Integer.parseInt(txtCupos.getText()),
                        categoria.getId());
                if (accion.equals("registrar")) {
                    productoDAO.registrar(tour);
                } else {
                    productoDAO.modificar(tour);
                }
            }
            cargarTabla();
        } catch (NumberFormatException error) {
            JOptionPane.showMessageDialog(ventana, "Precio y cupos deben ser números");
        } catch (IllegalArgumentException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
        } catch (SQLIntegrityConstraintViolationException error) {
            JOptionPane.showMessageDialog(ventana, "Ese código ya existe");
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
        }
    }

    // Diseño de la ventana
    private void armarVentana() {
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDatos.add(new JLabel("Buscar nombre o código"));
        panelDatos.add(txtBuscar);
        panelDatos.add(new JLabel(""));
        panelDatos.add(btnBuscar);
        panelDatos.add(new JLabel("Código"));
        panelDatos.add(txtCodigo);
        panelDatos.add(new JLabel("Nombre"));
        panelDatos.add(txtNombre);
        panelDatos.add(new JLabel("Precio"));
        panelDatos.add(txtPrecio);
        panelDatos.add(new JLabel("Cupos"));
        panelDatos.add(txtCupos);
        panelDatos.add(new JLabel("Categoría"));
        panelDatos.add(cboCategoria);
        panelPrincipal.add(panelDatos, BorderLayout.NORTH);
        panelPrincipal.add(new JScrollPane(tblTours), BorderLayout.CENTER);
        JPanel panelBotones = new JPanel();
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnBaja);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
    }
}
