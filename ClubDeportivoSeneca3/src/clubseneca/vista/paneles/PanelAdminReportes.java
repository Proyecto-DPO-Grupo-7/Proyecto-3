package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.EstiloGUI;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: reportes tabulares (ventas por rubro, reservas, partidos, entrenamientos y rankings). */
public class PanelAdminReportes extends PanelFormulario {
    private ComboOpciones comboReporte;
    private ComboOpciones comboRubro;
    private JSpinner desde;
    private JSpinner hasta;
    private JButton botonGenerar;
    private JLabel etiquetaTotal;
    private TablaDatos tablaReporte;

    public PanelAdminReportes() {
        super("Reportes y registros", "Consulta ventas por rubro y periodo, reservas, partidos, entrenamientos y rankings.");
        comboReporte = combo("Reporte");
        comboRubro = combo("Rubro (ventas)");
        desde = spinnerFecha("Desde");
        hasta = spinnerFecha("Hasta");
        botonGenerar = boton("Generar reporte");
        etiquetaTotal = new JLabel(" ");
        etiquetaTotal.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
        etiquetaTotal.setForeground(EstiloGUI.AZUL);
        agregarInfo(etiquetaTotal);
        tablaReporte = agregarTabla("Resultado");
    }

    public ComboOpciones getComboReporte() { return comboReporte; }
    public ComboOpciones getComboRubro() { return comboRubro; }
    public JSpinner getDesde() { return desde; }
    public JSpinner getHasta() { return hasta; }
    public JButton getBotonGenerar() { return botonGenerar; }
    public JLabel getEtiquetaTotal() { return etiquetaTotal; }
    public TablaDatos getTablaReporte() { return tablaReporte; }
}
