package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: evaluacion (nota de 1 a 5 y comentario) de los socios que asistieron a una sesion. */
public class PanelEvaluacion extends PanelFormulario {
    private ComboOpciones comboSesion;
    private ComboOpciones comboAsistencia;
    private JSpinner nota;
    private JTextField comentario;
    private JButton botonEvaluar;
    private TablaDatos tablaEvaluaciones;

    public PanelEvaluacion() {
        super("Evaluar asistencia", "Califica el desempeño de quienes asistieron (no se evalúa a quien faltó).");
        comboSesion = combo("Sesión");
        comboAsistencia = combo("Socio");
        nota = spinnerEntero("Nota (1 a 5)", 1, 5, 3);
        comentario = campoTexto("Comentario");
        botonEvaluar = boton("Registrar evaluación");
        tablaEvaluaciones = agregarTabla("Asistencias y evaluaciones de la sesión");
    }

    public ComboOpciones getComboSesion() { return comboSesion; }
    public ComboOpciones getComboAsistencia() { return comboAsistencia; }
    public JSpinner getNota() { return nota; }
    public JTextField getComentario() { return comentario; }
    public JButton getBotonEvaluar() { return botonEvaluar; }
    public TablaDatos getTablaEvaluaciones() { return tablaEvaluaciones; }
}
