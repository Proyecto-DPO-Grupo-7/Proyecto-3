package clubseneca.vista.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Base de las graficas dibujadas con Java2D. Es una VISTA pasiva: no sabe de donde
 * vienen los datos, solo los pinta cuando el controlador se los entrega con setDatos.
 * Ofrece titulo, mensaje de "sin datos", paleta, formato de numeros y tooltips
 * al pasar el mouse sobre cada barra, punto o porcion.
 */
public abstract class GraficaBase extends JPanel {

    public static final Color[] PALETA = {
        new Color(47, 109, 181),
        new Color(232, 131, 58),
        new Color(59, 166, 118),
        new Color(142, 107, 191),
        new Color(42, 167, 184),
        new Color(224, 180, 58),
        new Color(209, 73, 91),
        new Color(122, 134, 150)
    };

    protected static final Color TINTA = new Color(33, 43, 54);
    protected static final Color TINTA_SUAVE = new Color(108, 119, 133);
    protected static final Color REJILLA = new Color(226, 230, 235);

    protected String titulo = "";
    protected String subtitulo = "";
    protected String mensajeVacio = "No hay datos para los filtros seleccionados.";
    protected boolean formatoMoneda = false;

    private List<Shape> zonas = new ArrayList<>();
    private List<String> textos = new ArrayList<>();

    protected GraficaBase() {
        setBackground(Color.WHITE);
        setOpaque(true);
        setPreferredSize(new Dimension(640, 380));
        setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
        setToolTipText("");
    }

    public void setTitulos(String titulo, String subtitulo) {
        this.titulo = titulo == null ? "" : titulo;
        this.subtitulo = subtitulo == null ? "" : subtitulo;
    }

    public void setMensajeVacio(String mensaje) {
        this.mensajeVacio = mensaje;
    }

    public void setFormatoMoneda(boolean formatoMoneda) {
        this.formatoMoneda = formatoMoneda;
    }

    public String getTitulo() {
        return titulo;
    }

    @Override
    public String getToolTipText(MouseEvent evento) {
        for (int i = zonas.size() - 1; i >= 0; i--) {
            if (zonas.get(i).contains(evento.getPoint())) {
                return textos.get(i);
            }
        }
        return null;
    }

    protected void agregarZona(Shape forma, String texto) {
        zonas.add(forma);
        textos.add(texto);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        zonas.clear();
        textos.clear();

        int ancho = getWidth();
        int alto = getHeight();

        g2.setColor(TINTA);
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.drawString(titulo, 18, 28);
        int inicioY = 40;
        if (!subtitulo.isEmpty()) {
            g2.setColor(TINTA_SUAVE);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString(subtitulo, 18, 46);
            inicioY = 58;
        }

        if (!hayDatos()) {
            g2.setColor(TINTA_SUAVE);
            g2.setFont(new Font("Arial", Font.ITALIC, 14));
            FontMetrics medidas = g2.getFontMetrics();
            g2.drawString(mensajeVacio, (ancho - medidas.stringWidth(mensajeVacio)) / 2, alto / 2);
        } else {
            Rectangle area = new Rectangle(16, inicioY, ancho - 32, alto - inicioY - 14);
            dibujar(g2, area);
        }
        g2.dispose();
    }

    protected abstract boolean hayDatos();

    protected abstract void dibujar(Graphics2D g2, Rectangle area);

    protected String formatear(double valor) {
        if (formatoMoneda) {
            NumberFormat formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO"));
            return "$" + formato.format(Math.round(valor));
        }
        NumberFormat formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO"));
        formato.setMaximumFractionDigits(1);
        formato.setGroupingUsed(false);
        return formato.format(valor);
    }

    protected String recortar(String texto, FontMetrics medidas, int anchoMaximo) {
        if (medidas.stringWidth(texto) <= anchoMaximo) {
            return texto;
        }
        String recortado = texto;
        while (recortado.length() > 1 && medidas.stringWidth(recortado + "...") > anchoMaximo) {
            recortado = recortado.substring(0, recortado.length() - 1);
        }
        return recortado + "...";
    }

    /** Calcula una escala "bonita": {minimo, maximo, paso}. */
    protected double[] escala(double minimo, double maximo, int marcasDeseadas) {
        if (maximo <= minimo) {
            maximo = minimo + 1;
        }
        double rango = maximo - minimo;
        double paso = pasoBonito(rango / marcasDeseadas);
        double nuevoMinimo = Math.floor(minimo / paso) * paso;
        double nuevoMaximo = Math.ceil(maximo / paso) * paso;
        return new double[] {nuevoMinimo, nuevoMaximo, paso};
    }

    private double pasoBonito(double paso) {
        double exponente = Math.floor(Math.log10(paso));
        double base = Math.pow(10, exponente);
        double fraccion = paso / base;
        double bonito;
        if (fraccion <= 1) {
            bonito = 1;
        } else if (fraccion <= 2) {
            bonito = 2;
        } else if (fraccion <= 2.5) {
            bonito = 2.5;
        } else if (fraccion <= 5) {
            bonito = 5;
        } else {
            bonito = 10;
        }
        return bonito * base;
    }

    protected void dibujarLeyenda(Graphics2D g2, List<String> nombres, int xFinal, int y) {
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        FontMetrics medidas = g2.getFontMetrics();
        int total = 0;
        for (String nombre : nombres) {
            total += 14 + 6 + medidas.stringWidth(nombre) + 18;
        }
        int x = xFinal - total;
        if (x < 16) {
            x = 16;
        }
        for (int i = 0; i < nombres.size(); i++) {
            g2.setColor(PALETA[i % PALETA.length]);
            g2.fillRoundRect(x, y - 10, 12, 12, 3, 3);
            g2.setColor(TINTA);
            g2.drawString(nombres.get(i), x + 18, y);
            x += 14 + 6 + medidas.stringWidth(nombres.get(i)) + 18;
        }
    }

    protected BasicStroke trazo(float grosor) {
        return new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }
}
