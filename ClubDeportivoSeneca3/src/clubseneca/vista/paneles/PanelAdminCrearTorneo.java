package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;

/** Vista: formulario de creacion de torneos internos (recreativos o competitivos, colectivos o individuales). */
public class PanelAdminCrearTorneo extends PanelFormulario {
    private JTextField campoNombre;
    private JSpinner fecha;
    private JSpinner cupos;
    private ComboOpciones comboClase;
    private ComboOpciones comboEquipoReferencia;
    private ComboOpciones comboDisciplina;
    private ComboOpciones comboNivel;
    private ComboOpciones comboModalidad;
    private ComboOpciones comboTipo;
    private JSpinner valorBono;
    private JSpinner tarifa;
    private JSpinner porcentajePremio;
    private JButton botonCrear;

    public PanelAdminCrearTorneo() {
        super("Crear torneo", "Torneos recreativos entregan bonos; los competitivos cobran inscripción y reparten un premio.");
        campoNombre = campoTexto("Nombre único");
        fecha = spinnerFecha("Fecha");
        cupos = spinnerEntero("Cupos totales", 2, 1000, 8);
        comboClase = combo("Clase");
        comboEquipoReferencia = combo("Equipo de referencia (colectivo)");
        comboDisciplina = combo("Disciplina (individual)");
        comboNivel = combo("Nivel (individual)");
        comboModalidad = combo("Modalidad (individual)");
        comboTipo = combo("Tipo");
        valorBono = spinnerDecimal("Valor del bono (recreativo)", 1, 100000000, 20000, 1000);
        tarifa = spinnerDecimal("Tarifa de inscripción (competitivo)", 1, 100000000, 30000, 1000);
        porcentajePremio = spinnerDecimal("% para el premio (competitivo)", 1, 100, 60, 5);
        botonCrear = boton("Crear torneo");
    }

    public JTextField getCampoNombre() { return campoNombre; }
    public JSpinner getFecha() { return fecha; }
    public JSpinner getCupos() { return cupos; }
    public ComboOpciones getComboClase() { return comboClase; }
    public ComboOpciones getComboEquipoReferencia() { return comboEquipoReferencia; }
    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public ComboOpciones getComboNivel() { return comboNivel; }
    public ComboOpciones getComboModalidad() { return comboModalidad; }
    public ComboOpciones getComboTipo() { return comboTipo; }
    public JSpinner getValorBono() { return valorBono; }
    public JSpinner getTarifa() { return tarifa; }
    public JSpinner getPorcentajePremio() { return porcentajePremio; }
    public JButton getBotonCrear() { return botonCrear; }
}
