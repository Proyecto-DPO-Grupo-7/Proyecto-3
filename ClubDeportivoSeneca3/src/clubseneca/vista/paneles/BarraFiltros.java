package clubseneca.vista.paneles;

import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import clubseneca.vista.componentes.Campos;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.DisposicionAjustable;
import clubseneca.vista.componentes.EstiloGUI;

/** Fila de filtros reutilizada por todas las graficas (combos, fechas y boton de actualizar). */
public class BarraFiltros extends JPanel {

    public BarraFiltros() {
        super(new DisposicionAjustable(java.awt.FlowLayout.LEFT, 10, 6));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(EstiloGUI.BORDE));
    }

    public ComboOpciones combo(String etiqueta) {
        add(EstiloGUI.etiquetaCampo(etiqueta));
        ComboOpciones combo = new ComboOpciones();
        combo.setPreferredSize(new java.awt.Dimension(150, 28));
        add(combo);
        return combo;
    }

    public JSpinner fecha(String etiqueta) {
        add(EstiloGUI.etiquetaCampo(etiqueta));
        JSpinner spinner = Campos.crearSpinnerFecha();
        spinner.setPreferredSize(new java.awt.Dimension(110, 28));
        add(spinner);
        return spinner;
    }

    public JButton boton(String texto) {
        JButton boton = EstiloGUI.botonPrimario(texto);
        add(boton);
        return boton;
    }

    public JLabel nota(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(EstiloGUI.TEXTO_SUAVE);
        add(etiqueta);
        return etiqueta;
    }
}
