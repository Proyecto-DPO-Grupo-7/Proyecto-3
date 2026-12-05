package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: programacion de partidos de practica entre dos participantes inscritos en una disciplina. */
public class PanelPracticas extends PanelFormulario {
    private ComboOpciones comboDisciplina;
    private ComboOpciones comboRival;
    private JSpinner fecha;
    private JButton botonProgramar;
    private TablaDatos tablaPartidos;

    public PanelPracticas() {
        super("Partidos de práctica", "Programa un partido con otro participante inscrito en la misma disciplina y de nivel compatible.");
        comboDisciplina = combo("Disciplina");
        comboRival = combo("Otro participante");
        fecha = spinnerFecha("Fecha");
        botonProgramar = boton("Programar partido");
        tablaPartidos = agregarTabla("Mis partidos de práctica");
    }

    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public ComboOpciones getComboRival() { return comboRival; }
    public JSpinner getFecha() { return fecha; }
    public JButton getBotonProgramar() { return botonProgramar; }
    public TablaDatos getTablaPartidos() { return tablaPartidos; }
}
