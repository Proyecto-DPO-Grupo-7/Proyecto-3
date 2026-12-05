package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: creacion de disciplinas individuales y de sus instalaciones. */
public class PanelAdminDisciplinas extends PanelFormulario {
    private JTextField campoDisciplina;
    private JSpinner maxSimultaneas;
    private JButton botonCrearDisciplina;
    private ComboOpciones comboDisciplina;
    private JTextField campoInstalacion;
    private JSpinner capacidad;
    private JCheckBox techada;
    private JButton botonCrearInstalacion;
    private TablaDatos tablaInstalaciones;

    public PanelAdminDisciplinas() {
        super("Disciplinas e instalaciones", "Crea disciplinas (tenis, pádel, tenis de mesa) y agrega instalaciones a cada una.");
        campoDisciplina = campoTexto("Nueva disciplina");
        maxSimultaneas = spinnerEntero("Máx. instalaciones simultáneas", 1, 50, 2);
        botonCrearDisciplina = boton("Crear disciplina");
        comboDisciplina = combo("Disciplina existente");
        campoInstalacion = campoTexto("Nombre de instalación");
        capacidad = spinnerEntero("Capacidad", 1, 20, 4);
        techada = check("Cubierta", "Instalación techada");
        botonCrearInstalacion = boton("Crear instalación");
        tablaInstalaciones = agregarTabla("Instalaciones por disciplina");
    }

    public JTextField getCampoDisciplina() { return campoDisciplina; }
    public JSpinner getMaxSimultaneas() { return maxSimultaneas; }
    public JButton getBotonCrearDisciplina() { return botonCrearDisciplina; }
    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public JTextField getCampoInstalacion() { return campoInstalacion; }
    public JSpinner getCapacidad() { return capacidad; }
    public JCheckBox getTechada() { return techada; }
    public JButton getBotonCrearInstalacion() { return botonCrearInstalacion; }
    public TablaDatos getTablaInstalaciones() { return tablaInstalaciones; }
}
