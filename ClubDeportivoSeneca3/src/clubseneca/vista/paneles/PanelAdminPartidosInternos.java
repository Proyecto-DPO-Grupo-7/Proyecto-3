package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: programacion y resultado de partidos internos entre dos equipos del club. */
public class PanelAdminPartidosInternos extends PanelFormulario {
    private ComboOpciones comboEquipo1;
    private ComboOpciones comboEquipo2;
    private JSpinner fecha;
    private JSpinner marcador1;
    private JSpinner marcador2;
    private JButton botonRegistrar;
    private TablaDatos tablaPartidos;

    public PanelAdminPartidosInternos() {
        super("Partidos internos", "Registra partidos entre equipos del club del mismo deporte y categoría.");
        comboEquipo1 = combo("Primer equipo");
        comboEquipo2 = combo("Segundo equipo");
        fecha = spinnerFecha("Fecha");
        marcador1 = spinnerEntero("Goles/puntos equipo 1", 0, 10000, 0);
        marcador2 = spinnerEntero("Goles/puntos equipo 2", 0, 10000, 0);
        botonRegistrar = boton("Registrar partido");
        tablaPartidos = agregarTabla("Partidos registrados");
    }

    public ComboOpciones getComboEquipo1() { return comboEquipo1; }
    public ComboOpciones getComboEquipo2() { return comboEquipo2; }
    public JSpinner getFecha() { return fecha; }
    public JSpinner getMarcador1() { return marcador1; }
    public JSpinner getMarcador2() { return marcador2; }
    public JButton getBotonRegistrar() { return botonRegistrar; }
    public TablaDatos getTablaPartidos() { return tablaPartidos; }
}
