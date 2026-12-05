package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.componentes.PanelFormulario;

/** Vista: consulta del permiso de acceso a una instalacion si el socio lleva una bebida caliente. */
public class PanelAcceso extends PanelFormulario {
    private ComboOpciones comboDisciplina;
    private ComboOpciones comboInstalacion;
    private JCheckBox bebidaCaliente;
    private JButton botonConsultar;
    private JLabel etiquetaResultado;

    public PanelAcceso() {
        super("Permiso de acceso", "Verifica si puedes entrar a una instalación llevando una bebida caliente.");
        comboDisciplina = combo("Disciplina");
        comboInstalacion = combo("Instalación");
        bebidaCaliente = check("Bebida", "Llevo una bebida caliente");
        botonConsultar = boton("Consultar acceso");
        etiquetaResultado = new JLabel(" ");
        etiquetaResultado.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 22));
        etiquetaResultado.setForeground(EstiloGUI.AZUL);
        agregarInfo(etiquetaResultado);
    }

    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public ComboOpciones getComboInstalacion() { return comboInstalacion; }
    public JCheckBox getBebidaCaliente() { return bebidaCaliente; }
    public JButton getBotonConsultar() { return botonConsultar; }
    public JLabel getEtiquetaResultado() { return etiquetaResultado; }
}
