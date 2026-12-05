package clubseneca.vista.paneles;

import javax.swing.JButton;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: inscripcion del socio en disciplinas individuales y consulta de sus inscripciones. */
public class PanelDisciplinas extends PanelFormulario {
    private ComboOpciones comboDisciplina;
    private ComboOpciones comboNivel;
    private JButton botonInscribir;
    private TablaDatos tablaMisInscripciones;
    private TablaDatos tablaDisciplinas;

    public PanelDisciplinas() {
        super("Disciplinas", "Inscríbete en tenis, pádel o tenis de mesa y consulta tu nivel y ranking.");
        comboDisciplina = combo("Disciplina");
        comboNivel = combo("Nivel");
        botonInscribir = boton("Inscribirme");
        tablaMisInscripciones = agregarTabla("Mis inscripciones");
        tablaDisciplinas = agregarTabla("Disciplinas del club");
    }

    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public ComboOpciones getComboNivel() { return comboNivel; }
    public JButton getBotonInscribir() { return botonInscribir; }
    public TablaDatos getTablaMisInscripciones() { return tablaMisInscripciones; }
    public TablaDatos getTablaDisciplinas() { return tablaDisciplinas; }
}
