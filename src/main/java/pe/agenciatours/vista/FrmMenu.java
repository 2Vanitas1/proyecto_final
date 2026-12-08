package pe.agenciatours.vista;

import pe.agenciatours.model.Usuario;
import javax.swing.*;
import java.awt.*;

public class FrmMenu {
    private JPanel panelPrincipal = new JPanel();
    private JButton btnVentas = new JButton("Ventas");
    private JButton btnClientes = new JButton("Clientes");
    private JButton btnCategorias = new JButton("Categorías");
    private JButton btnTours = new JButton("Tours");

    public FrmMenu(Usuario usuario) {
        armarVentana();
        JFrame ventana = new JFrame("Menú - " + usuario.getRol());
        ventana.setContentPane(panelPrincipal);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setSize(350, 250);
        ventana.setLocationRelativeTo(null);

        // El cajero solo usa Ventas y Clientes
        btnCategorias.setVisible(usuario.esAdmin());
        btnTours.setVisible(usuario.esAdmin());

        btnVentas.addActionListener(evento -> new FrmVenta());
        btnClientes.addActionListener(evento -> new FrmCliente());
        btnCategorias.addActionListener(evento -> new FrmCategoria());
        btnTours.addActionListener(evento -> new FrmProducto());
        ventana.setVisible(true);
    }

    // Diseño de la ventana
    private void armarVentana() {
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel panelBotones = new JPanel();
        panelBotones.add(btnVentas);
        panelBotones.add(btnClientes);
        panelBotones.add(btnCategorias);
        panelBotones.add(btnTours);
        panelPrincipal.add(panelBotones, BorderLayout.CENTER);
    }
}
