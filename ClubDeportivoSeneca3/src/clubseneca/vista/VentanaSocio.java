package clubseneca.vista;

import clubseneca.usuarios.Usuario;
import clubseneca.vista.componentes.PanelInicio;
import clubseneca.vista.paneles.PanelAcceso;
import clubseneca.vista.paneles.PanelBonos;
import clubseneca.vista.paneles.PanelCompra;
import clubseneca.vista.paneles.PanelDisciplinas;
import clubseneca.vista.paneles.PanelEquipos;
import clubseneca.vista.paneles.PanelEstadisticas;
import clubseneca.vista.paneles.PanelMisReservas;
import clubseneca.vista.paneles.PanelPracticas;
import clubseneca.vista.paneles.PanelRanking;
import clubseneca.vista.paneles.PanelReservar;
import clubseneca.vista.paneles.PanelResultados;
import clubseneca.vista.paneles.PanelTorneos;

/**
 * Ventana del socio. Los invitados a torneos (estudiantes o externos) usan la misma
 * ventana pero solo ven las secciones que les corresponden: tienda, torneos y bonos.
 */
public class VentanaSocio extends VentanaBase {
    public static final String INICIO = "Inicio";
    public static final String DISCIPLINAS = "Disciplinas";
    public static final String RESERVAR = "Reservar instalación";
    public static final String PRACTICAS = "Partidos de práctica";
    public static final String TIENDA = "Tienda y cafetería";
    public static final String TORNEOS = "Torneos e historial";
    public static final String INSCRIPCION = "Inscripción a torneos";
    public static final String BONOS = "Bonos y puntos";
    public static final String EQUIPOS = "Equipos";
    public static final String MIS_RESERVAS = "Mis reservas y partidos";
    public static final String ACCESO = "Permiso de acceso";
    public static final String RESULTADOS = "Resultados y estadísticas";
    public static final String RANKING = "Ranking";
    public static final String GRAFICAS = "Mis gráficas";

    private boolean invitado;
    private PanelInicio inicio;
    private PanelDisciplinas disciplinas;
    private PanelReservar reservar;
    private PanelPracticas practicas;
    private PanelCompra compra;
    private PanelTorneos torneos;
    private PanelTorneos inscripcion;
    private PanelBonos bonos;
    private PanelEquipos equipos;
    private PanelMisReservas misReservas;
    private PanelAcceso acceso;
    private PanelResultados resultados;
    private PanelRanking ranking;
    private PanelEstadisticas graficas;

    public VentanaSocio(Usuario usuario) {
        super(usuario.esSocio() ? "Club Deportivo Séneca - Socio" : "Club Deportivo Séneca - Participante",
              usuario.esSocio() ? "SOCIO" : "PARTICIPANTE INVITADO", usuario.getLogin());
        invitado = !usuario.esSocio();

        inicio = new PanelInicio(invitado ? "Mi espacio de participante" : "Mi espacio", "Bienvenido, " + usuario.getLogin());
        inicio.setNavegador(nombre -> mostrarSeccion(nombre));
        compra = new PanelCompra(TIENDA, "Compra en la tienda o la cafetería; se aplican impuestos, descuentos, puntos y propina.");
        torneos = new PanelTorneos(TORNEOS, "Consulta torneos, participantes, encuentros y ganadores.", PanelTorneos.CONSULTA);
        inscripcion = new PanelTorneos(INSCRIPCION, "Inscríbete en torneos individuales o retírate antes de que inicien.", PanelTorneos.AMBOS);
        bonos = new PanelBonos();

        agregarSeccion(INICIO, inicio);
        if (invitado) {
            agregarSeccion(TIENDA, compra);
            agregarSeccion(TORNEOS, torneos);
            agregarSeccion(INSCRIPCION, inscripcion);
            agregarSeccion(BONOS, bonos);
        } else {
            disciplinas = new PanelDisciplinas();
            reservar = new PanelReservar();
            practicas = new PanelPracticas();
            equipos = new PanelEquipos();
            misReservas = new PanelMisReservas();
            acceso = new PanelAcceso();
            resultados = new PanelResultados();
            ranking = new PanelRanking();
            graficas = new PanelEstadisticas(GRAFICAS, "Tus resultados, tu desempeño y la evolución de tu ranking.", false, false);

            agregarSeccion(DISCIPLINAS, disciplinas);
            agregarSeccion(RESERVAR, reservar);
            agregarSeccion(PRACTICAS, practicas);
            agregarSeccion(EQUIPOS, equipos);
            agregarSeccion(MIS_RESERVAS, misReservas);
            agregarSeccion(ACCESO, acceso);
            agregarSeccion(TORNEOS, torneos);
            agregarSeccion(INSCRIPCION, inscripcion);
            agregarSeccion(RESULTADOS, resultados);
            agregarSeccion(RANKING, ranking);
            agregarSeccion(GRAFICAS, graficas);
            agregarSeccion(TIENDA, compra);
            agregarSeccion(BONOS, bonos);
        }
        mostrarSeccion(INICIO);
    }

    public boolean isInvitado() { return invitado; }
    public PanelInicio getInicio() { return inicio; }
    public PanelDisciplinas getDisciplinas() { return disciplinas; }
    public PanelReservar getReservar() { return reservar; }
    public PanelPracticas getPracticas() { return practicas; }
    public PanelCompra getCompra() { return compra; }
    public PanelTorneos getTorneos() { return torneos; }
    public PanelTorneos getInscripcion() { return inscripcion; }
    public PanelBonos getBonos() { return bonos; }
    public PanelEquipos getEquipos() { return equipos; }
    public PanelMisReservas getMisReservas() { return misReservas; }
    public PanelAcceso getAcceso() { return acceso; }
    public PanelResultados getResultados() { return resultados; }
    public PanelRanking getRanking() { return ranking; }
    public PanelEstadisticas getGraficas() { return graficas; }
}
