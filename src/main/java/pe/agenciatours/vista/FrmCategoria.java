package pe.agenciatours.vista;

import pe.agenciatours.dao.CategoriaDAO;
import pe.agenciatours.model.Categoria;
import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.ArrayList;

public class FrmCategoria {
    private JPanel panelPrincipal = new JPanel();
    private JTable tblCategorias = new JTable();
    private JTextField txtNombre = new JTextField();
    private JButton btnRegistrar = new JButton("Registrar");
    private JButton btnModificar = new JButton("Modificar");
    private JButton btnBaja = new JButton("Dar de baja");

    private CategoriaDAO categoriaDAO = new CategoriaDAO();
    private ArrayList<Categoria> categorias = new ArrayList<>();
    private JFrame ventana = new JFrame("Categorías");

    public FrmCategoria() {
        armarVentana();
        ventana.setContentPane(panelPrincipal);
        ventana.setSize(500, 400);
        ventana.setLocationRelativeTo(null);
        btnRegistrar.addActionListener(evento -> guardar("registrar"));
        btnModificar.addActionListener(evento -> guardar("modificar"));
        btnBaja.addActionListener(evento -> guardar("baja"));
        tblCategorias.getSelectionModel().addListSelectionListener(evento -> {
            int fila = tblCategorias.getSelectedRow();
            if (fila >= 0) {
                txtNombre.setText(categorias.get(fila).getNombre());
            }
        });
        cargarTabla();
        ventana.setVisible(true);
    }

    private void cargarTabla() {
        try {
            categorias = categoriaDAO.listar();
            DefaultTableModel modelo = new DefaultTableModel(new String[]{"ID", "Nombre"}, 0);
            for (Categoria categoria : categorias) {
                modelo.addRow(new Object[]{categoria.getId(), categoria.getNombre()});
            }
            tblCategorias.setModel(modelo);
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
        }
    }

    private void guardar(String accion) {
        int fila = tblCategorias.getSelectedRow();
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty() || (!accion.equals("registrar") && fila < 0)) {
            JOptionPane.showMessageDialog(ventana, "Escribe el nombre o selecciona una fila");
            return;
        }
        try {
            if (accion.equals("registrar")) {
                categoriaDAO.registrar(nombre);
            } else if (accion.equals("modificar")) {
                categoriaDAO.modificar(categorias.get(fila).getId(), nombre);
            } else {
                categoriaDAO.darDeBaja(categorias.get(fila).getId());
            }
            txtNombre.setText("");
            cargarTabla();
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
        }
    }

    // Diseño de la ventana
    private void armarVentana() {
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDatos.add(new JLabel("Nombre"));
        panelDatos.add(txtNombre);
        panelPrincipal.add(panelDatos, BorderLayout.NORTH);
        panelPrincipal.add(new JScrollPane(tblCategorias), BorderLayout.CENTER);
        JPanel panelBotones = new JPanel();
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnBaja);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
    }
}
