package clubseneca.vista.paneles;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: tienda y cafeteria con carrito, descuentos, puntos, bonos y propina. La usan socios, empleados e invitados. */
public class PanelCompra extends PanelFormulario {
    private ComboOpciones comboProducto;
    private JSpinner cantidad;
    private ComboOpciones comboBono;
    private JSpinner puntos;
    private JSpinner propina;
    private JCheckBox instalacionRestringida;
    private JButton botonAgregar;
    private JButton botonQuitar;
    private JButton botonVaciar;
    private JButton botonCalcular;
    private JButton botonConfirmar;
    private TablaDatos tablaCatalogo;
    private TablaDatos tablaCarrito;
    private JTextArea areaResumen;
    private JLabel etiquetaPuntos;

    public PanelCompra(String titulo, String descripcion) {
        super(titulo, descripcion);
        comboProducto = combo("Producto");
        cantidad = spinnerEntero("Cantidad", 1, 10000, 1);
        comboBono = combo("Bono de torneo");
        puntos = spinnerDecimal("Puntos a redimir", 0, 100000000, 0, 100);
        propina = spinnerDecimal("Propina cafetería (%)", 0, 100, 10, 1);
        instalacionRestringida = check("Acceso", "Estoy en una instalación restringida (bebidas calientes)");
        botonAgregar = boton("Agregar al carrito");
        botonQuitar = botonSecundario("Quitar seleccionado");
        botonVaciar = botonSecundario("Vaciar carrito");
        botonCalcular = botonSecundario("Calcular total");
        botonConfirmar = boton("Confirmar compra");

        tablaCatalogo = new TablaDatos("Catálogo");
        tablaCarrito = new TablaDatos("Carrito");
        JPanel tablas = new JPanel(new GridLayout(1, 2, 12, 0));
        tablas.setBackground(EstiloGUI.FONDO);
        tablas.add(tablaCatalogo);
        tablas.add(tablaCarrito);

        areaResumen = new JTextArea(6, 30);
        areaResumen.setEditable(false);
        areaResumen.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 12));
        JScrollPane desplazamiento = new JScrollPane(areaResumen);
        desplazamiento.setBorder(BorderFactory.createLineBorder(EstiloGUI.BORDE));
        etiquetaPuntos = new JLabel(" ");
        etiquetaPuntos.setFont(EstiloGUI.FUENTE_NEGRITA);
        etiquetaPuntos.setForeground(EstiloGUI.AZUL);

        JPanel inferior = new JPanel(new BorderLayout(0, 4));
        inferior.setBackground(EstiloGUI.FONDO);
        inferior.add(etiquetaPuntos, BorderLayout.NORTH);
        inferior.add(desplazamiento, BorderLayout.CENTER);
        inferior.setPreferredSize(new java.awt.Dimension(300, 140));

        JPanel central = new JPanel(new BorderLayout(0, 8));
        central.setBackground(EstiloGUI.FONDO);
        central.add(tablas, BorderLayout.CENTER);
        central.add(inferior, BorderLayout.SOUTH);
        agregarContenido(central);
    }

    public ComboOpciones getComboProducto() { return comboProducto; }
    public JSpinner getCantidad() { return cantidad; }
    public ComboOpciones getComboBono() { return comboBono; }
    public JSpinner getPuntos() { return puntos; }
    public JSpinner getPropina() { return propina; }
    public JCheckBox getInstalacionRestringida() { return instalacionRestringida; }
    public JButton getBotonAgregar() { return botonAgregar; }
    public JButton getBotonQuitar() { return botonQuitar; }
    public JButton getBotonVaciar() { return botonVaciar; }
    public JButton getBotonCalcular() { return botonCalcular; }
    public JButton getBotonConfirmar() { return botonConfirmar; }
    public TablaDatos getTablaCatalogo() { return tablaCatalogo; }
    public TablaDatos getTablaCarrito() { return tablaCarrito; }
    public JTextArea getAreaResumen() { return areaResumen; }
    public JLabel getEtiquetaPuntos() { return etiquetaPuntos; }
}
