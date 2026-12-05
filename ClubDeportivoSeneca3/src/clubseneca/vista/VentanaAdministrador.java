package clubseneca.vista;

import javax.swing.JButton;
import javax.swing.JPanel;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.componentes.PanelInicio;
import clubseneca.vista.paneles.PanelAdminCompetencias;
import clubseneca.vista.paneles.PanelAdminCrearTorneo;
import clubseneca.vista.paneles.PanelAdminDisciplinas;
import clubseneca.vista.paneles.PanelAdminEquipos;
import clubseneca.vista.paneles.PanelAdminGestionTorneo;
import clubseneca.vista.paneles.PanelAdminInventario;
import clubseneca.vista.paneles.PanelAdminPartidosInternos;
import clubseneca.vista.paneles.PanelAdminProductos;
import clubseneca.vista.paneles.PanelAdminReportes;
import clubseneca.vista.paneles.PanelAdminSugerencias;
import clubseneca.vista.paneles.PanelAdminTurnos;
import clubseneca.vista.paneles.PanelAdminUsuarios;
import clubseneca.vista.paneles.PanelEstadisticas;

/** Ventana del administrador: cada seccion del menu agrupa sus modulos en pestanas. */
public class VentanaAdministrador extends VentanaBase {
    public static final String INICIO = "Inicio";
    public static final String USUARIOS = "Usuarios y deportes";
    public static final String TORNEOS = "Torneos";
    public static final String TURNOS = "Turnos";
    public static final String COMERCIAL = "Comercial";
    public static final String ESTADISTICAS = "Estadísticas";

    private PanelInicio inicio;
    private JButton botonGuardar;
    private JButton botonDemo;
    private PanelAdminUsuarios usuarios;
    private PanelAdminEquipos equipos;
    private PanelAdminDisciplinas disciplinas;
    private PanelAdminCompetencias competencias;
    private PanelAdminPartidosInternos partidosInternos;
    private PanelAdminCrearTorneo crearTorneo;
    private PanelAdminGestionTorneo gestionTorneo;
    private PanelAdminTurnos turnos;
    private PanelAdminProductos productos;
    private PanelAdminInventario inventario;
    private PanelAdminSugerencias sugerencias;
    private PanelAdminReportes reportes;
    private PanelEstadisticas estadisticas;

    public VentanaAdministrador(Usuario usuario) {
        super("Club Deportivo Séneca - Administrador", "ADMINISTRADOR", usuario.getLogin());

        inicio = new PanelInicio("Panel de administración", "Bienvenido, " + usuario.getLogin());
        inicio.setNavegador(nombre -> mostrarSeccion(nombre));
        botonGuardar = inicio.agregarBoton("Guardar datos ahora");
        botonDemo = inicio.agregarBoton("Cargar datos de demostración");

        usuarios = new PanelAdminUsuarios();
        equipos = new PanelAdminEquipos();
        disciplinas = new PanelAdminDisciplinas();
        competencias = new PanelAdminCompetencias();
        partidosInternos = new PanelAdminPartidosInternos();
        crearTorneo = new PanelAdminCrearTorneo();
        gestionTorneo = new PanelAdminGestionTorneo();
        turnos = new PanelAdminTurnos();
        productos = new PanelAdminProductos();
        inventario = new PanelAdminInventario();
        sugerencias = new PanelAdminSugerencias();
        reportes = new PanelAdminReportes();
        estadisticas = new PanelEstadisticas(ESTADISTICAS, "Visualiza los datos deportivos y financieros del club con filtros dinámicos.", true, true);

        agregarSeccion(INICIO, inicio);
        agregarSeccion(USUARIOS, conPestanas(
            new String[] {"Usuarios", "Equipos", "Disciplinas", "Competencias externas", "Partidos internos"},
            new JPanel[] {usuarios, equipos, disciplinas, competencias, partidosInternos}));
        agregarSeccion(TORNEOS, conPestanas(
            new String[] {"Crear torneo", "Gestionar torneos"},
            new JPanel[] {crearTorneo, gestionTorneo}));
        agregarSeccion(TURNOS, turnos);
        agregarSeccion(COMERCIAL, conPestanas(
            new String[] {"Productos", "Inventario", "Sugerencias", "Reportes"},
            new JPanel[] {productos, inventario, sugerencias, reportes}));
        agregarSeccion(ESTADISTICAS, estadisticas);
        mostrarSeccion(INICIO);
    }

    public PanelInicio getInicio() { return inicio; }
    public JButton getBotonGuardar() { return botonGuardar; }
    public JButton getBotonDemo() { return botonDemo; }
    public PanelAdminUsuarios getUsuarios() { return usuarios; }
    public PanelAdminEquipos getEquipos() { return equipos; }
    public PanelAdminDisciplinas getDisciplinas() { return disciplinas; }
    public PanelAdminCompetencias getCompetencias() { return competencias; }
    public PanelAdminPartidosInternos getPartidosInternos() { return partidosInternos; }
    public PanelAdminCrearTorneo getCrearTorneo() { return crearTorneo; }
    public PanelAdminGestionTorneo getGestionTorneo() { return gestionTorneo; }
    public PanelAdminTurnos getTurnos() { return turnos; }
    public PanelAdminProductos getProductos() { return productos; }
    public PanelAdminInventario getInventario() { return inventario; }
    public PanelAdminSugerencias getSugerencias() { return sugerencias; }
    public PanelAdminReportes getReportes() { return reportes; }
    public PanelEstadisticas getEstadisticas() { return estadisticas; }
}
