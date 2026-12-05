package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JSpinner;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.Opcion;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: programacion de sesiones de entrenamiento (de equipo o de disciplina individual) por un entrenador. */
public class PanelEntrenamientos extends PanelFormulario {
    private ComboOpciones comboTipo;
    private ComboOpciones comboEquipo;
    private ComboOpciones comboDisciplina;
    private ComboOpciones comboInstalacion;
    private JSpinner fecha;
    private JSpinner hora;
    private JSpinner duracion;
    private JList<Opcion> listaConvocados;
    private JButton botonProgramar;
    private TablaDatos tablaSesiones;

    public PanelEntrenamientos() {
        super("Entrenamientos", "Programa sesiones y convoca a los socios que participarán.");
        comboTipo = combo("Tipo de sesión");
        comboEquipo = combo("Equipo");
        comboDisciplina = combo("Disciplina (para la instalación)");
        comboInstalacion = combo("Instalación");
        fecha = spinnerFecha("Fecha");
        hora = spinnerHora("Hora", "16:00");
        duracion = spinnerEntero("Duración (min)", 1, 600, 90);
        listaConvocados = listaOpciones("Socios a convocar (Ctrl para varios)", 4);
        botonProgramar = boton("Programar sesión");
        tablaSesiones = agregarTabla("Mis sesiones");
    }

    public ComboOpciones getComboTipo() { return comboTipo; }
    public ComboOpciones getComboEquipo() { return comboEquipo; }
    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public ComboOpciones getComboInstalacion() { return comboInstalacion; }
    public JSpinner getFecha() { return fecha; }
    public JSpinner getHora() { return hora; }
    public JSpinner getDuracion() { return duracion; }
    public JList<Opcion> getListaConvocados() { return listaConvocados; }
    public JButton getBotonProgramar() { return botonProgramar; }
    public TablaDatos getTablaSesiones() { return tablaSesiones; }
}
