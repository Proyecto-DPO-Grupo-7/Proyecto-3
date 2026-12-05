package clubseneca.vista.paneles;

import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: ranking ELO del socio y clasificacion general de cada disciplina individual. */
public class PanelRanking extends PanelFormulario {
    private TablaDatos tablaMiRanking;
    private ComboOpciones comboDisciplina;
    private TablaDatos tablaClasificacion;

    public PanelRanking() {
        super("Ranking", "Tu puntaje ELO en cada disciplina y la clasificación general.");
        tablaMiRanking = agregarTabla("Mi ranking");
        comboDisciplina = combo("Ver clasificación de");
        tablaClasificacion = agregarTabla("Clasificación");
    }

    public TablaDatos getTablaMiRanking() { return tablaMiRanking; }
    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public TablaDatos getTablaClasificacion() { return tablaClasificacion; }
}
