package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JLabel;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: cuantos jugadores de un equipo estan habilitados y si el equipo puede jugar. */
public class PanelHabilitados extends PanelFormulario {
    private ComboOpciones comboEquipo;
    private JButton botonConsultar;
    private JLabel etiquetaResumen;
    private TablaDatos tablaJugadores;

    public PanelHabilitados() {
        super("Habilitados de un equipo", "Consulta qué jugadores pueden participar y si el equipo cumple el mínimo.");
        comboEquipo = combo("Equipo");
        botonConsultar = boton("Consultar");
        etiquetaResumen = new JLabel(" ");
        etiquetaResumen.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
        etiquetaResumen.setForeground(EstiloGUI.AZUL);
        agregarInfo(etiquetaResumen);
        tablaJugadores = agregarTabla("Jugadores del equipo");
    }

    public ComboOpciones getComboEquipo() { return comboEquipo; }
    public JButton getBotonConsultar() { return botonConsultar; }
    public JLabel getEtiquetaResumen() { return etiquetaResumen; }
    public TablaDatos getTablaJugadores() { return tablaJugadores; }
}
