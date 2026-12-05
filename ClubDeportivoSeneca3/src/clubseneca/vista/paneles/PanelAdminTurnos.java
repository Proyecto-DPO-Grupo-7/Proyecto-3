package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: asignacion de turnos semanales y resolucion de solicitudes de cambio. */
public class PanelAdminTurnos extends PanelFormulario {
    private ComboOpciones comboEmpleado;
    private ComboOpciones comboDia;
    private JSpinner horaInicio;
    private JSpinner horaFin;
    private JButton botonAsignar;
    private JButton botonAprobar;
    private JButton botonRechazar;
    private TablaDatos tablaTurnos;
    private TablaDatos tablaSolicitudes;

    public PanelAdminTurnos() {
        super("Turnos", "Asigna turnos y resuelve las solicitudes (se exige cobertura de 2 entrenadores y 1 fisioterapeuta).");
        comboEmpleado = combo("Empleado");
        comboDia = combo("Día");
        horaInicio = spinnerHora("Hora de inicio", "08:00");
        horaFin = spinnerHora("Hora de fin", "12:00");
        botonAsignar = boton("Asignar turno");
        botonAprobar = boton("Aprobar solicitud seleccionada");
        botonRechazar = botonPeligro("Rechazar solicitud seleccionada");
        tablaTurnos = agregarTabla("Turnos asignados");
        tablaSolicitudes = agregarTabla("Solicitudes de cambio");
    }

    public ComboOpciones getComboEmpleado() { return comboEmpleado; }
    public ComboOpciones getComboDia() { return comboDia; }
    public JSpinner getHoraInicio() { return horaInicio; }
    public JSpinner getHoraFin() { return horaFin; }
    public JButton getBotonAsignar() { return botonAsignar; }
    public JButton getBotonAprobar() { return botonAprobar; }
    public JButton getBotonRechazar() { return botonRechazar; }
    public TablaDatos getTablaTurnos() { return tablaTurnos; }
    public TablaDatos getTablaSolicitudes() { return tablaSolicitudes; }
}
