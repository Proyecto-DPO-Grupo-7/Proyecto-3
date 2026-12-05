package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: reserva de instalaciones deportivas por parte de un socio. */
public class PanelReservar extends PanelFormulario {
    private ComboOpciones comboDisciplina;
    private ComboOpciones comboInstalacion;
    private JSpinner fecha;
    private JSpinner horaInicio;
    private JSpinner horaFin;
    private JSpinner cantidadJugadores;
    private ComboOpciones comboModalidad;
    private JButton botonReservar;
    private JButton botonCancelar;
    private TablaDatos tablaReservas;

    public PanelReservar() {
        super("Reservar instalación", "Elige disciplina, instalación y horario. Debes estar inscrito en la disciplina.");
        comboDisciplina = combo("Disciplina");
        comboInstalacion = combo("Instalación");
        fecha = spinnerFecha("Fecha");
        cantidadJugadores = spinnerEntero("Jugadores", 1, 4, 2);
        horaInicio = spinnerHora("Hora de inicio", "10:00");
        horaFin = spinnerHora("Hora de fin", "11:00");
        comboModalidad = combo("Modalidad");
        botonReservar = boton("Reservar");
        tablaReservas = agregarTabla("Mis reservas");
    }

    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public ComboOpciones getComboInstalacion() { return comboInstalacion; }
    public JSpinner getFecha() { return fecha; }
    public JSpinner getHoraInicio() { return horaInicio; }
    public JSpinner getHoraFin() { return horaFin; }
    public JSpinner getCantidadJugadores() { return cantidadJugadores; }
    public ComboOpciones getComboModalidad() { return comboModalidad; }
    public JButton getBotonReservar() { return botonReservar; }
    public TablaDatos getTablaReservas() { return tablaReservas; }
}
