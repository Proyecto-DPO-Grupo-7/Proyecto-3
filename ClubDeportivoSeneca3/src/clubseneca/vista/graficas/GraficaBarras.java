package clubseneca.vista.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Diagrama de barras agrupadas: una categoria en el eje X (por ejemplo un jugador
 * o un dia) y una barra por serie (por ejemplo tienda / cafeteria / mensualidades).
 * Admite lineas de referencia horizontales (metas o minimos).
 */
public class GraficaBarras extends GraficaBase {

    private List<String> categorias = new ArrayList<>();
    private List<String> series = new ArrayList<>();
    private double[][] valores = new double[0][0];
    private String ejeY = "";
    private List<Double> referencias = new ArrayList<>();
    private List<String> etiquetasReferencia = new ArrayList<>();

    public GraficaBarras() {
        super();
    }

    /** valores[serie][categoria] */
    public void setDatos(List<String> categorias, List<String> series, double[][] valores, String ejeY) {
        this.categorias = new ArrayList<>(categorias);
        this.series = new ArrayList<>(series);
        this.valores = valores;
        this.ejeY = ejeY == null ? "" : ejeY;
        repaint();
    }

    public void setReferencias(List<Double> valores, List<String> etiquetas) {
        this.referencias = new ArrayList<>(valores);
        this.etiquetasReferencia = new ArrayList<>(etiquetas);
        repaint();
    }

    public void limpiar() {
        categorias = new ArrayList<>();
        series = new ArrayList<>();
        valores = new double[0][0];
        referencias = new ArrayList<>();
        etiquetasReferencia = new ArrayList<>();
        repaint();
    }

    @Override
    protected boolean hayDatos() {
        return !categorias.isEmpty() && !series.isEmpty();
    }

    @Override
    protected void dibujar(Graphics2D g2, Rectangle area) {
        int cantidadCategorias = categorias.size();
        int cantidadSeries = series.size();

        double maximo = 0;
        for (int s = 0; s < cantidadSeries; s++) {
            for (int c = 0; c < cantidadCategorias; c++) {
                if (valores[s][c] > maximo) {
                    maximo = valores[s][c];
                }
            }
        }
        for (Double referencia : referencias) {
            if (referencia > maximo) {
                maximo = referencia;
            }
        }
        if (maximo <= 0) {
            maximo = 1;
        }
        double[] escala = escala(0, maximo * 1.08, 5);

        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        FontMetrics medidas = g2.getFontMetrics();
        int anchoEtiquetaY = 0;
        for (double v = escala[0]; v <= escala[1] + escala[2] / 2; v += escala[2]) {
            anchoEtiquetaY = Math.max(anchoEtiquetaY, medidas.stringWidth(formatear(v)));
        }
        int margenIzquierdo = anchoEtiquetaY + (ejeY.isEmpty() ? 14 : 34);
        int margenInferior = 30;
        int margenLeyenda = cantidadSeries > 1 ? 26 : 0;

        int px = area.x + margenIzquierdo;
        int py = area.y + margenLeyenda + 8;
        int pw = area.width - margenIzquierdo - 10;
        int ancho = pw;

        double anchoRanura = (double) pw / cantidadCategorias;
        int maxAnchoEtiqueta = 0;
        for (String categoria : categorias) {
            maxAnchoEtiqueta = Math.max(maxAnchoEtiqueta, medidas.stringWidth(categoria));
        }
        boolean rotar = maxAnchoEtiqueta > anchoRanura - 8;
        if (rotar) {
            margenInferior = Math.min(90, (int) (maxAnchoEtiqueta * 0.75) + 16);
        }
        int ph = area.y + area.height - margenInferior - py;
        if (ph < 40) {
            ph = 40;
        }

        if (cantidadSeries > 1) {
            dibujarLeyenda(g2, series, area.x + area.width, area.y + 12);
        }

        // rejilla y eje Y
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

        // barras
        double anchoGrupo = anchoRanura * 0.74;
        double anchoBarra = Math.min(54, anchoGrupo / cantidadSeries);
        anchoGrupo = anchoBarra * cantidadSeries;
        for (int c = 0; c < cantidadCategorias; c++) {
            double inicioGrupo = px + c * anchoRanura + (anchoRanura - anchoGrupo) / 2;
            for (int s = 0; s < cantidadSeries; s++) {
                double valor = valores[s][c];
                int altura = (int) Math.round((valor - escala[0]) / (escala[1] - escala[0]) * ph);
                if (valor > 0 && altura < 2) {
                    altura = 2;
                }
                double bx = inicioGrupo + s * anchoBarra;
                Rectangle2D barra = new Rectangle2D.Double(bx + 1, py + ph - altura, anchoBarra - 2, altura);
                g2.setColor(PALETA[s % PALETA.length]);
                g2.fill(barra);
                Rectangle2D zona = new Rectangle2D.Double(bx, py, anchoBarra, ph);
                agregarZona(zona, "<html><b>" + categorias.get(c) + "</b><br>" + series.get(s) + ": " + formatear(valor) + "</html>");
                if (anchoBarra >= 26 && valor > 0) {
                    g2.setColor(TINTA);
                    g2.setFont(new Font("Arial", Font.BOLD, 11));
                    String texto = formatear(valor);
                    FontMetrics m = g2.getFontMetrics();
                    if (m.stringWidth(texto) <= anchoBarra - 2 || (cantidadSeries == 1 && m.stringWidth(texto) <= anchoRanura - 4)) {
                        g2.drawString(texto, (int) (bx + anchoBarra / 2 - m.stringWidth(texto) / 2.0), py + ph - altura - 4);
                    }
                    g2.setFont(new Font("Arial", Font.PLAIN, 11));
                }
            }
        }

        // lineas de referencia
        for (int i = 0; i < referencias.size(); i++) {
            double referencia = referencias.get(i);
            int y = py + ph - (int) Math.round((referencia - escala[0]) / (escala[1] - escala[0]) * ph);
            g2.setColor(new Color(209, 73, 91));
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {6f, 4f}, 0f));
            g2.drawLine(px, y, px + pw, y);
            g2.setStroke(new BasicStroke(1f));
            String texto = etiquetasReferencia.get(i);
            g2.setFont(new Font("Arial", Font.BOLD, 11));
            g2.drawString(texto, px + pw - g2.getFontMetrics().stringWidth(texto) - 4, y - 4);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
        }

        // etiquetas del eje X
        g2.setColor(TINTA);
        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        FontMetrics m = g2.getFontMetrics();
        for (int c = 0; c < cantidadCategorias; c++) {
            double centro = px + c * anchoRanura + anchoRanura / 2;
            String texto = categorias.get(c);
            if (!rotar) {
                g2.drawString(texto, (int) (centro - m.stringWidth(texto) / 2.0), py + ph + 18);
            } else {
                AffineTransform original = g2.getTransform();
                g2.rotate(-Math.PI / 4, centro, py + ph + 10);
                String recortado = recortar(texto, m, margenInferior * 4 / 3);
                g2.drawString(recortado, (int) (centro - m.stringWidth(recortado)), py + ph + 14);
                g2.setTransform(original);
            }
        }
    }
}
