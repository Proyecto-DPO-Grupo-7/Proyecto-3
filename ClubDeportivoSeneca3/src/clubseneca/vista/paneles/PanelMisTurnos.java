package clubseneca.vista.paneles;

import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: turnos semanales asignados al empleado. */
public class PanelMisTurnos extends PanelFormulario {
    private TablaDatos tablaTurnos;

    public PanelMisTurnos() {
        super("Mis turnos", "Horarios semanales que tienes asignados.");
        tablaTurnos = agregarTabla("Turnos asignados");
    }

    public TablaDatos getTablaTurnos() { return tablaTurnos; }
}
