package clubseneca.vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import clubseneca.vista.componentes.EstiloGUI;

/**
 * Ventana principal comun a los tres perfiles (socio, empleado y administrador):
 * menu lateral con las secciones y un panel central de tarjetas (CardLayout).
 * Es una vista: solo organiza paneles; los controladores reaccionan a sus botones.
 */
public abstract class VentanaBase extends JFrame {

    private JPanel menu;
    private JPanel panelContenido;
    private CardLayout tarjetas;
    private JButton botonCerrarSesion;
    private Map<String, JButton> botones;
    private String seccionActual;
    private Consumer<String> alMostrarSeccion;

    protected VentanaBase(String titulo, String perfil, String usuario) {
        setTitle(titulo);
        setSize(1180, 740);
        setMinimumSize(new Dimension(980, 620));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        botones = new HashMap<>();

        menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(EstiloGUI.AZUL);
        menu.setBorder(BorderFactory.createEmptyBorder(20, 12, 12, 12));

        JLabel nombreClub = new JLabel("CLUB SÉNECA", SwingConstants.CENTER);
        nombreClub.setForeground(Color.WHITE);
        nombreClub.setFont(new Font("Arial", Font.BOLD, 21));
        nombreClub.setAlignmentX(CENTER_ALIGNMENT);
        JLabel etiquetaPerfil = new JLabel(perfil, SwingConstants.CENTER);
        etiquetaPerfil.setForeground(Color.WHITE);
        etiquetaPerfil.setFont(new Font("Arial", Font.PLAIN, 13));
        etiquetaPerfil.setAlignmentX(CENTER_ALIGNMENT);
        JLabel etiquetaUsuario = new JLabel(usuario, SwingConstants.CENTER);
        etiquetaUsuario.setForeground(new Color(170, 195, 225));
        etiquetaUsuario.setFont(new Font("Arial", Font.PLAIN, 12));
        etiquetaUsuario.setAlignmentX(CENTER_ALIGNMENT);
        menu.add(nombreClub);
        menu.add(Box.createVerticalStrut(2));
        menu.add(etiquetaPerfil);
        menu.add(etiquetaUsuario);
        menu.add(Box.createVerticalStrut(14));

        tarjetas = new CardLayout();
        panelContenido = new JPanel(tarjetas);
        panelContenido.setBackground(EstiloGUI.FONDO);

        botonCerrarSesion = new JButton("Cerrar sesión");
        configurarBoton(botonCerrarSesion);
        botonCerrarSesion.setBackground(EstiloGUI.ROJO);

        JScrollPane desplazamiento = new JScrollPane(menu, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.setBorder(null);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(14);
        desplazamiento.setPreferredSize(new Dimension(250, 700));
        desplazamiento.getViewport().setBackground(EstiloGUI.AZUL);

        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBackground(EstiloGUI.AZUL);
        lateral.add(desplazamiento, BorderLayout.CENTER);
        JPanel sur = new JPanel(new BorderLayout());
        sur.setBackground(EstiloGUI.AZUL);
        sur.setBorder(BorderFactory.createEmptyBorder(6, 12, 14, 12));
        sur.add(botonCerrarSesion, BorderLayout.CENTER);
        lateral.add(sur, BorderLayout.SOUTH);

        add(lateral, BorderLayout.WEST);
        add(panelContenido, BorderLayout.CENTER);
    }

    protected void configurarBoton(JButton boton) {
        boton.setBackground(EstiloGUI.AZUL_MENU);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.PLAIN, 13));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 10));
        boton.setAlignmentX(CENTER_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    }

    public void agregarSeccion(final String nombre, JPanel panel) {
        panelContenido.add(panel, nombre);
        JButton boton = new JButton(nombre);
        configurarBoton(boton);
        boton.addActionListener(e -> mostrarSeccion(nombre));
        botones.put(nombre, boton);
        menu.add(Box.createVerticalStrut(4));
        menu.add(boton);
    }

    public void mostrarSeccion(String nombre) {
        tarjetas.show(panelContenido, nombre);
        seccionActual = nombre;
        for (Map.Entry<String, JButton> entrada : botones.entrySet()) {
            if (entrada.getKey().equals(nombre)) {
                entrada.getValue().setBackground(EstiloGUI.AZUL_ACCION);
            } else {
                entrada.getValue().setBackground(EstiloGUI.AZUL_MENU);
            }
        }
        if (alMostrarSeccion != null) {
            alMostrarSeccion.accept(nombre);
        }
    }

    /** Agrupa varios paneles en pestanas dentro de una sola seccion del menu. */
    protected static JPanel conPestanas(String[] nombres, JPanel[] paneles) {
        javax.swing.JTabbedPane pestanas = new javax.swing.JTabbedPane();
        for (int i = 0; i < nombres.length; i++) {
            pestanas.addTab(nombres[i], paneles[i]);
        }
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(EstiloGUI.FONDO);
        contenedor.add(pestanas, BorderLayout.CENTER);
        return contenedor;
    }

    public String getSeccionActual() {
        return seccionActual;
    }

    /** El controlador se registra aqui para refrescar los datos cada vez que se abre una seccion. */
    public void setAlMostrarSeccion(Consumer<String> accion) {
        this.alMostrarSeccion = accion;
    }

    public JButton getBotonCerrarSesion() {
        return botonCerrarSesion;
    }
}
