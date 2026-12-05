package clubseneca.vista.paneles;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.graficas.GraficaPastel;

/** Vista: pastel con victorias / derrotas / empates de un equipo o de un jugador de disciplina individual. */
public class PanelGraficaResultados extends JPanel {
    private ComboOpciones comboAnalizar;
    private ComboOpciones comboEquipo;
    private ComboOpciones comboJugador;
    private ComboOpciones comboDisciplina;
    private ComboOpciones comboTipo;
    private ComboOpciones comboPeriodo;
    private JButton botonActualizar;
    private GraficaPastel grafica;

    public PanelGraficaResultados() {
        setLayout(new BorderLayout(0, 10));
        setBackground(EstiloGUI.FONDO);
        BarraFiltros filtros = new BarraFiltros();
        comboAnalizar = filtros.combo("Analizar");
        comboEquipo = filtros.combo("Equipo");
        comboJugador = filtros.combo("Jugador");
        comboDisciplina = filtros.combo("Disciplina");
        comboTipo = filtros.combo("Competencia");
        comboPeriodo = filtros.combo("Periodo");
        botonActualizar = filtros.boton("Actualizar");
        grafica = new GraficaPastel();
        add(filtros, BorderLayout.NORTH);
        add(grafica, BorderLayout.CENTER);
    }

    public ComboOpciones getComboAnalizar() { return comboAnalizar; }
    public ComboOpciones getComboEquipo() { return comboEquipo; }
    public ComboOpciones getComboJugador() { return comboJugador; }
    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public ComboOpciones getComboTipo() { return comboTipo; }
    public ComboOpciones getComboPeriodo() { return comboPeriodo; }
    public JButton getBotonActualizar() { return botonActualizar; }
    public GraficaPastel getGrafica() { return grafica; }
}
