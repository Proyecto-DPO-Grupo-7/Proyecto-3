package clubseneca.vista.paneles;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.graficas.GraficaBarras;

/**
 * Vista de la grafica complementaria: uso de instalaciones (reservas + entrenamientos)
 * y cobertura de personal por dia frente a los minimos exigidos por el club.
 */
public class PanelGraficaComplementaria extends JPanel {
    private ComboOpciones comboVista;
    private ComboOpciones comboDisciplina;
    private ComboOpciones comboPeriodo;
    private JButton botonActualizar;
    private GraficaBarras grafica;

    public PanelGraficaComplementaria() {
        setLayout(new BorderLayout(0, 10));
        setBackground(EstiloGUI.FONDO);
        BarraFiltros filtros = new BarraFiltros();
        comboVista = filtros.combo("Análisis");
        comboDisciplina = filtros.combo("Disciplina");
        comboPeriodo = filtros.combo("Periodo");
        botonActualizar = filtros.boton("Actualizar");
        grafica = new GraficaBarras();
        add(filtros, BorderLayout.NORTH);
        add(grafica, BorderLayout.CENTER);
    }

    public ComboOpciones getComboVista() { return comboVista; }
    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public ComboOpciones getComboPeriodo() { return comboPeriodo; }
    public JButton getBotonActualizar() { return botonActualizar; }
    public GraficaBarras getGrafica() { return grafica; }
}
