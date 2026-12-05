package clubseneca.vista;

import clubseneca.usuarios.Usuario;
import clubseneca.vista.componentes.PanelInicio;
import clubseneca.vista.paneles.PanelAsistencia;
import clubseneca.vista.paneles.PanelCompra;
import clubseneca.vista.paneles.PanelEntrenamientos;
import clubseneca.vista.paneles.PanelEstadisticaEquipo;
import clubseneca.vista.paneles.PanelEstadisticas;
import clubseneca.vista.paneles.PanelEvaluacion;
import clubseneca.vista.paneles.PanelHabilitados;
import clubseneca.vista.paneles.PanelMisTurnos;
import clubseneca.vista.paneles.PanelResultadoPractica;
import clubseneca.vista.paneles.PanelSolicitudTurno;
import clubseneca.vista.paneles.PanelSugerencia;
import clubseneca.vista.paneles.PanelTorneos;

/**
 * Ventana del empleado (entrenador o fisioterapeuta). Las secciones propias de
 * la labor de entrenamiento solo se muestran a los entrenadores.
 */
public class VentanaEmpleado extends VentanaBase {
    public static final String INICIO = "Inicio";
    public static final String TURNOS = "Mis turnos";
    public static final String SOLICITUD = "Solicitar cambio de turno";
    public static final String ENTRENAMIENTOS = "Entrenamientos";
    public static final String ASISTENCIA = "Registrar asistencia";
    public static final String EVALUACION = "Evaluar asistencia";
    public static final String HABILITADOS = "Habilitados de un equipo";
    public static final String SUGERIR = "Sugerir producto";
    public static final String INSCRIPCION = "Inscripción a torneos";
    public static final String RETIRO = "Retirarme de un torneo";
    public static final String TORNEOS = "Torneos y resultados";
    public static final String TIENDA = "Tienda y descuentos";
    public static final String ESTADISTICAS = "Estadísticas de partido";
    public static final String PRACTICA = "Resultados de práctica";
    public static final String GRAFICAS = "Gráficas";

    private boolean entrenador;
    private PanelInicio inicio;
    private PanelMisTurnos turnos;
    private PanelSolicitudTurno solicitud;
    private PanelEntrenamientos entrenamientos;
    private PanelAsistencia asistencia;
    private PanelEvaluacion evaluacion;
    private PanelHabilitados habilitados;
    private PanelSugerencia sugerencia;
    private PanelTorneos inscripcion;
    private PanelTorneos retiro;
    private PanelTorneos torneos;
    private PanelCompra compra;
    private PanelEstadisticaEquipo estadisticas;
    private PanelResultadoPractica practica;
    private PanelEstadisticas graficas;

    public VentanaEmpleado(Usuario usuario) {
        super("Club Deportivo Séneca - Empleado", usuario.esEntrenador() ? "ENTRENADOR" : "FISIOTERAPEUTA", usuario.getLogin());
        entrenador = usuario.esEntrenador();

        inicio = new PanelInicio("Panel de empleado", "Bienvenido, " + usuario.getLogin());
        inicio.setNavegador(nombre -> mostrarSeccion(nombre));
        turnos = new PanelMisTurnos();
        solicitud = new PanelSolicitudTurno();
        sugerencia = new PanelSugerencia();
        inscripcion = new PanelTorneos(INSCRIPCION, "Inscríbete en torneos individuales (no puedes si estás de turno ese día).", PanelTorneos.INSCRIBIR);
        retiro = new PanelTorneos(RETIRO, "Libera tu cupo antes de que el torneo inicie.", PanelTorneos.RETIRAR);
        torneos = new PanelTorneos(TORNEOS, "Consulta torneos, encuentros, posiciones y ganadores.", PanelTorneos.CONSULTA);
        compra = new PanelCompra(TIENDA, "Compra con el 15 % de descuento de empleado; la propina aplica solo a cafetería.");

        agregarSeccion(INICIO, inicio);
        agregarSeccion(TURNOS, turnos);
        agregarSeccion(SOLICITUD, solicitud);
        if (entrenador) {
            entrenamientos = new PanelEntrenamientos();
            asistencia = new PanelAsistencia();
            evaluacion = new PanelEvaluacion();
            habilitados = new PanelHabilitados();
            estadisticas = new PanelEstadisticaEquipo();
            practica = new PanelResultadoPractica();
            graficas = new PanelEstadisticas(GRAFICAS, "Resultados de equipos, desempeño de jugadores, ranking y asistencia a entrenamientos.", false, true);
            agregarSeccion(ENTRENAMIENTOS, entrenamientos);
            agregarSeccion(ASISTENCIA, asistencia);
            agregarSeccion(EVALUACION, evaluacion);
            agregarSeccion(HABILITADOS, habilitados);
            agregarSeccion(ESTADISTICAS, estadisticas);
            agregarSeccion(PRACTICA, practica);
            agregarSeccion(GRAFICAS, graficas);
        }
        agregarSeccion(SUGERIR, sugerencia);
        agregarSeccion(INSCRIPCION, inscripcion);
        agregarSeccion(RETIRO, retiro);
        agregarSeccion(TORNEOS, torneos);
        agregarSeccion(TIENDA, compra);
        mostrarSeccion(INICIO);
    }

    public boolean isEntrenador() { return entrenador; }
    public PanelInicio getInicio() { return inicio; }
    public PanelMisTurnos getTurnos() { return turnos; }
    public PanelSolicitudTurno getSolicitud() { return solicitud; }
    public PanelEntrenamientos getEntrenamientos() { return entrenamientos; }
    public PanelAsistencia getAsistencia() { return asistencia; }
    public PanelEvaluacion getEvaluacion() { return evaluacion; }
    public PanelHabilitados getHabilitados() { return habilitados; }
    public PanelSugerencia getSugerencia() { return sugerencia; }
    public PanelTorneos getInscripcion() { return inscripcion; }
    public PanelTorneos getRetiro() { return retiro; }
    public PanelTorneos getTorneos() { return torneos; }
    public PanelCompra getCompra() { return compra; }
    public PanelEstadisticaEquipo getEstadisticas() { return estadisticas; }
    public PanelResultadoPractica getPractica() { return practica; }
    public PanelEstadisticas getGraficas() { return graficas; }
}
