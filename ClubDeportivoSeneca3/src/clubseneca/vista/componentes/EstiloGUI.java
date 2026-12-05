package clubseneca.vista.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

/**
 * Colores, fuentes y fabricas de componentes para que todas las ventanas
 * mantengan la misma apariencia (la del login y los menus ya existentes).
 */
public class EstiloGUI {
    public static final Color AZUL = new Color(25, 55, 90);
    public static final Color AZUL_MENU = new Color(39, 75, 115);
    public static final Color AZUL_ACCION = new Color(47, 109, 181);
    public static final Color FONDO = new Color(245, 247, 250);
    public static final Color BORDE = new Color(220, 225, 230);
    public static final Color VERDE = new Color(30, 130, 80);
    public static final Color ROJO = new Color(190, 50, 70);
    public static final Color TEXTO_SUAVE = new Color(100, 110, 125);

    public static final Font FUENTE_TITULO = new Font("Arial", Font.BOLD, 26);
    public static final Font FUENTE_NORMAL = new Font("Arial", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("Arial", Font.BOLD, 13);

    /** Usa el aspecto multiplataforma para que los colores de los botones se vean igual en todos los sistemas. */
    public static void aplicarTema() {
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("Button.font", FUENTE_NORMAL);
            UIManager.put("Label.font", FUENTE_NORMAL);
            UIManager.put("TextField.font", FUENTE_NORMAL);
            UIManager.put("ComboBox.font", FUENTE_NORMAL);
            UIManager.put("Spinner.font", FUENTE_NORMAL);
            UIManager.put("Table.font", FUENTE_NORMAL);
            UIManager.put("TextArea.font", FUENTE_NORMAL);
            UIManager.put("CheckBox.font", FUENTE_NORMAL);
            UIManager.put("TabbedPane.font", FUENTE_NEGRITA);
        } catch (Exception e) {
            // si no se puede cambiar el aspecto se usa el de por defecto
        }
    }

    public static JButton botonPrimario(String texto) {
        return boton(texto, AZUL_ACCION);
    }

    public static JButton botonSecundario(String texto) {
        return boton(texto, new Color(105, 118, 135));
    }

    public static JButton botonPeligro(String texto) {
        return boton(texto, ROJO);
    }

    private static JButton boton(String texto, Color fondo) {
        JButton boton = new JButton(texto);
        boton.setBackground(fondo);
        boton.setForeground(Color.WHITE);
        boton.setFont(FUENTE_NEGRITA);
        boton.setFocusPainted(false);
        boton.setOpaque(true);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    public static JLabel titulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(FUENTE_TITULO);
        etiqueta.setForeground(AZUL);
        return etiqueta;
    }

    public static JLabel descripcion(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Arial", Font.PLAIN, 14));
        etiqueta.setForeground(TEXTO_SUAVE);
        return etiqueta;
    }

    public static JLabel etiquetaCampo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(FUENTE_NEGRITA);
        etiqueta.setForeground(new Color(50, 60, 75));
        return etiqueta;
    }

    public static JPanel tarjeta() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        return panel;
    }
}
