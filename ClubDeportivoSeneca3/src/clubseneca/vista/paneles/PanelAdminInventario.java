package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: ubicaciones de inventario, reabastecimiento y traslado de articulos. */
public class PanelAdminInventario extends PanelFormulario {
    private JTextField campoUbicacion;
    private JButton botonCrearUbicacion;
    private ComboOpciones comboArticulo;
    private ComboOpciones comboOrigen;
    private ComboOpciones comboDestino;
    private JSpinner unidades;
    private JButton botonReabastecer;
    private JButton botonMover;
    private TablaDatos tablaInventario;

    public PanelAdminInventario() {
        super("Inventario", "Reabastece un artículo en una ubicación o muévelo entre ubicaciones (origen → destino).");
        campoUbicacion = campoTexto("Nueva ubicación");
        botonCrearUbicacion = boton("Crear ubicación");
        comboArticulo = combo("Artículo");
        unidades = spinnerEntero("Unidades", 1, 1000000, 10);
        comboOrigen = combo("Ubicación origen / reabastecer");
        comboDestino = combo("Ubicación destino");
        botonReabastecer = boton("Reabastecer en la ubicación 'origen'");
        botonMover = boton("Mover origen → destino");
        tablaInventario = agregarTabla("Existencias");
    }

    public JTextField getCampoUbicacion() { return campoUbicacion; }
    public JButton getBotonCrearUbicacion() { return botonCrearUbicacion; }
    public ComboOpciones getComboArticulo() { return comboArticulo; }
    public ComboOpciones getComboOrigen() { return comboOrigen; }
    public ComboOpciones getComboDestino() { return comboDestino; }
    public JSpinner getUnidades() { return unidades; }
    public JButton getBotonReabastecer() { return botonReabastecer; }
    public JButton getBotonMover() { return botonMover; }
    public TablaDatos getTablaInventario() { return tablaInventario; }
}
