package clubseneca.vista.paneles;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: gestion del ciclo de vida de un torneo (inscripciones, inicio, encuentros, marcadores, posiciones y cierre). */
public class PanelAdminGestionTorneo extends PanelFormulario {
    private ComboOpciones comboEquipo;
    private JTextField campoIdentificador;
    private ComboOpciones comboParticipante1;
    private ComboOpciones comboParticipante2;
    private JSpinner fechaEncuentro;
    private JSpinner marcador1;
    private JSpinner marcador2;
    private JSpinner posicion;
    private JButton botonDestacar;
    private JButton botonInscribirEquipo;
    private JButton botonInscribirInvitado;
    private JButton botonRetirar;
    private JButton botonLiberar;
    private JButton botonIniciar;
    private JButton botonEncuentro;
    private JButton botonMarcador;
    private JButton botonPosicion;
    private JButton botonFinalizar;
    private TablaDatos tablaTorneos;
    private TablaDatos tablaEncuentros;
    private JTextArea areaDetalle;

    public PanelAdminGestionTorneo() {
        super("Gestionar torneos", "Selecciona un torneo en la tabla y aplica las acciones según su estado.");
        comboEquipo = combo("Equipo del club");
        campoIdentificador = campoTexto("Identificador (vacío = participante 1) o, para invitados, Nombre: login1, login2");
        comboParticipante1 = combo("Participante 1");
        comboParticipante2 = combo("Participante 2");
        fechaEncuentro = spinnerFecha("Fecha del encuentro");
        posicion = spinnerEntero("Posición", 1, 1000, 1);
        marcador1 = spinnerEntero("Marcador participante 1", 0, 10000, 0);
        marcador2 = spinnerEntero("Marcador participante 2", 0, 10000, 0);
        botonDestacar = botonSecundario("Registrar destacado");
        botonInscribirEquipo = botonSecundario("Inscribir equipo");
        botonInscribirInvitado = botonSecundario("Inscribir equipo invitado");
        botonRetirar = botonSecundario("Retirar inscripción");
        botonLiberar = botonSecundario("Liberar preferenciales");
        botonIniciar = boton("Iniciar torneo");
        botonEncuentro = boton("Programar encuentro");
        botonMarcador = boton("Registrar marcador");
        botonPosicion = botonSecundario("Registrar posición");
        botonFinalizar = boton("Finalizar y premiar");
        tablaTorneos = agregarTabla("Torneos");
        tablaEncuentros = agregarTabla("Encuentros del torneo seleccionado");
        areaDetalle = new JTextArea(5, 40);
        areaDetalle.setEditable(false);
        areaDetalle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaDetalle.setBackground(Color.WHITE);
        JScrollPane desplazamiento = new JScrollPane(areaDetalle);
        desplazamiento.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(EstiloGUI.BORDE), "Detalle"));
        agregarContenido(desplazamiento);
    }

    public ComboOpciones getComboEquipo() { return comboEquipo; }
    public JTextField getCampoIdentificador() { return campoIdentificador; }
    public ComboOpciones getComboParticipante1() { return comboParticipante1; }
    public ComboOpciones getComboParticipante2() { return comboParticipante2; }
    public JSpinner getFechaEncuentro() { return fechaEncuentro; }
    public JSpinner getMarcador1() { return marcador1; }
    public JSpinner getMarcador2() { return marcador2; }
    public JSpinner getPosicion() { return posicion; }
    public JButton getBotonDestacar() { return botonDestacar; }
    public JButton getBotonInscribirEquipo() { return botonInscribirEquipo; }
    public JButton getBotonInscribirInvitado() { return botonInscribirInvitado; }
    public JButton getBotonRetirar() { return botonRetirar; }
    public JButton getBotonLiberar() { return botonLiberar; }
    public JButton getBotonIniciar() { return botonIniciar; }
    public JButton getBotonEncuentro() { return botonEncuentro; }
    public JButton getBotonMarcador() { return botonMarcador; }
    public JButton getBotonPosicion() { return botonPosicion; }
    public JButton getBotonFinalizar() { return botonFinalizar; }
    public TablaDatos getTablaTorneos() { return tablaTorneos; }
    public TablaDatos getTablaEncuentros() { return tablaEncuentros; }
    public JTextArea getAreaDetalle() { return areaDetalle; }
}
