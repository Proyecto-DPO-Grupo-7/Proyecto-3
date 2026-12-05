package clubseneca.vista.paneles;

import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/** Vista: registro de usuarios (socio, entrenador, fisioterapeuta, invitados, administrador) y baja de socios. */
public class PanelAdminUsuarios extends PanelFormulario {
    private ComboOpciones comboTipo;
    private JTextField campoLogin;
    private JPasswordField campoClave;
    private JSpinner fechaNacimiento;
    private JTextField campoCodigo;
    private ComboOpciones comboNivel;
    private JButton botonRegistrar;
    private JButton botonBaja;
    private TablaDatos tablaUsuarios;

    public PanelAdminUsuarios() {
        super("Usuarios", "Registra usuarios nuevos o da de baja a un socio seleccionado en la tabla.");
        comboTipo = combo("Tipo de usuario");
        campoLogin = campoTexto("Login");
        campoClave = campoClave("Contraseña");
        fechaNacimiento = spinnerFecha("Nacimiento (socio)");
        campoCodigo = campoTexto("Código descuento (empleado)");
        comboNivel = combo("Nivel (invitado)");
        botonRegistrar = boton("Registrar usuario");
        botonBaja = botonPeligro("Dar de baja al socio seleccionado");
        tablaUsuarios = agregarTabla("Usuarios del sistema");
    }

    public ComboOpciones getComboTipo() { return comboTipo; }
    public JTextField getCampoLogin() { return campoLogin; }
    public JPasswordField getCampoClave() { return campoClave; }
    public JSpinner getFechaNacimiento() { return fechaNacimiento; }
    public JTextField getCampoCodigo() { return campoCodigo; }
    public ComboOpciones getComboNivel() { return comboNivel; }
    public JButton getBotonRegistrar() { return botonRegistrar; }
    public JButton getBotonBaja() { return botonBaja; }
    public TablaDatos getTablaUsuarios() { return tablaUsuarios; }
}
