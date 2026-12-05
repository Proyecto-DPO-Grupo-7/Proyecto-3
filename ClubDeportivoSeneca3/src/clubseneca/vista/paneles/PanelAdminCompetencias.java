package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: registro de competencias externas, inscripcion de equipos y partidos de competencia. */
public class PanelAdminCompetencias extends PanelFormulario {
    private ComboOpciones comboEquipo;
    private JTextField campoNombre;
    private JTextField campoOrganizador;
    private JSpinner anio;
    private JTextField campoFormato;
    private JTextField campoGrupo;
    private JButton botonRegistrar;
    private ComboOpciones comboCompetencia;
    private ComboOpciones comboInscripcion;
    private JTextField campoRival;
    private JTextField campoEscenario;
    private JTextField campoFase;
    private JSpinner fecha;
    private JSpinner marcadorPropio;
    private JSpinner marcadorRival;
    private JButton botonPartido;
    private TablaDatos tablaCompetencias;

    public PanelAdminCompetencias() {
        super("Competencias externas", "Registra la competencia, inscribe al equipo y luego registra sus partidos.");
        comboEquipo = combo("Equipo participante");
        campoNombre = campoTexto("Nombre de la competencia");
        campoOrganizador = campoTexto("Organizador");
        anio = spinnerEntero("Año", 2020, 2100, 2026);
        campoFormato = campoTexto("Formato de juego");
        campoGrupo = campoTexto("Grupo (para inscribir)");
        botonRegistrar = boton("Registrar e inscribir equipo");
        comboCompetencia = combo("Competencia");
        comboInscripcion = combo("Equipo inscrito");
        campoRival = campoTexto("Institución rival");
        campoEscenario = campoTexto("Escenario");
        campoFase = campoTexto("Fase");
        fecha = spinnerFecha("Fecha del partido");
        marcadorPropio = spinnerEntero("Marcador propio", 0, 10000, 0);
        marcadorRival = spinnerEntero("Marcador rival", 0, 10000, 0);
        botonPartido = boton("Registrar partido");
        tablaCompetencias = agregarTabla("Competencias y partidos");
    }

    public ComboOpciones getComboEquipo() { return comboEquipo; }
    public JTextField getCampoNombre() { return campoNombre; }
    public JTextField getCampoOrganizador() { return campoOrganizador; }
    public JSpinner getAnio() { return anio; }
    public JTextField getCampoFormato() { return campoFormato; }
    public JTextField getCampoGrupo() { return campoGrupo; }
    public JButton getBotonRegistrar() { return botonRegistrar; }
    public ComboOpciones getComboCompetencia() { return comboCompetencia; }
    public ComboOpciones getComboInscripcion() { return comboInscripcion; }
    public JTextField getCampoRival() { return campoRival; }
    public JTextField getCampoEscenario() { return campoEscenario; }
    public JTextField getCampoFase() { return campoFase; }
    public JSpinner getFecha() { return fecha; }
    public JSpinner getMarcadorPropio() { return marcadorPropio; }
    public JSpinner getMarcadorRival() { return marcadorRival; }
    public JButton getBotonPartido() { return botonPartido; }
    public TablaDatos getTablaCompetencias() { return tablaCompetencias; }
}
