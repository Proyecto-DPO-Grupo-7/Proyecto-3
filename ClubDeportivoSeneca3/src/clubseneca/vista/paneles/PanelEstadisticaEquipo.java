package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: registro de estadisticas individuales (goles, puntos, aces...) en partidos de equipo. */
public class PanelEstadisticaEquipo extends PanelFormulario {
    private ComboOpciones comboPartido;
    private ComboOpciones comboJugador;
    private ComboOpciones comboEstadistica;
    private JSpinner cantidad;
    private JButton botonRegistrar;
    private TablaDatos tablaRegistradas;

    public PanelEstadisticaEquipo() {
        super("Estadísticas de partido", "Registra las acciones de cada jugador en un partido de equipo.");
        comboPartido = combo("Partido");
        comboJugador = combo("Jugador");
        comboEstadistica = combo("Estadística");
        cantidad = spinnerEntero("Cantidad", 1, 200, 1);
        botonRegistrar = boton("Registrar estadística");
        tablaRegistradas = agregarTabla("Estadísticas registradas en el partido");
    }

    public ComboOpciones getComboPartido() { return comboPartido; }
    public ComboOpciones getComboJugador() { return comboJugador; }
    public ComboOpciones getComboEstadistica() { return comboEstadistica; }
    public JSpinner getCantidad() { return cantidad; }
    public JButton getBotonRegistrar() { return botonRegistrar; }
    public TablaDatos getTablaRegistradas() { return tablaRegistradas; }
}
