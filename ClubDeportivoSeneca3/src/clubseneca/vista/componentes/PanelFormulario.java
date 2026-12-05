package clubseneca.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/**
 * Plantilla de las secciones de la aplicacion: encabezado (titulo y descripcion),
 * una tarjeta opcional con campos y botones, y una zona central con tablas u otros
 * componentes. Las vistas concretas la extienden, declaran sus campos y exponen
 * getters; no contienen logica de negocio ni escuchan eventos (eso es del controlador).
 */
public class PanelFormulario extends JPanel {
    private JPanel contenido;
    private JPanel norte;
    private JPanel tarjetaCampos;
    private JPanel camposGrid;
    private JPanel zonaBotones;
    private JPanel zonaCentral;
    private JLabel mensaje;
    private int fila = 0;
    private int columna = 0;

    public PanelFormulario(String titulo, String descripcion) {
        setLayout(new BorderLayout(0, 14));
        setBackground(EstiloGUI.FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 4));
        encabezado.setBackground(EstiloGUI.FONDO);
        encabezado.add(EstiloGUI.titulo(titulo));
        encabezado.add(EstiloGUI.descripcion(descripcion));
        add(encabezado, BorderLayout.NORTH);

        contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(EstiloGUI.FONDO);
        zonaCentral = new JPanel(new GridLayout(0, 1, 0, 12));
        zonaCentral.setBackground(EstiloGUI.FONDO);
        norte = new JPanel();
        norte.setLayout(new javax.swing.BoxLayout(norte, javax.swing.BoxLayout.Y_AXIS));
        norte.setBackground(EstiloGUI.FONDO);
        contenido.add(norte, BorderLayout.NORTH);
        contenido.add(zonaCentral, BorderLayout.CENTER);
        add(contenido, BorderLayout.CENTER);
    }

    private void prepararTarjeta() {
        if (tarjetaCampos != null) {
            return;
        }
        tarjetaCampos = EstiloGUI.tarjeta();
        tarjetaCampos.setLayout(new BorderLayout(0, 10));
        camposGrid = new JPanel(new GridBagLayout());
        camposGrid.setBackground(Color.WHITE);
        zonaBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        zonaBotones.setBackground(Color.WHITE);
        mensaje = new JLabel(" ");
        mensaje.setFont(EstiloGUI.FUENTE_NEGRITA);
        JPanel sur = new JPanel(new BorderLayout(12, 0));
        sur.setBackground(Color.WHITE);
        sur.add(zonaBotones, BorderLayout.WEST);
        sur.add(mensaje, BorderLayout.CENTER);
        tarjetaCampos.add(camposGrid, BorderLayout.CENTER);
        tarjetaCampos.add(sur, BorderLayout.SOUTH);
        tarjetaCampos.setAlignmentX(LEFT_ALIGNMENT);
        norte.add(tarjetaCampos);
    }

    /** Agrega un componente informativo (por ejemplo un resultado grande) en la parte superior, fuera de la zona de tablas. */
    public void agregarInfo(JComponent componente) {
        componente.setAlignmentX(LEFT_ALIGNMENT);
        norte.add(javax.swing.Box.createVerticalStrut(8));
        norte.add(componente);
    }

    /** Agrega un campo con su etiqueta; los campos se reparten en dos columnas. */
    public <T extends JComponent> T agregarCampo(String etiqueta, T componente) {
        prepararTarjeta();
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila;
        c.insets = new Insets(4, 4, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = columna * 2;
        c.weightx = 0;
        camposGrid.add(EstiloGUI.etiquetaCampo(etiqueta), c);
        c.gridx = columna * 2 + 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        componente.setPreferredSize(new Dimension(190, 28));
        camposGrid.add(componente, c);
        columna++;
        if (columna == 2) {
            columna = 0;
            fila++;
        }
        return componente;
    }

    /** Campo que ocupa todo el ancho de la tarjeta (para areas de texto). */
    public <T extends JComponent> T agregarCampoAncho(String etiqueta, T componente, int alto) {
        prepararTarjeta();
        if (columna != 0) {
            columna = 0;
            fila++;
        }
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila;
        c.insets = new Insets(4, 4, 4, 8);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.gridx = 0;
        camposGrid.add(EstiloGUI.etiquetaCampo(etiqueta), c);
        c.gridx = 1;
        c.gridwidth = 3;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        componente.setPreferredSize(new Dimension(300, alto));
        camposGrid.add(componente, c);
        fila++;
        return componente;
    }

    public JTextField campoTexto(String etiqueta) {
        return agregarCampo(etiqueta, new JTextField());
    }

    public JPasswordField campoClave(String etiqueta) {
        return agregarCampo(etiqueta, new JPasswordField());
    }

    public ComboOpciones combo(String etiqueta) {
        return agregarCampo(etiqueta, new ComboOpciones());
    }

    public JSpinner spinnerEntero(String etiqueta, int minimo, int maximo, int inicial) {
        return agregarCampo(etiqueta, new JSpinner(new SpinnerNumberModel(inicial, minimo, maximo, 1)));
    }

    public JSpinner spinnerDecimal(String etiqueta, double minimo, double maximo, double inicial, double paso) {
        return agregarCampo(etiqueta, new JSpinner(new SpinnerNumberModel(inicial, minimo, maximo, paso)));
    }

    public JSpinner spinnerFecha(String etiqueta) {
        return agregarCampo(etiqueta, Campos.crearSpinnerFecha());
    }

    public JSpinner spinnerHora(String etiqueta, String horaInicial) {
        return agregarCampo(etiqueta, Campos.crearSpinnerHora(horaInicial));
    }

    public JCheckBox check(String etiqueta, String texto) {
        JCheckBox caja = new JCheckBox(texto);
        caja.setBackground(Color.WHITE);
        return agregarCampo(etiqueta, caja);
    }

    public JTextArea areaTexto(String etiqueta, int filas) {
        JTextArea area = new JTextArea(filas, 30);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JScrollPane desplazamiento = new JScrollPane(area);
        agregarCampoAncho(etiqueta, desplazamiento, filas * 20 + 8);
        return area;
    }

    /** Lista con seleccion multiple (por ejemplo, socios a convocar). */
    public JList<Opcion> listaOpciones(String etiqueta, int filasVisibles) {
        JList<Opcion> lista = new JList<>(new DefaultListModel<Opcion>());
        lista.setVisibleRowCount(filasVisibles);
        agregarCampoAncho(etiqueta, new JScrollPane(lista), filasVisibles * 18 + 10);
        return lista;
    }

    public JButton boton(String texto) {
        prepararTarjeta();
        JButton boton = EstiloGUI.botonPrimario(texto);
        zonaBotones.add(boton);
        return boton;
    }

    public JButton botonSecundario(String texto) {
        prepararTarjeta();
        JButton boton = EstiloGUI.botonSecundario(texto);
        zonaBotones.add(boton);
        return boton;
    }

    public JButton botonPeligro(String texto) {
        prepararTarjeta();
        JButton boton = EstiloGUI.botonPeligro(texto);
        zonaBotones.add(boton);
        return boton;
    }

    public TablaDatos agregarTabla(String titulo) {
        TablaDatos tabla = new TablaDatos(titulo);
        zonaCentral.add(tabla);
        return tabla;
    }

    public void agregarContenido(JComponent componente) {
        zonaCentral.add(componente);
    }

    public void mostrarMensaje(String texto, boolean exito) {
        if (mensaje == null) {
            return;
        }
        mensaje.setForeground(exito ? EstiloGUI.VERDE : EstiloGUI.ROJO);
        mensaje.setText(texto);
    }

    public void limpiarMensaje() {
        if (mensaje != null) {
            mensaje.setText(" ");
        }
    }
}
