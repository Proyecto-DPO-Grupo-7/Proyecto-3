package clubseneca.vista.graficas;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Diagrama de pastel (tipo dona) con leyenda lateral. Cada porcion muestra su
 * valor y porcentaje al pasar el mouse.
 */
public class GraficaPastel extends GraficaBase {

    private List<String> etiquetas = new ArrayList<>();
    private List<Double> valores = new ArrayList<>();
    private List<Color> colores = new ArrayList<>();
    private String etiquetaCentro = "total";

    public GraficaPastel() {
        super();
    }

    public void setDatos(List<String> etiquetas, List<Double> valores, List<Color> colores, String etiquetaCentro) {
        this.etiquetas = new ArrayList<>(etiquetas);
        this.valores = new ArrayList<>(valores);
        this.colores = new ArrayList<>(colores);
        this.etiquetaCentro = etiquetaCentro;
        repaint();
    }

    public void limpiar() {
        etiquetas = new ArrayList<>();
        valores = new ArrayList<>();
        colores = new ArrayList<>();
        repaint();
    }

    private double total() {
        double suma = 0;
        for (Double valor : valores) {
            suma += valor;
        }
        return suma;
    }

    @Override
    protected boolean hayDatos() {
        return total() > 0;
    }

    @Override
    protected void dibujar(Graphics2D g2, Rectangle area) {
        double total = total();
        int anchoLeyenda = Math.min(240, area.width / 2);
        int diametro = Math.min(area.width - anchoLeyenda - 20, area.height - 10);
        if (diametro < 60) {
            diametro = 60;
        }
        int x = area.x + 10;
        int y = area.y + (area.height - diametro) / 2;

        Ellipse2D hueco = new Ellipse2D.Double(x + diametro * 0.21, y + diametro * 0.21, diametro * 0.58, diametro * 0.58);
        double angulo = 90;
        for (int i = 0; i < valores.size(); i++) {
            double valor = valores.get(i);
            if (valor <= 0) {
                continue;
            }
            double extension = -360.0 * valor / total;
            Arc2D arco = new Arc2D.Double(x, y, diametro, diametro, angulo, extension, Arc2D.PIE);
            Area porcion = new Area(arco);
            porcion.subtract(new Area(hueco));
            g2.setColor(colores.get(i));
            g2.fill(porcion);
            g2.setColor(Color.WHITE);
            g2.setStroke(trazo(2f));
            g2.draw(porcion);
            double porcentaje = 100.0 * valor / total;
            agregarZona(porcion, "<html><b>" + etiquetas.get(i) + "</b><br>" + formatear(valor) + " (" + formatear(porcentaje) + " %)</html>");
            angulo += extension;
        }

        g2.setColor(TINTA);
        g2.setFont(new Font("Arial", Font.BOLD, 26));
        FontMetrics grande = g2.getFontMetrics();
        String textoTotal = formatear(total);
        int centroX = x + diametro / 2;
        int centroY = y + diametro / 2;
        g2.drawString(textoTotal, centroX - grande.stringWidth(textoTotal) / 2, centroY + 4);
        g2.setColor(TINTA_SUAVE);
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        FontMetrics pequena = g2.getFontMetrics();
        g2.drawString(etiquetaCentro, centroX - pequena.stringWidth(etiquetaCentro) / 2, centroY + 22);

        int xLeyenda = x + diametro + 40;
        int yLeyenda = area.y + Math.max(20, (area.height - valores.size() * 34) / 2);
        for (int i = 0; i < etiquetas.size(); i++) {
            g2.setColor(colores.get(i));
            g2.fillRoundRect(xLeyenda, yLeyenda - 12, 14, 14, 4, 4);
            g2.setColor(TINTA);
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.drawString(etiquetas.get(i), xLeyenda + 22, yLeyenda);
            g2.setColor(TINTA_SUAVE);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            double porcentaje = 100.0 * valores.get(i) / total;
            g2.drawString(formatear(valores.get(i)) + "  ·  " + formatear(porcentaje) + " %", xLeyenda + 22, yLeyenda + 16);
            yLeyenda += 38;
        }
    }
}
