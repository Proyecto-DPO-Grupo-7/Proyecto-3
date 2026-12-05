package clubseneca.vista.paneles;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.graficas.GraficaBarras;

/** Vista: barras que comparan una estadistica de desempeno entre los jugadores de un equipo. */
public class PanelGraficaDesempeno extends JPanel {
    private ComboOpciones comboEquipo;
    private ComboOpciones comboEstadistica;
    private ComboOpciones comboTipo;
    private ComboOpciones comboPeriodo;
    private JButton botonActualizar;
    private GraficaBarras grafica;

    public PanelGraficaDesempeno() {
        setLayout(new BorderLayout(0, 10));
        setBackground(EstiloGUI.FONDO);
        BarraFiltros filtros = new BarraFiltros();
        comboEquipo = filtros.combo("Equipo");
        comboEstadistica = filtros.combo("Estadística");
        comboTipo = filtros.combo("Competencia");
        comboPeriodo = filtros.combo("Periodo");
        botonActualizar = filtros.boton("Actualizar");
        grafica = new GraficaBarras();
        add(filtros, BorderLayout.NORTH);
        add(grafica, BorderLayout.CENTER);
    }

    public ComboOpciones getComboEquipo() { return comboEquipo; }
    public ComboOpciones getComboEstadistica() { return comboEstadistica; }
    public ComboOpciones getComboTipo() { return comboTipo; }
    public ComboOpciones getComboPeriodo() { return comboPeriodo; }
    public JButton getBotonActualizar() { return botonActualizar; }
    public GraficaBarras getGrafica() { return grafica; }
}
