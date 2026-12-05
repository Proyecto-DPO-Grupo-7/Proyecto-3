package clubseneca.vista.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import javax.swing.SwingUtilities;

/**
 * FlowLayout que calcula bien la altura cuando los componentes se ajustan a varias
 * filas (el FlowLayout normal solo reserva una fila y recorta lo que sobra).
 */
public class DisposicionAjustable extends FlowLayout {

    public DisposicionAjustable(int alineacion, int separacionH, int separacionV) {
        super(alineacion, separacionH, separacionV);
    }

    @Override
    public Dimension preferredLayoutSize(Container padre) {
        return medir(padre, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container padre) {
        Dimension minimo = medir(padre, false);
        minimo.width -= getHgap() + 1;
        return minimo;
    }

    private Dimension medir(Container padre, boolean preferido) {
        synchronized (padre.getTreeLock()) {
            int anchoPadre = padre.getSize().width;
            Container ancestro = padre;
            while (anchoPadre == 0 && ancestro.getParent() != null) {
                ancestro = ancestro.getParent();
                anchoPadre = ancestro.getSize().width;
            }
            if (anchoPadre == 0) {
                anchoPadre = Integer.MAX_VALUE;
            }
            Insets margenes = padre.getInsets();
            int espacioH = margenes.left + margenes.right + getHgap() * 2;
            int anchoMaximo = anchoPadre - espacioH;

            Dimension total = new Dimension(0, 0);
            int anchoFila = 0;
            int altoFila = 0;
            for (int i = 0; i < padre.getComponentCount(); i++) {
                Component componente = padre.getComponent(i);
                if (!componente.isVisible()) {
                    continue;
                }
                Dimension d = preferido ? componente.getPreferredSize() : componente.getMinimumSize();
                if (anchoFila + d.width > anchoMaximo && anchoFila > 0) {
                    agregarFila(total, anchoFila, altoFila);
                    anchoFila = 0;
                    altoFila = 0;
                }
                if (anchoFila != 0) {
                    anchoFila += getHgap();
                }
                anchoFila += d.width;
                altoFila = Math.max(altoFila, d.height);
            }
            agregarFila(total, anchoFila, altoFila);
            total.width += espacioH;
            total.height += margenes.top + margenes.bottom + getVgap() * 2;
            Container barra = SwingUtilities.getAncestorOfClass(javax.swing.JScrollPane.class, padre);
            if (barra != null && padre.isValid()) {
                total.width -= getHgap() + 1;
            }
            return total;
        }
    }

    private void agregarFila(Dimension total, int anchoFila, int altoFila) {
        total.width = Math.max(total.width, anchoFila);
        if (total.height > 0) {
            total.height += getVgap();
        }
        total.height += altoFila;
    }
}
