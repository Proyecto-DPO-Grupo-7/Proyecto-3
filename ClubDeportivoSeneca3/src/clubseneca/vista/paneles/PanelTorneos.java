package clubseneca.vista.paneles;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/**
 * Vista: lista de torneos con su detalle (participantes, encuentros, ganador).
 * Segun el modo permite solo consultar, inscribirse, retirarse o ambas cosas.
 */
public class PanelTorneos extends PanelFormulario {
    public static final int CONSULTA = 0;
    public static final int INSCRIBIR = 1;
    public static final int RETIRAR = 2;
    public static final int AMBOS = 3;

    private int modo;
    private ComboOpciones comboPareja;
    private JButton botonInscribir;
    private JButton botonRetirar;
    private TablaDatos tablaTorneos;
    private JTextArea areaDetalle;

    public PanelTorneos(String titulo, String descripcion, int modo) {
        super(titulo, descripcion);
        this.modo = modo;
        if (modo == INSCRIBIR || modo == AMBOS) {
            comboPareja = combo("Pareja (solo dobles)");
            botonInscribir = boton("Inscribirme al torneo seleccionado");
        }
        if (modo == RETIRAR || modo == AMBOS) {
            botonRetirar = botonPeligro("Retirarme del torneo seleccionado");
        }
        tablaTorneos = agregarTabla("Torneos del club (selecciona uno para ver el detalle)");
        areaDetalle = new JTextArea(8, 40);
        areaDetalle.setEditable(false);
        areaDetalle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaDetalle.setBackground(Color.WHITE);
        JScrollPane desplazamiento = new JScrollPane(areaDetalle);
        desplazamiento.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(EstiloGUI.BORDE), "Detalle del torneo"));
        agregarContenido(desplazamiento);
    }

    public int getModo() { return modo; }
    public ComboOpciones getComboPareja() { return comboPareja; }
    public JButton getBotonInscribir() { return botonInscribir; }
    public JButton getBotonRetirar() { return botonRetirar; }
    public TablaDatos getTablaTorneos() { return tablaTorneos; }
    public JTextArea getAreaDetalle() { return areaDetalle; }
}
