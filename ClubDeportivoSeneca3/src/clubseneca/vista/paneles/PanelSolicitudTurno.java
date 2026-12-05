package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: solicitud de cambio de turno que el administrador aprobara o rechazara. */
public class PanelSolicitudTurno extends PanelFormulario {
    private ComboOpciones comboTurnoActual;
    private ComboOpciones comboDia;
    private JSpinner horaInicio;
    private JSpinner horaFin;
    private JButton botonSolicitar;
    private TablaDatos tablaSolicitudes;

    public PanelSolicitudTurno() {
        super("Solicitar cambio de turno", "Elige el turno que quieres cambiar y propón el nuevo horario.");
        comboTurnoActual = combo("Turno actual");
        comboDia = combo("Día propuesto");
        horaInicio = spinnerHora("Hora de inicio", "08:00");
        horaFin = spinnerHora("Hora de fin", "12:00");
        botonSolicitar = boton("Enviar solicitud");
        tablaSolicitudes = agregarTabla("Mis solicitudes");
    }

    public ComboOpciones getComboTurnoActual() { return comboTurnoActual; }
    public ComboOpciones getComboDia() { return comboDia; }
    public JSpinner getHoraInicio() { return horaInicio; }
    public JSpinner getHoraFin() { return horaFin; }
    public JButton getBotonSolicitar() { return botonSolicitar; }
    public TablaDatos getTablaSolicitudes() { return tablaSolicitudes; }
}
