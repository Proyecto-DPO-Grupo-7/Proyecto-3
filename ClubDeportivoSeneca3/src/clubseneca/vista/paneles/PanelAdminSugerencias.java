package clubseneca.vista.paneles;

import javax.swing.JButton;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: revision de sugerencias de productos enviadas por empleados. */
public class PanelAdminSugerencias extends PanelFormulario {
    private JButton botonAprobar;
    private JButton botonRechazar;
    private TablaDatos tablaSugerencias;

    public PanelAdminSugerencias() {
        super("Sugerencias de productos", "Aprueba o rechaza las propuestas pendientes.");
        botonAprobar = boton("Aprobar seleccionada");
        botonRechazar = botonPeligro("Rechazar seleccionada");
        tablaSugerencias = agregarTabla("Sugerencias");
    }

    public JButton getBotonAprobar() { return botonAprobar; }
    public JButton getBotonRechazar() { return botonRechazar; }
    public TablaDatos getTablaSugerencias() { return tablaSugerencias; }
}
