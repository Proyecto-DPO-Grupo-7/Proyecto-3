package clubseneca.vista.paneles;

import javax.swing.JButton;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: registro de asistencia de los convocados a una sesion. */
public class PanelAsistencia extends PanelFormulario {
    private ComboOpciones comboSesion;
    private ComboOpciones comboConvocado;
    private ComboOpciones comboEstado;
    private JButton botonRegistrar;
    private TablaDatos tablaAsistencias;

    public PanelAsistencia() {
        super("Registrar asistencia", "Marca si cada convocado asistió, faltó o llegó tarde.");
        comboSesion = combo("Sesión");
        comboConvocado = combo("Convocado");
        comboEstado = combo("Estado");
        botonRegistrar = boton("Registrar asistencia");
        tablaAsistencias = agregarTabla("Asistencias de la sesión");
    }

    public ComboOpciones getComboSesion() { return comboSesion; }
    public ComboOpciones getComboConvocado() { return comboConvocado; }
    public ComboOpciones getComboEstado() { return comboEstado; }
    public JButton getBotonRegistrar() { return botonRegistrar; }
    public TablaDatos getTablaAsistencias() { return tablaAsistencias; }
}
