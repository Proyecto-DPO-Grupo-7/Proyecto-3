package clubseneca.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.consola.DatosIniciales;
import clubseneca.controlador.ControladorLogin;
import clubseneca.vista.componentes.EstiloGUI;
import javax.swing.SwingUtilities;

/**
 * Vista de ingreso al sistema. No contiene logica: el ControladorLogin escucha el boton
 * y decide que ventana abrir segun el tipo de usuario.
 */
public class VentanaLogin extends JFrame {

    private JTextField campoUsuario;
    private JPasswordField campoContrasena;
    private JButton botonIngresar;

    public VentanaLogin() {

        setTitle("Club Deportivo Seneca");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setBackground(Color.WHITE);
        panelPrincipal.setLayout(new BorderLayout());
        panelPrincipal.setBorder(
            BorderFactory.createEmptyBorder(35, 45, 35, 45)
        );

        JLabel titulo = new JLabel(
            "CLUB DEPORTIVO SENECA",
            SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 23));
        titulo.setForeground(new Color(25, 55, 90));

        JLabel subtitulo = new JLabel(
            "Iniciar sesión",
            SwingConstants.CENTER
        );
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel panelCampos = new JPanel(new GridLayout(5, 1, 5, 5));
        panelCampos.setBackground(Color.WHITE);

        JLabel etiquetaUsuario = new JLabel("Usuario");
        campoUsuario = new JTextField();

        JLabel etiquetaContrasena = new JLabel("Contraseña");
        campoContrasena = new JPasswordField();

        botonIngresar = new JButton("INGRESAR");
        botonIngresar.setBackground(new Color(25, 55, 90));
        botonIngresar.setForeground(Color.WHITE);
        botonIngresar.setFocusPainted(false);

        panelCampos.add(etiquetaUsuario);
        panelCampos.add(campoUsuario);
        panelCampos.add(etiquetaContrasena);
        panelCampos.add(campoContrasena);
        panelCampos.add(botonIngresar);

        JPanel panelSuperior = new JPanel(new GridLayout(2, 1, 5, 5));
        panelSuperior.setBackground(Color.WHITE);
        panelSuperior.add(titulo);
        panelSuperior.add(subtitulo);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(panelCampos, BorderLayout.CENTER);

        add(panelPrincipal);
        getRootPane().setDefaultButton(botonIngresar);
    }

    public static void main(String[] args) {

        EstiloGUI.aplicarTema();

        ClubDeportivoSeneca club = new ClubDeportivoSeneca();

        club.cargarDatos();
        DatosIniciales.preparar(club);

        SwingUtilities.invokeLater(() -> ControladorLogin.abrirLogin(club));
    }

    public String getUsuarioIngresado() {
        return campoUsuario.getText();
    }

    public String getContrasenaIngresada() {
        return new String(campoContrasena.getPassword());
    }

    public JButton getBotonIngresar() {
        return botonIngresar;
    }
}
