package clubseneca.controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.VentanaAdministrador;
import clubseneca.vista.VentanaEmpleado;
import clubseneca.vista.VentanaLogin;
import clubseneca.vista.VentanaSocio;

/** Controlador de la pantalla de ingreso: autentica y abre la ventana que corresponde al tipo de usuario. */
public class ControladorLogin implements ActionListener {

    private VentanaLogin vista;
    private ClubDeportivoSeneca club;

    public ControladorLogin(VentanaLogin vista, ClubDeportivoSeneca club) {
        this.vista = vista;
        this.club = club;
        vista.getBotonIngresar().addActionListener(this);
    }

    /** Crea y muestra una pantalla de ingreso nueva (al iniciar o al cerrar sesion). */
    public static void abrirLogin(ClubDeportivoSeneca club) {
        VentanaLogin ventana = new VentanaLogin();
        new ControladorLogin(ventana, club);
        ventana.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String login = vista.getUsuarioIngresado().trim();
        String contrasena = vista.getContrasenaIngresada();

        Usuario encontrado = club.getGestionUsuarios().autenticar(login, contrasena);

        if (encontrado == null) {
            JOptionPane.showMessageDialog(vista, "Usuario o contraseña incorrectos");
            return;
        }

        if (encontrado.esSocio() && !((clubseneca.usuarios.Socio) encontrado).isActivo()) {
            JOptionPane.showMessageDialog(vista, "Esta cuenta fue dada de baja. Comunícate con la administración del club.");
            return;
        }

        if (encontrado.esAdministrador()) {
            VentanaAdministrador ventana = new VentanaAdministrador(encontrado);
            new ControladorAdministrador(ventana, club, encontrado);
            ventana.setVisible(true);
        } else if (encontrado.esSocio() || encontrado.esInvitadoTorneo()) {
            VentanaSocio ventana = new VentanaSocio(encontrado);
            new ControladorSocio(ventana, club, encontrado);
            ventana.setVisible(true);
        } else if (encontrado.esEmpleado()) {
            VentanaEmpleado ventana = new VentanaEmpleado(encontrado);
            new ControladorEmpleado(ventana, club, encontrado);
            ventana.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(vista, "Este tipo de usuario no tiene ventana asignada.");
            return;
        }
        vista.dispose();
    }
}
