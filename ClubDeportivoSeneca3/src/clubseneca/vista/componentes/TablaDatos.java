package clubseneca.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Tabla de solo lectura (salvo columnas que se declaren editables) con titulo.
 * Cada fila puede llevar asociado el objeto del modelo que representa, de modo que
 * el controlador recupere directamente el elemento seleccionado.
 */
public class TablaDatos extends JPanel {
    private JTable tabla;
    private DefaultTableModel modelo;
    private JLabel etiquetaTitulo;
    private List<Object> objetos;
    private Set<Integer> columnasEditables;

    public TablaDatos(String titulo) {
        setLayout(new BorderLayout(0, 6));
        setBackground(EstiloGUI.FONDO);
        objetos = new ArrayList<>();
        columnasEditables = new HashSet<>();

        modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return columnasEditables.contains(columna);
            }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setGridColor(new Color(235, 238, 242));
        tabla.setSelectionBackground(new Color(200, 218, 240));
        tabla.setSelectionForeground(Color.BLACK);
        tabla.getTableHeader().setBackground(EstiloGUI.AZUL);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(EstiloGUI.FUENTE_NEGRITA);
        tabla.setFillsViewportHeight(true);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada, boolean foco, int fila, int columna) {
                Component c = super.getTableCellRendererComponent(t, valor, seleccionada, foco, fila, columna);
                if (!seleccionada) {
                    c.setBackground(fila % 2 == 0 ? Color.WHITE : new Color(247, 249, 252));
                }
                return c;
            }
        });

        etiquetaTitulo = new JLabel(titulo);
        etiquetaTitulo.setFont(EstiloGUI.FUENTE_NEGRITA);
        etiquetaTitulo.setForeground(EstiloGUI.AZUL);

        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createLineBorder(EstiloGUI.BORDE));
        desplazamiento.getViewport().setBackground(Color.WHITE);
        setPreferredSize(new Dimension(300, 160));

        if (titulo != null && !titulo.isEmpty()) {
            add(etiquetaTitulo, BorderLayout.NORTH);
        }
        add(desplazamiento, BorderLayout.CENTER);
    }

    public void setDatos(String[] columnas, List<Object[]> filas, List<?> objetosFilas) {
        detenerEdicion();
        modelo.setDataVector(new Object[0][0], columnas);
        objetos = new ArrayList<>();
        for (int i = 0; i < filas.size(); i++) {
            modelo.addRow(filas.get(i));
            if (objetosFilas != null && i < objetosFilas.size()) {
                objetos.add(objetosFilas.get(i));
            } else {
                objetos.add(null);
            }
        }
    }

    public void setDatos(String[] columnas, List<Object[]> filas) {
        setDatos(columnas, filas, null);
    }

    public void setColumnasEditables(int... columnas) {
        columnasEditables.clear();
        for (int columna : columnas) {
            columnasEditables.add(columna);
        }
    }

    public void detenerEdicion() {
        if (tabla.isEditing()) {
            tabla.getCellEditor().stopCellEditing();
        }
    }

    public Object getSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= objetos.size()) {
            return null;
        }
        return objetos.get(fila);
    }

    public int getFilaSeleccionada() {
        return tabla.getSelectedRow();
    }

    public Object getObjeto(int fila) {
        if (fila < 0 || fila >= objetos.size()) {
            return null;
        }
        return objetos.get(fila);
    }

    public int cantidadFilas() {
        return modelo.getRowCount();
    }

    public int getEntero(int fila, int columna) {
        Object valor = modelo.getValueAt(fila, columna);
        try {
            return Integer.parseInt(String.valueOf(valor).trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public JTable getTabla() {
        return tabla;
    }

    public void setTitulo(String titulo) {
        etiquetaTitulo.setText(titulo);
    }
}
