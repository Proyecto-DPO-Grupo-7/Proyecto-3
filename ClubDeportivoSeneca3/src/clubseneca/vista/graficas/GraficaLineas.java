package clubseneca.vista.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Diagrama de lineas con una o varias series sobre un eje X categorico (fechas o
 * semanas). Los valores NaN generan huecos en la linea (semanas sin datos).
 */
public class GraficaLineas extends GraficaBase {

    private List<String> categorias = new ArrayList<>();
    private List<String> series = new ArrayList<>();
    private double[][] valores = new double[0][0];
    private String[][] detalles = new String[0][0];
    private String ejeY = "";
    private boolean rangoFijo = false;
    private double rangoMinimo = 0;
    private double rangoMaximo = 100;

    public GraficaLineas() {
        super();
    }

    /** valores[serie][categoria]; detalles puede ser null. */
    public void setDatos(List<String> categorias, List<String> series, double[][] valores, String[][] detalles, String ejeY) {
        this.categorias = new ArrayList<>(categorias);
        this.series = new ArrayList<>(series);
        this.valores = valores;
        this.detalles = detalles;
        this.ejeY = ejeY == null ? "" : ejeY;
        repaint();
    }

    public void setRangoFijo(boolean fijo, double minimo, double maximo) {
        this.rangoFijo = fijo;
        this.rangoMinimo = minimo;
        this.rangoMaximo = maximo;
    }

    public void limpiar() {
        categorias = new ArrayList<>();
        series = new ArrayList<>();
        valores = new double[0][0];
        detalles = new String[0][0];
        repaint();
    }

    @Override
    protected boolean hayDatos() {
        if (categorias.isEmpty() || series.isEmpty()) {
            return false;
        }
        for (double[] fila : valores) {
            for (double valor : fila) {
                if (!Double.isNaN(valor)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected void dibujar(Graphics2D g2, Rectangle area) {
        int cantidadCategorias = categorias.size();
        int cantidadSeries = series.size();

        double minimo = Double.MAX_VALUE;
        double maximo = -Double.MAX_VALUE;
        for (double[] fila : valores) {
            for (double valor : fila) {
                if (!Double.isNaN(valor)) {
                    minimo = Math.min(minimo, valor);
                    maximo = Math.max(maximo, valor);
                }
            }
        }
        double[] escala;
        if (rangoFijo) {
            escala = escala(rangoMinimo, rangoMaximo, 5);
        } else {
            double holgura = Math.max(10, (maximo - minimo) * 0.2);
            escala = escala(minimo - holgura, maximo + holgura, 5);
        }

        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        FontMetrics medidas = g2.getFontMetrics();
        int anchoEtiquetaY = 0;
        for (double v = escala[0]; v <= escala[1] + escala[2] / 2; v += escala[2]) {
            anchoEtiquetaY = Math.max(anchoEtiquetaY, medidas.stringWidth(formatear(v)));
        }
        int margenIzquierdo = anchoEtiquetaY + (ejeY.isEmpty() ? 14 : 34);
        int margenLeyenda = cantidadSeries > 1 ? 26 : 0;
        int px = area.x + margenIzquierdo;
        int py = area.y + margenLeyenda + 8;
        int pw = area.width - margenIzquierdo - 14;

        double anchoRanura = (double) pw / cantidadCategorias;
        int maxAnchoEtiqueta = 0;
        for (String categoria : categorias) {
            maxAnchoEtiqueta = Math.max(maxAnchoEtiqueta, medidas.stringWidth(categoria));
        }
        boolean rotar = maxAnchoEtiqueta > anchoRanura - 6;
        int margenInferior = rotar ? 46 : 30;
        int ph = area.y + area.height - margenInferior - py;
        if (ph < 40) {
            ph = 40;
        }

        if (cantidadSeries > 1) {
            dibujarLeyenda(g2, series, area.x + area.width, area.y + 12);
        }

        for (double v = escala[0]; v <= escala[1] + escala[2] / 2; v += escala[2]) {
            int y = py + ph - (int) Math.round((v - escala[0]) / (escala[1] - escala[0]) * ph);
            g2.setColor(REJILLA);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(px, y, px + pw, y);
            g2.setColor(TINTA_SUAVE);
            String texto = formatear(v);
            g2.drawString(texto, px - 6 - medidas.stringWidth(texto), y + 4);
        }
        if (!ejeY.isEmpty()) {
            AffineTransform original = g2.getTransform();
            g2.setColor(TINTA_SUAVE);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.rotate(-Math.PI / 2, area.x + 10, py + ph / 2.0);
            g2.drawString(ejeY, area.x + 10 - g2.getFontMetrics().stringWidth(ejeY) / 2, py + ph / 2 + 4);
            g2.setTransform(original);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
        }
        g2.setColor(TINTA_SUAVE);
        g2.drawLine(px, py + ph, px + pw, py + ph);

        // etiquetas X (se omiten algunas si hay demasiadas)
        g2.setColor(TINTA);
        int salto = 1;
        while (salto * anchoRanura < (rotar ? 16 : maxAnchoEtiqueta + 8)) {
            salto++;
        }
        for (int c = 0; c < cantidadCategorias; c += salto) {
            double x = px + c * anchoRanura + anchoRanura / 2;
            String texto = categorias.get(c);
            if (!rotar) {
                g2.drawString(texto, (int) (x - medidas.stringWidth(texto) / 2.0), py + ph + 18);
            } else {
                AffineTransform original = g2.getTransform();
                g2.rotate(-Math.PI / 4, x, py + ph + 10);
                g2.drawString(texto, (int) (x - medidas.stringWidth(texto)), py + ph + 14);
                g2.setTransform(original);
            }
        }

        // lineas y puntos
        for (int s = 0; s < cantidadSeries; s++) {
            Color color = PALETA[s % PALETA.length];
            double xAnterior = 0;
            double yAnterior = 0;
            boolean hayAnterior = false;
            for (int c = 0; c < cantidadCategorias; c++) {
                double valor = valores[s][c];
                if (Double.isNaN(valor)) {
                    hayAnterior = false;
                    continue;
                }
                double x = px + c * anchoRanura + anchoRanura / 2;
                double y = py + ph - (valor - escala[0]) / (escala[1] - escala[0]) * ph;
                if (hayAnterior) {
                    g2.setColor(color);
                    g2.setStroke(trazo(2.6f));
                    g2.drawLine((int) xAnterior, (int) yAnterior, (int) x, (int) y);
                }
                xAnterior = x;
                yAnterior = y;
                hayAnterior = true;
            }
            for (int c = 0; c < cantidadCategorias; c++) {
                double valor = valores[s][c];
                if (Double.isNaN(valor)) {
                    continue;
                }
                double x = px + c * anchoRanura + anchoRanura / 2;
                double y = py + ph - (valor - escala[0]) / (escala[1] - escala[0]) * ph;
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(x - 4.5, y - 4.5, 9, 9));
                g2.setColor(color);
                g2.setStroke(trazo(2.2f));
                g2.draw(new Ellipse2D.Double(x - 4.5, y - 4.5, 9, 9));

                String detalle = "";
                if (detalles != null && s < detalles.length && detalles[s] != null && c < detalles[s].length && detalles[s][c] != null) {
                    detalle = "<br>" + detalles[s][c];
                }
                agregarZona(new Ellipse2D.Double(x - 9, y - 9, 18, 18),
                        "<html><b>" + series.get(s) + "</b> - " + categorias.get(c) + "<br>" + formatear(valor) + detalle + "</html>");

                if (cantidadCategorias <= 14 && cantidadSeries <= 2) {
                    g2.setColor(TINTA);
                    g2.setFont(new Font("Arial", Font.BOLD, 10));
                    String texto = formatear(valor);
                    g2.drawString(texto, (int) (x - g2.getFontMetrics().stringWidth(texto) / 2.0), (int) y - 9);
                    g2.setFont(new Font("Arial", Font.PLAIN, 11));
                }
            }
        }
    }
}
