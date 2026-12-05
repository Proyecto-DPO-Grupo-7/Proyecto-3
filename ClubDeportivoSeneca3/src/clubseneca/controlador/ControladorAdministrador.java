package clubseneca.controlador;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import clubseneca.demo.DatosDemo;
import clubseneca.deportes.Equipo;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.torneos.Torneo;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.VentanaAdministrador;

/**
 * Controlador de la ventana del administrador. Reparte el trabajo entre tres
 * controladores especializados y atiende el guardado y la carga de datos de demostración.
 */
public class ControladorAdministrador extends ControladorBase {
    private VentanaAdministrador ventana;
    private ControladorAdminDeportes deportes;
    private ControladorAdminTorneos torneos;
    private ControladorAdminComercial comercial;
    private ControladorGraficas graficas;
    private JLabel resumenUsuarios;
    private JLabel resumenTorneos;
    private JLabel resumenComercial;
    private JLabel resumenDeportes;

    public ControladorAdministrador(VentanaAdministrador ventana, ClubDeportivoSeneca club, Usuario usuario) {
        super(club, usuario);
        this.ventana = ventana;
        configurarSesion(ventana);

        deportes = new ControladorAdminDeportes(ventana, club, usuario);
        torneos = new ControladorAdminTorneos(ventana, club, usuario);
        comercial = new ControladorAdminComercial(ventana, club, usuario);
        graficas = new ControladorGraficas(ventana.getEstadisticas(), club, usuario);

        resumenUsuarios = ventana.getInicio().agregarTarjeta("Usuarios y deportes", "Usuarios, equipos y competencias", VentanaAdministrador.USUARIOS);
        resumenTorneos = ventana.getInicio().agregarTarjeta("Torneos", "Crea y gestiona torneos", VentanaAdministrador.TORNEOS);
        ventana.getInicio().agregarTarjeta("Turnos", "Turnos y solicitudes de cambio", VentanaAdministrador.TURNOS);
        resumenComercial = ventana.getInicio().agregarTarjeta("Comercial", "Productos, inventario y reportes", VentanaAdministrador.COMERCIAL);
        resumenDeportes = ventana.getInicio().agregarTarjeta("Estadísticas", "Gráficas dinámicas del club", VentanaAdministrador.ESTADISTICAS);

        ventana.getBotonGuardar().addActionListener(e -> {
            guardar();
            aviso(ventana, "Datos guardados correctamente.");
        });
        ventana.getBotonDemo().addActionListener(e -> cargarDemo());
        ventana.setAlMostrarSeccion(nombre -> refrescarTodo());
        refrescarTodo();
    }

    private void refrescarTodo() {
        deportes.refrescar();
        torneos.refrescar();
        comercial.refrescar();
        graficas.refrescar();
        int socios = 0;
        for (Usuario actual : club.getGestionUsuarios().getUsuarios()) {
            if (actual.esSocio()) {
                socios++;
            }
        }
        int activos = 0;
        for (Torneo torneo : club.getGestionTorneos().getTorneos()) {
            if (!torneo.getEstado().equals("FINALIZADO")) {
                activos++;
            }
        }
        int equipos = 0;
        for (Equipo equipo : club.getGestionDeportiva().getEquipos()) {
            if (equipo.isActivo()) {
                equipos++;
            }
        }
        resumenUsuarios.setText(socios + " socio(s) · " + equipos + " equipo(s)");
        resumenTorneos.setText(club.getGestionTorneos().getTorneos().size() + " torneo(s), " + activos + " sin finalizar");
        resumenComercial.setText(club.getGestionComercial().getProductos().size() + " producto(s) · "
            + club.getGestionComercial().getSugerencias().size() + " sugerencia(s)");
        int disciplinas = club.getGestionDeportiva().getDisciplinas().size();
        resumenDeportes.setText(disciplinas + " disciplina(s) · " + club.getGestionDeportiva().getPartidos().size() + " partido(s)");
    }

    private void cargarDemo() {
        int respuesta = JOptionPane.showConfirmDialog(ventana,
            "Se agregarán socios, equipos, partidos, ventas y torneos de ejemplo para probar las gráficas.\n"
            + "Los datos existentes se conservan. ¿Continuar?", "Datos de demostración", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        String mensaje = DatosDemo.cargar(club);
        guardar();
        refrescarTodo();
        aviso(ventana, mensaje);
    }
}
