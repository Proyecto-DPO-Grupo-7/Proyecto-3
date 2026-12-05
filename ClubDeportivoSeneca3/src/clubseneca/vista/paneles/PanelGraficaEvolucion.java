package clubseneca.vista.paneles;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.graficas.GraficaLineas;

/** Vista: lineas con la evolucion del ranking ELO de un jugador o de la asistencia semanal de un equipo. */
public class PanelGraficaEvolucion extends JPanel {
    private ComboOpciones comboMetrica;
    private ComboOpciones comboDisciplina;
    private ComboOpciones comboJugador;
    private ComboOpciones comboComparar;
    private ComboOpciones comboEquipo;
    private ComboOpciones comboGranularidad;
    private JButton botonActualizar;
    private GraficaLineas grafica;

    public PanelGraficaEvolucion() {
        setLayout(new BorderLayout(0, 10));
        setBackground(EstiloGUI.FONDO);
        BarraFiltros filtros = new BarraFiltros();
        comboMetrica = filtros.combo("Métrica");
        comboDisciplina = filtros.combo("Disciplina");
        comboJugador = filtros.combo("Jugador");
        comboComparar = filtros.combo("Comparar con");
        comboEquipo = filtros.combo("Equipo");
        comboGranularidad = filtros.combo("Agrupar");
        botonActualizar = filtros.boton("Actualizar");
        grafica = new GraficaLineas();
        add(filtros, BorderLayout.NORTH);
        add(grafica, BorderLayout.CENTER);
    }

    public ComboOpciones getComboMetrica() { return comboMetrica; }
    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public ComboOpciones getComboJugador() { return comboJugador; }
    public ComboOpciones getComboComparar() { return comboComparar; }
    public ComboOpciones getComboEquipo() { return comboEquipo; }
    public ComboOpciones getComboGranularidad() { return comboGranularidad; }
    public JButton getBotonActualizar() { return botonActualizar; }
    public GraficaLineas getGrafica() { return grafica; }
}
