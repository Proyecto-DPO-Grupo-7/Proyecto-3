package clubseneca.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Pantalla de bienvenida con tarjetas de acceso rapido. Cada tarjeta lleva un
 * texto de resumen que el controlador actualiza con datos reales del modelo.
 */
public class PanelInicio extends JPanel {
    private JPanel rejilla;
    private JPanel zonaBotones;
    private Consumer<String> navegador;

    public PanelInicio(String titulo, String bienvenida) {
        setLayout(new BorderLayout(20, 20));
        setBackground(EstiloGUI.FONDO);
        setBorder(BorderFactory.createEmptyBorder(35, 35, 35, 35));

        JLabel etiquetaTitulo = new JLabel(titulo);
        etiquetaTitulo.setFont(new Font("Arial", Font.BOLD, 28));
        etiquetaTitulo.setForeground(EstiloGUI.AZUL);
        JLabel etiquetaBienvenida = new JLabel(bienvenida);
        etiquetaBienvenida.setFont(new Font("Arial", Font.PLAIN, 17));

        JPanel superior = new JPanel(new GridLayout(2, 1, 5, 5));
        superior.setBackground(EstiloGUI.FONDO);
        superior.add(etiquetaTitulo);
        superior.add(etiquetaBienvenida);

        rejilla = new JPanel(new GridLayout(0, 2, 20, 20));
        rejilla.setBackground(EstiloGUI.FONDO);
        zonaBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        zonaBotones.setBackground(EstiloGUI.FONDO);

        add(superior, BorderLayout.NORTH);
        add(rejilla, BorderLayout.CENTER);
        add(zonaBotones, BorderLayout.SOUTH);
    }

    public void setNavegador(Consumer<String> navegador) {
        this.navegador = navegador;
    }

    /** Devuelve la etiqueta de resumen para que el controlador la complete. */
    public JLabel agregarTarjeta(String titulo, String descripcion, final String destino) {
        JPanel tarjeta = new JPanel(new GridLayout(3, 1, 5, 5));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(EstiloGUI.BORDE),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        JLabel nombre = new JLabel(titulo);
        nombre.setFont(new Font("Arial", Font.BOLD, 20));
        nombre.setForeground(EstiloGUI.AZUL);
        JLabel detalle = new JLabel(descripcion);
        detalle.setForeground(EstiloGUI.TEXTO_SUAVE);
        JLabel resumen = new JLabel(" ");
        resumen.setFont(new Font("Arial", Font.BOLD, 14));
        resumen.setForeground(EstiloGUI.AZUL_ACCION);
        tarjeta.add(nombre);
        tarjeta.add(detalle);
        tarjeta.add(resumen);
        if (destino != null) {
            tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tarjeta.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent evento) {
                    if (navegador != null) {
                        navegador.accept(destino);
                    }
                }
            });
        }
        rejilla.add(tarjeta);
        return resumen;
    }

    public JButton agregarBoton(String texto) {
        JButton boton = EstiloGUI.botonPrimario(texto);
        zonaBotones.add(boton);
        return boton;
    }
}
