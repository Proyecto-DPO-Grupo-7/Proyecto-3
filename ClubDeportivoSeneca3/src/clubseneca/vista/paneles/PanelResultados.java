package clubseneca.vista.paneles;

import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: resultados de los partidos de equipo en los que participa el socio y sus estadisticas. */
public class PanelResultados extends PanelFormulario {
    private TablaDatos tablaPartidos;
    private TablaDatos tablaEstadisticas;

    public PanelResultados() {
        super("Resultados y estadísticas", "Partidos de tus equipos y las estadísticas registradas a tu nombre.");
        tablaPartidos = agregarTabla("Partidos de mis equipos");
        tablaEstadisticas = agregarTabla("Mis estadísticas");
    }

    public TablaDatos getTablaPartidos() { return tablaPartidos; }
    public TablaDatos getTablaEstadisticas() { return tablaEstadisticas; }
}
