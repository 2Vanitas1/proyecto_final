package pe.agenciatours.vista;
import pe.agenciatours.dao.UsuarioDAO;
import pe.agenciatours.model.Usuario;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class FrmLogin {
    private JPanel panelPrincipal = new JPanel();
    private JTextField txtUsuario = new JTextField();
    private JPasswordField txtPassword = new JPasswordField();
    private JButton btnIngresar = new JButton("Ingresar");

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private int intentosFallidos = 0;
    private JFrame ventana = new JFrame("Inicio de sesión");

    public FrmLogin() {
        armarVentana();
        ventana.setContentPane(panelPrincipal);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setSize(350, 180);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
        btnIngresar.addActionListener(evento -> ingresar());
    }

    private void ingresar() {
        try {
            String password = new String(txtPassword.getPassword());
            Usuario usuario = usuarioDAO.iniciarSesion(txtUsuario.getText().trim(), password);
            if (usuario != null) {
                ventana.dispose();
                new FrmMenu(usuario);
                return;
            }
            intentosFallidos++;
            JOptionPane.showMessageDialog(ventana, "Usuario o contraseña incorrectos");
            if (intentosFallidos >= 3) {
                btnIngresar.setEnabled(false);
            }
        } catch (IllegalStateException error) {
            JOptionPane.showMessageDialog(ventana, error.getMessage());
            btnIngresar.setEnabled(false);
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(ventana, "Error de base de datos: " + error.getMessage());
        }
    }


    // Diseño de la ventana
    private void armarVentana() {
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDatos.add(new JLabel("Usuario"));
        panelDatos.add(txtUsuario);
        panelDatos.add(new JLabel("Contraseña"));
        panelDatos.add(txtPassword);
        panelPrincipal.add(panelDatos, BorderLayout.NORTH);
        JPanel panelBotones = new JPanel();
        panelBotones.add(btnIngresar);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
    }
}
