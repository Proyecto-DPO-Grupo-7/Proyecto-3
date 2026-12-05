package clubseneca.vista.paneles;

import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: consulta de reservas y partidos de practica del socio. */
public class PanelMisReservas extends PanelFormulario {
    private TablaDatos tablaReservas;
    private TablaDatos tablaPartidos;

    public PanelMisReservas() {
        super("Mis reservas y partidos", "Resumen de tus reservas de instalaciones y tus partidos de práctica.");
        tablaReservas = agregarTabla("Reservas de instalaciones");
        tablaPartidos = agregarTabla("Partidos de práctica");
    }

    public TablaDatos getTablaReservas() { return tablaReservas; }
    public TablaDatos getTablaPartidos() { return tablaPartidos; }
}
