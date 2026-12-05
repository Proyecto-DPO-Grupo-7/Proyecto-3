package clubseneca.vista.paneles;

import javax.swing.JLabel;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: puntos de fidelidad y bonos de descuento ganados en torneos. */
public class PanelBonos extends PanelFormulario {
    private JLabel etiquetaPuntos;
    private TablaDatos tablaBonos;

    public PanelBonos() {
        super("Bonos y puntos", "Consulta tus puntos de fidelidad y los bonos ganados en torneos recreativos.");
        etiquetaPuntos = new JLabel(" ");
        etiquetaPuntos.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
        etiquetaPuntos.setForeground(EstiloGUI.AZUL_ACCION);
        agregarInfo(etiquetaPuntos);
        tablaBonos = agregarTabla("Mis bonos");
    }

    public JLabel getEtiquetaPuntos() { return etiquetaPuntos; }
    public TablaDatos getTablaBonos() { return tablaBonos; }
}
