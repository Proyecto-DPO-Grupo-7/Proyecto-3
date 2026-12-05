package clubseneca.vista.paneles;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.graficas.GraficaBarras;

/** Vista: barras de ingresos (sin impuestos) de tienda, cafeteria y mensualidades en un rango de 5 dias. */
public class PanelGraficaIngresos extends JPanel {
    private JSpinner fechaInicio;
    private ComboOpciones comboVista;
    private JButton botonActualizar;
    private GraficaBarras grafica;

    public PanelGraficaIngresos() {
        setLayout(new BorderLayout(0, 10));
        setBackground(EstiloGUI.FONDO);
        BarraFiltros filtros = new BarraFiltros();
        fechaInicio = filtros.fecha("Primer día");
        comboVista = filtros.combo("Ver");
        botonActualizar = filtros.boton("Actualizar");
        filtros.nota("Se muestran 5 días consecutivos a partir de la fecha elegida.");
        grafica = new GraficaBarras();
        grafica.setFormatoMoneda(true);
        add(filtros, BorderLayout.NORTH);
        add(grafica, BorderLayout.CENTER);
    }

    public JSpinner getFechaInicio() { return fechaInicio; }
    public ComboOpciones getComboVista() { return comboVista; }
    public JButton getBotonActualizar() { return botonActualizar; }
    public GraficaBarras getGrafica() { return grafica; }
}
