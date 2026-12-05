package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: inscripcion del socio en equipos deportivos del club. */
public class PanelEquipos extends PanelFormulario {
    private ComboOpciones comboEquipo;
    private JTextField campoPosicion;
    private JSpinner numeroCamiseta;
    private JButton botonInscribir;
    private TablaDatos tablaEquipos;
    private TablaDatos tablaMisEquipos;

    public PanelEquipos() {
        super("Equipos", "Únete a un equipo según tu edad, el cupo disponible y la camiseta libre.");
        comboEquipo = combo("Equipo");
        campoPosicion = campoTexto("Posición");
        numeroCamiseta = spinnerEntero("Camiseta", 1, 999, 10);
        botonInscribir = boton("Inscribirme en el equipo");
        tablaEquipos = agregarTabla("Equipos del club");
        tablaMisEquipos = agregarTabla("Mis equipos");
    }

    public ComboOpciones getComboEquipo() { return comboEquipo; }
    public JTextField getCampoPosicion() { return campoPosicion; }
    public JSpinner getNumeroCamiseta() { return numeroCamiseta; }
    public JButton getBotonInscribir() { return botonInscribir; }
    public TablaDatos getTablaEquipos() { return tablaEquipos; }
    public TablaDatos getTablaMisEquipos() { return tablaMisEquipos; }
}
