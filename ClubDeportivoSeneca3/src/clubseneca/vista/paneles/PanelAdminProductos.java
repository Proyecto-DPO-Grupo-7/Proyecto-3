package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: creacion de productos (articulos de tienda, bebidas y snacks). */
public class PanelAdminProductos extends PanelFormulario {
    private ComboOpciones comboTipo;
    private JTextField campoNombre;
    private JSpinner precio;
    private JTextField campoCategoria;
    private JCheckBox caliente;
    private JTextField campoAlergenos;
    private JButton botonCrear;
    private TablaDatos tablaProductos;

    public PanelAdminProductos() {
        super("Productos", "Artículos de tienda (IVA 19 %), bebidas y snacks de cafetería (impuesto 8 %). Los snacks requieren alérgenos.");
        comboTipo = combo("Tipo");
        campoNombre = campoTexto("Nombre");
        precio = spinnerDecimal("Precio", 1, 100000000, 5000, 500);
        campoCategoria = campoTexto("Categoría (artículo)");
        caliente = check("Bebida", "Es una bebida caliente");
        campoAlergenos = campoTexto("Alérgenos (snack, separados por coma)");
        botonCrear = boton("Crear producto");
        tablaProductos = agregarTabla("Productos registrados");
    }

    public ComboOpciones getComboTipo() { return comboTipo; }
    public JTextField getCampoNombre() { return campoNombre; }
    public JSpinner getPrecio() { return precio; }
    public JTextField getCampoCategoria() { return campoCategoria; }
    public JCheckBox getCaliente() { return caliente; }
    public JTextField getCampoAlergenos() { return campoAlergenos; }
    public JButton getBotonCrear() { return botonCrear; }
    public TablaDatos getTablaProductos() { return tablaProductos; }
}
