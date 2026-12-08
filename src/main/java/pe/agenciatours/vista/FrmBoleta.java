package pe.agenciatours.vista;

import javax.swing.*;
import java.awt.*;

public class FrmBoleta {
    private JPanel panelPrincipal = new JPanel();
    private JTextArea txtBoleta = new JTextArea();
    private JButton btnCerrar = new JButton("Cerrar");

    public FrmBoleta(String texto) {
        armarVentana();
        JFrame ventana = new JFrame("Boleta de venta");
        ventana.setContentPane(panelPrincipal);
        ventana.setSize(400, 450);
        ventana.setLocationRelativeTo(null);
        txtBoleta.setText(texto);
        txtBoleta.setEditable(false);
        btnCerrar.addActionListener(evento -> ventana.dispose());
        ventana.setVisible(true);
    }

    // Diseño de la ventana
    private void armarVentana() {
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelPrincipal.add(new JScrollPane(txtBoleta), BorderLayout.CENTER);
        JPanel panelBotones = new JPanel();
        panelBotones.add(btnCerrar);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
    }
}
