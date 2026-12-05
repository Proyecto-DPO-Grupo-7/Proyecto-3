package clubseneca.controlador;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.VentanaBase;
import clubseneca.vista.componentes.Opcion;
import clubseneca.vista.componentes.PanelFormulario;

/**
 * Comportamiento comun de los controladores: acceso al club y al usuario en sesion,
 * guardado automatico, mensajes y manejo de cerrar sesion / cerrar ventana.
 */
public abstract class ControladorBase {
    protected ClubDeportivoSeneca club;
    protected Usuario usuario;

    protected ControladorBase(ClubDeportivoSeneca club, Usuario usuario) {
        this.club = club;
        this.usuario = usuario;
    }

    protected void guardar() {
        club.guardarDatos();
    }

    protected void exito(PanelFormulario panel, String mensaje) {
        panel.mostrarMensaje(mensaje, true);
        guardar();
    }

    protected void fallo(PanelFormulario panel, String mensaje) {
        panel.mostrarMensaje(mensaje, false);
    }

    protected void aviso(java.awt.Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje);
    }

    protected boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    protected List<Opcion> lista(String[] textos) {
        List<Opcion> opciones = new ArrayList<>();
        for (String texto : textos) {
            opciones.add(new Opcion(texto, texto));
        }
        return opciones;
    }

    /** Conecta cerrar sesion y el boton de cerrar ventana con el guardado de datos. */
    protected void configurarSesion(final VentanaBase ventana) {
        ventana.getBotonCerrarSesion().addActionListener(e -> {
            guardar();
            ventana.dispose();
            ControladorLogin.abrirLogin(club);
        });
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                guardar();
                ventana.dispose();
                System.exit(0);
            }
        });
    }
}
