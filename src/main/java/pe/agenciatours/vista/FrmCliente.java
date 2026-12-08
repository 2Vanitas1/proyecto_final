package pe.agenciatours.vista;

import pe.agenciatours.dao.ClienteDAO;
import pe.agenciatours.model.Cliente;
import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.ArrayList;

public class FrmCliente {
    private JPanel panelPrincipal = new JPanel();
    private JTable tblClientes = new JTable();
    private JTextField txtNombre = new JTextField();
    private JTextField txtDni = new JTextField();
    private JButton btnRegistrar = new JButton("Registrar");
    private JButton btnModificar = new JButton("Modificar");
    private JButton btnEliminar = new JButton("Eliminar");

    private ClienteDAO clienteDAO = new ClienteDAO();
    private ArrayList<Cliente> clientes = new ArrayList<>();
    private JFrame ventana = new JFrame("Clientes");

    public FrmCliente() {
        armarVentana();
        ventana.setContentPane(panelPrincipal);
        ventana.setSize(600, 400);
        ventana.setLocationRelativeTo(null);
        btnRegistrar.addActionListener(evento -> guardar("registrar"));
        btnModificar.addActionListener(evento -> guardar("modificar"));
        btnEliminar.addActionListener(evento -> guardar("eliminar"));
        tblClientes.getSelectionModel().addListSelectionListener(evento -> {
            int fila = tblClientes.getSelectedRow();
            if (fila >= 0) {
                txtNombre.setText(clientes.get(fila).getNombre());
                txtDni.setText(clientes.get(fila).getDocumento());
            }
        });
        cargarTabla();
        ventana.setVisible(true);
    }

    private void cargarTabla() {
        try {
            clientes = clienteDAO.listar();
            DefaultTableModel modelo = new DefaultTableModel(new String[]{"Nombre", "DNI"}, 0);
            for (Cliente cliente : clientes) {
                modelo.addRow(new Object[]{cliente.getNombre(), cliente.getDocumento()});
            }
            tblClientes.setModel(modelo);
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
        }
    }

    private void guardar(String accion) {
        int fila = tblClientes.getSelectedRow();
        String nombre = txtNombre.getText().trim();
        String dni = txtDni.getText().trim();
        if (nombre.isEmpty() || (!accion.equals("registrar") && fila < 0)) {
            JOptionPane.showMessageDialog(ventana, "Escribe el nombre o selecciona una fila");
            return;
        }
        if (dni.isEmpty()) {
            dni = null; // el DNI es opcional
        }
        try {
            if (accion.equals("registrar")) {
                clienteDAO.registrar(nombre, dni);
            } else if (accion.equals("modificar")) {
                clienteDAO.modificar(clientes.get(fila).getId(), nombre, dni);
            } else {
                clienteDAO.eliminar(clientes.get(fila).getId());
            }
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
        panelDatos.add(new JLabel("DNI (opcional)"));
        panelDatos.add(txtDni);
        panelPrincipal.add(panelDatos, BorderLayout.NORTH);
        panelPrincipal.add(new JScrollPane(tblClientes), BorderLayout.CENTER);
        JPanel panelBotones = new JPanel();
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
    }
}
