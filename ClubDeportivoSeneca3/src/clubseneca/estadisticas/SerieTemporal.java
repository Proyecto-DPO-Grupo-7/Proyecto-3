package clubseneca.estadisticas;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Serie de valores ordenados en el tiempo (por partido o por semana).
 * Es un objeto de solo lectura para la interfaz: guarda la etiqueta del eje X,
 * el valor y un texto de detalle que se muestra al pasar el mouse por el punto.
 */
public class SerieTemporal {
    private List<String> etiquetas;
    private List<Double> valores;
    private List<String> detalles;
    private List<Date> fechas;

    public SerieTemporal() {
        etiquetas = new ArrayList<>();
        valores = new ArrayList<>();
        detalles = new ArrayList<>();
        fechas = new ArrayList<>();
    }

    public void agregar(String etiqueta, double valor, String detalle, Date fecha) {
        etiquetas.add(etiqueta);
        valores.add(valor);
        detalles.add(detalle);
        fechas.add(fecha);
    }

    /** Fecha asociada a cada punto (sirve para alinear dos series en un mismo eje). */
    public List<Date> getFechas() {
        return new ArrayList<>(fechas);
    }

    public List<String> getEtiquetas() {
        return new ArrayList<>(etiquetas);
    }

    public List<Double> getValores() {
        return new ArrayList<>(valores);
    }

    public List<String> getDetalles() {
        return new ArrayList<>(detalles);
    }

    public int tamanio() {
        return valores.size();
    }

    public boolean estaVacia() {
        return valores.isEmpty();
    }

    public boolean tieneValores() {
        for (Double valor : valores) {
            if (!valor.isNaN()) {
                return true;
            }
        }
        return false;
    }
}
