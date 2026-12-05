package clubseneca.vista.componentes;

import java.awt.event.ItemEvent;
import java.util.List;
import javax.swing.JComboBox;

/**
 * Combo que muestra textos pero entrega objetos del modelo. Al recargarse en
 * bloque no dispara eventos (el controlador decide cuando reaccionar) y trata de
 * conservar la seleccion que el usuario tenia.
 */
public class ComboOpciones extends JComboBox<Opcion> {
    private boolean silencio = false;

    public ComboOpciones() {
        super();
    }

    public void cargar(List<Opcion> opciones) {
        Object anterior = getValor();
        silencio = true;
        try {
            removeAllItems();
            int indiceAnterior = -1;
            for (int i = 0; i < opciones.size(); i++) {
                addItem(opciones.get(i));
                if (anterior != null && opciones.get(i).getValor() == anterior) {
                    indiceAnterior = i;
                }
            }
            if (indiceAnterior >= 0) {
                setSelectedIndex(indiceAnterior);
            } else if (!opciones.isEmpty()) {
                setSelectedIndex(0);
            }
        } finally {
            silencio = false;
        }
    }

    public void agregar(String texto, Object valor) {
        addItem(new Opcion(texto, valor));
    }

    public void vaciar() {
        silencio = true;
        try {
            removeAllItems();
        } finally {
            silencio = false;
        }
    }

    public Object getValor() {
        Object seleccionado = getSelectedItem();
        if (seleccionado instanceof Opcion) {
            return ((Opcion) seleccionado).getValor();
        }
        return null;
    }

    public String getTextoSeleccionado() {
        Object seleccionado = getSelectedItem();
        if (seleccionado instanceof Opcion) {
            return ((Opcion) seleccionado).getTexto();
        }
        return null;
    }

    public boolean estaVacio() {
        return getItemCount() == 0;
    }

    @Override
    protected void fireActionEvent() {
        if (!silencio) {
            super.fireActionEvent();
        }
    }

    @Override
    protected void fireItemStateChanged(ItemEvent evento) {
        if (!silencio) {
            super.fireItemStateChanged(evento);
        }
    }
}
