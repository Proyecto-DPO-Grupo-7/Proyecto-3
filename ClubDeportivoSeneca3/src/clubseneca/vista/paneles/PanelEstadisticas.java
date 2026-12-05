package clubseneca.vista.paneles;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import clubseneca.vista.componentes.EstiloGUI;

/**
 * Vista contenedora de las graficas del sistema. Segun el perfil se muestran
 * todas (administrador) o solo las de resultados, desempeno y evolucion.
 */
public class PanelEstadisticas extends JPanel {
    private PanelGraficaResultados resultados;
    private PanelGraficaDesempeno desempeno;
    private PanelGraficaIngresos ingresos;
    private PanelGraficaEvolucion evolucion;
    private PanelGraficaComplementaria complementaria;

    public PanelEstadisticas(String titulo, String descripcion, boolean conIngresos, boolean conComplementaria) {
        setLayout(new BorderLayout(0, 10));
        setBackground(EstiloGUI.FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 4));
        encabezado.setBackground(EstiloGUI.FONDO);
        encabezado.add(EstiloGUI.titulo(titulo));
        encabezado.add(EstiloGUI.descripcion(descripcion));
        add(encabezado, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        resultados = new PanelGraficaResultados();
        desempeno = new PanelGraficaDesempeno();
        evolucion = new PanelGraficaEvolucion();
        pestanas.addTab("Resultados (pastel)", resultados);
        pestanas.addTab("Desempeño (barras)", desempeno);
        if (conIngresos) {
            ingresos = new PanelGraficaIngresos();
            pestanas.addTab("Ingresos (barras)", ingresos);
        }
        pestanas.addTab("Evolución (líneas)", evolucion);
        if (conComplementaria) {
            complementaria = new PanelGraficaComplementaria();
            pestanas.addTab("Uso y cobertura (complementaria)", complementaria);
        }
        add(pestanas, BorderLayout.CENTER);
    }

    public PanelGraficaResultados getResultados() { return resultados; }
    public PanelGraficaDesempeno getDesempeno() { return desempeno; }
    public PanelGraficaIngresos getIngresos() { return ingresos; }
    public PanelGraficaEvolucion getEvolucion() { return evolucion; }
    public PanelGraficaComplementaria getComplementaria() { return complementaria; }
}
