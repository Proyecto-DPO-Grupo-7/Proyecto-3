package clubseneca.vista.componentes;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

/**
 * Fabrica y lectura de los campos de fecha, hora y numeros que usan las vistas.
 */
public class Campos {

    public static JSpinner crearSpinnerFecha() {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        return spinner;
    }

    public static JSpinner crearSpinnerHora(String horaInicial) {
        Calendar calendario = new GregorianCalendar();
        calendario.set(Calendar.HOUR_OF_DAY, Integer.parseInt(horaInicial.substring(0, 2)));
        calendario.set(Calendar.MINUTE, Integer.parseInt(horaInicial.substring(3, 5)));
        calendario.set(Calendar.SECOND, 0);
        calendario.set(Calendar.MILLISECOND, 0);
        JSpinner spinner = new JSpinner(new SpinnerDateModel(calendario.getTime(), null, null, Calendar.MINUTE));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "HH:mm"));
        return spinner;
    }

    /** Fecha elegida, normalizada a medianoche (igual que hace la consola con yyyy-MM-dd). */
    public static Date fechaDe(JSpinner spinner) {
        Calendar calendario = new GregorianCalendar();
        calendario.setTime((Date) spinner.getValue());
        calendario.set(Calendar.HOUR_OF_DAY, 0);
        calendario.set(Calendar.MINUTE, 0);
        calendario.set(Calendar.SECOND, 0);
        calendario.set(Calendar.MILLISECOND, 0);
        return calendario.getTime();
    }

    public static void ponerFecha(JSpinner spinner, Date fecha) {
        spinner.setValue(fecha);
    }

    /** Hora elegida como texto HH:mm. */
    public static String horaDe(JSpinner spinner) {
        return new SimpleDateFormat("HH:mm").format((Date) spinner.getValue());
    }

    public static int enteroDe(JSpinner spinner) {
        return ((Number) spinner.getValue()).intValue();
    }

    public static double decimalDe(JSpinner spinner) {
        return ((Number) spinner.getValue()).doubleValue();
    }
}
