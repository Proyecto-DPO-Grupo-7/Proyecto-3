package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: sugerencia de nuevos productos para la tienda o la cafeteria. */
public class PanelSugerencia extends PanelFormulario {
    private ComboOpciones comboTipo;
    private JTextField campoNombre;
    private JTextArea areaDescripcion;
    private JButton botonEnviar;
    private TablaDatos tablaSugerencias;

    public PanelSugerencia() {
        super("Sugerir producto", "Propón un artículo o snack; el administrador lo aprobará o rechazará.");
        comboTipo = combo("Tipo");
        campoNombre = campoTexto("Nombre propuesto");
        areaDescripcion = areaTexto("Descripción", 3);
        botonEnviar = boton("Enviar sugerencia");
        tablaSugerencias = agregarTabla("Mis sugerencias");
    }

    public ComboOpciones getComboTipo() { return comboTipo; }
    public JTextField getCampoNombre() { return campoNombre; }
    public JTextArea getAreaDescripcion() { return areaDescripcion; }
    public JButton getBotonEnviar() { return botonEnviar; }
    public TablaDatos getTablaSugerencias() { return tablaSugerencias; }
}
