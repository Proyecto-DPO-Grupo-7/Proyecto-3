package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: creacion y baja de equipos deportivos. */
public class PanelAdminEquipos extends PanelFormulario {
    private JTextField campoNombre;
    private ComboOpciones comboDeporte;
    private ComboOpciones comboCategoria;
    private JSpinner cupo;
    private JButton botonCrear;
    private JButton botonBaja;
    private TablaDatos tablaEquipos;

    public PanelAdminEquipos() {
        super("Equipos deportivos", "Crea equipos de fútbol, baloncesto o voleibol y dalos de baja.");
        campoNombre = campoTexto("Nombre del equipo");
        comboDeporte = combo("Deporte");
        comboCategoria = combo("Categoría");
        cupo = spinnerEntero("Cupo máximo", 1, 100, 20);
        botonCrear = boton("Crear equipo");
        botonBaja = botonPeligro("Dar de baja el equipo seleccionado");
        tablaEquipos = agregarTabla("Equipos");
    }

    public JTextField getCampoNombre() { return campoNombre; }
    public ComboOpciones getComboDeporte() { return comboDeporte; }
    public ComboOpciones getComboCategoria() { return comboCategoria; }
    public JSpinner getCupo() { return cupo; }
    public JButton getBotonCrear() { return botonCrear; }
    public JButton getBotonBaja() { return botonBaja; }
    public TablaDatos getTablaEquipos() { return tablaEquipos; }
}
