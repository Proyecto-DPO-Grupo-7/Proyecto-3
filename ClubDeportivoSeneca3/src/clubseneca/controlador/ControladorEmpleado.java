package clubseneca.controlador;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import clubseneca.comercial.SugerenciaProducto;
import clubseneca.deportes.Equipo;
import clubseneca.deportes.EstadisticaBaloncesto;
import clubseneca.deportes.EstadisticaFutbol;
import clubseneca.deportes.EstadisticaJugador;
import clubseneca.deportes.EstadisticaVoleibol;
import clubseneca.deportes.JugadorEquipo;
import clubseneca.deportes.Partido;
import clubseneca.deportes.PartidoCompetencia;
import clubseneca.deportes.PartidoInterno;
import clubseneca.individual.Asistencia;
import clubseneca.individual.DisciplinaIndividual;
import clubseneca.individual.EstadisticaPractica;
import clubseneca.individual.EstadisticaTenisMesa;
import clubseneca.individual.EstadisticaTenisPadel;
import clubseneca.individual.InscripcionDisciplina;
import clubseneca.individual.Instalacion;
import clubseneca.individual.PartidoPractica;
import clubseneca.individual.SesionEntrenamiento;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.turnos.SolicitudCambioTurno;
import clubseneca.turnos.TurnoSemanal;
import clubseneca.usuarios.Empleado;
import clubseneca.usuarios.Entrenador;
import clubseneca.usuarios.Socio;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.VentanaEmpleado;
import clubseneca.vista.componentes.Campos;
import clubseneca.vista.componentes.Opcion;
import clubseneca.vista.paneles.PanelAsistencia;
import clubseneca.vista.paneles.PanelEntrenamientos;
import clubseneca.vista.paneles.PanelEstadisticaEquipo;
import clubseneca.vista.paneles.PanelEvaluacion;
import clubseneca.vista.paneles.PanelHabilitados;
import clubseneca.vista.paneles.PanelResultadoPractica;
import clubseneca.vista.paneles.PanelSolicitudTurno;
import clubseneca.vista.paneles.PanelSugerencia;

/**
 * Controlador de la ventana del empleado (entrenador o fisioterapeuta).
 * Las funciones de entrenamiento solo se conectan cuando el usuario es entrenador.
 */
public class ControladorEmpleado extends ControladorBase {
    private static final String[] DIAS = {"LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO"};

    private VentanaEmpleado ventana;
    private ControladorCompra compra;
    private ControladorTorneosUsuario inscripcion;
    private ControladorTorneosUsuario retiro;
    private ControladorTorneosUsuario torneos;
    private ControladorGraficas graficas;
    private JLabel resumenTurnos;
    private JLabel resumenSesiones;

    public ControladorEmpleado(VentanaEmpleado ventana, ClubDeportivoSeneca club, Usuario usuario) {
        super(club, usuario);
        this.ventana = ventana;
        configurarSesion(ventana);

        compra = new ControladorCompra(ventana.getCompra(), club, usuario);
        inscripcion = new ControladorTorneosUsuario(ventana.getInscripcion(), club, usuario);
        retiro = new ControladorTorneosUsuario(ventana.getRetiro(), club, usuario);
        torneos = new ControladorTorneosUsuario(ventana.getTorneos(), club, usuario);

        resumenTurnos = ventana.getInicio().agregarTarjeta("Mis turnos", "Consulta tu horario semanal", VentanaEmpleado.TURNOS);
        if (ventana.isEntrenador()) {
            resumenSesiones = ventana.getInicio().agregarTarjeta("Entrenamientos", "Programa y gestiona sesiones", VentanaEmpleado.ENTRENAMIENTOS);
            ventana.getInicio().agregarTarjeta("Gráficas", "Análisis de equipos y jugadores", VentanaEmpleado.GRAFICAS);
            graficas = new ControladorGraficas(ventana.getGraficas(), club, usuario);
        }
        ventana.getInicio().agregarTarjeta("Tienda", "Compra con descuento de empleado", VentanaEmpleado.TIENDA);

        conectarSolicitud();
        conectarSugerencia();
        if (ventana.isEntrenador()) {
            conectarEntrenamientos();
            conectarAsistencia();
            conectarEvaluacion();
            conectarHabilitados();
            conectarEstadisticas();
            conectarPractica();
        }
        ventana.setAlMostrarSeccion(nombre -> refrescarTodo());
        refrescarTodo();
    }

    private Empleado empleado() {
        return (Empleado) usuario;
    }

    private Entrenador entrenador() {
        return (Entrenador) usuario;
    }

    private void refrescarTodo() {
        compra.refrescar();
        inscripcion.refrescar();
        retiro.refrescar();
        torneos.refrescar();
        refrescarTurnos();
        refrescarSolicitud();
        refrescarSugerencias();
        if (ventana.isEntrenador()) {
            refrescarEntrenamientos();
            refrescarAsistencia();
            refrescarEvaluacion();
            refrescarHabilitados();
            refrescarEstadisticas();
            refrescarPractica();
            graficas.refrescar();
        }
    }

    // ------------------------------------------------------------------
    // Turnos
    // ------------------------------------------------------------------

    private void refrescarTurnos() {
        List<Object[]> filas = new ArrayList<>();
        List<TurnoSemanal> turnos = club.getGestionTurnos().getTurnosEmpleado(empleado());
        for (TurnoSemanal turno : turnos) {
            filas.add(new Object[] {turno.getDia(), turno.getHoraInicio(), turno.getHoraFin()});
        }
        ventana.getTurnos().getTablaTurnos().setDatos(new String[] {"Día", "Inicio", "Fin"}, filas);
        resumenTurnos.setText(turnos.size() + " turno(s) asignado(s)");
        if (resumenSesiones != null) {
            resumenSesiones.setText(misSesiones().size() + " sesión(es) programada(s)");
        }
    }

    private void conectarSolicitud() {
        PanelSolicitudTurno panel = ventana.getSolicitud();
        panel.getComboDia().cargar(lista(DIAS));
        panel.getBotonSolicitar().addActionListener(e -> solicitarCambio());
    }

    private void refrescarSolicitud() {
        PanelSolicitudTurno panel = ventana.getSolicitud();
        List<Opcion> opciones = new ArrayList<>();
        for (TurnoSemanal turno : club.getGestionTurnos().getTurnosEmpleado(empleado())) {
            opciones.add(new Opcion(turno.getDia() + " " + turno.getHoraInicio() + "-" + turno.getHoraFin(), turno));
        }
        panel.getComboTurnoActual().cargar(opciones);
        List<Object[]> filas = new ArrayList<>();
        for (SolicitudCambioTurno solicitud : club.getGestionTurnos().getSolicitudes()) {
            if (solicitud.getEmpleado().getLogin().equals(usuario.getLogin())) {
                TurnoSemanal actual = solicitud.getTurnoActual();
                TurnoSemanal propuesto = solicitud.getTurnoPropuesto();
                filas.add(new Object[] {Formato.fecha(solicitud.getFechaSolicitud()),
                    actual.getDia() + " " + actual.getHoraInicio() + "-" + actual.getHoraFin(),
                    propuesto.getDia() + " " + propuesto.getHoraInicio() + "-" + propuesto.getHoraFin(), solicitud.getEstado()});
            }
        }
        panel.getTablaSolicitudes().setDatos(new String[] {"Fecha", "Turno actual", "Turno propuesto", "Estado"}, filas);
    }

    private void solicitarCambio() {
        PanelSolicitudTurno panel = ventana.getSolicitud();
        TurnoSemanal actual = (TurnoSemanal) panel.getComboTurnoActual().getValor();
        if (actual == null) {
            fallo(panel, "No tienes turnos asignados para cambiar.");
            return;
        }
        String inicio = Campos.horaDe(panel.getHoraInicio());
        String fin = Campos.horaDe(panel.getHoraFin());
        if (fin.compareTo(inicio) <= 0) {
            fallo(panel, "La hora final debe ser posterior a la inicial.");
            return;
        }
        TurnoSemanal nuevo = new TurnoSemanal(panel.getComboDia().getTextoSeleccionado(), inicio, fin, empleado());
        club.getGestionTurnos().registrarSolicitud(new SolicitudCambioTurno(new Date(), empleado(), actual, nuevo));
        exito(panel, "Solicitud enviada; queda pendiente de revisión del administrador.");
        refrescarSolicitud();
    }

    // ------------------------------------------------------------------
    // Sugerencias
    // ------------------------------------------------------------------

    private void conectarSugerencia() {
        PanelSugerencia panel = ventana.getSugerencia();
        panel.getComboTipo().cargar(lista(new String[] {"Articulo", "Snack"}));
        panel.getBotonEnviar().addActionListener(e -> {
            String nombre = panel.getCampoNombre().getText().trim();
            if (vacio(nombre)) {
                fallo(panel, "Escribe el nombre del producto propuesto.");
                return;
            }
            club.getGestionComercial().registrarSugerencia(new SugerenciaProducto(new Date(), panel.getComboTipo().getTextoSeleccionado(),
                nombre, panel.getAreaDescripcion().getText().trim(), empleado()));
            panel.getCampoNombre().setText("");
            panel.getAreaDescripcion().setText("");
            exito(panel, "Sugerencia enviada.");
            refrescarSugerencias();
        });
    }

    private void refrescarSugerencias() {
        List<Object[]> filas = new ArrayList<>();
        for (SugerenciaProducto sugerencia : club.getGestionComercial().getSugerencias()) {
            if (sugerencia.getEmpleado().getLogin().equals(usuario.getLogin())) {
                filas.add(new Object[] {Formato.fecha(sugerencia.getFecha()), sugerencia.getTipo(), sugerencia.getNombrePropuesto(),
                    sugerencia.getEstado()});
            }
        }
        ventana.getSugerencia().getTablaSugerencias().setDatos(new String[] {"Fecha", "Tipo", "Nombre", "Estado"}, filas);
    }

    // ------------------------------------------------------------------
    // Entrenamientos
    // ------------------------------------------------------------------

    private List<SesionEntrenamiento> misSesiones() {
        List<SesionEntrenamiento> sesiones = new ArrayList<>();
        for (SesionEntrenamiento sesion : club.getGestionDeportiva().getSesionesEntrenamiento()) {
            if (sesion.getEntrenador().getLogin().equals(usuario.getLogin())) {
                sesiones.add(sesion);
            }
        }
        return sesiones;
    }

    private String describir(SesionEntrenamiento sesion) {
        String objetivo = sesion.esEntrenamientoEquipo() ? sesion.getEquipo().getNombre() : sesion.getDisciplina().getNombre();
        return Formato.fecha(sesion.getFecha()) + " " + sesion.getHora() + " - " + objetivo;
    }

    private List<Opcion> opcionesSesiones() {
        List<Opcion> opciones = new ArrayList<>();
        for (SesionEntrenamiento sesion : misSesiones()) {
            opciones.add(new Opcion(describir(sesion), sesion));
        }
        return opciones;
    }

    private void conectarEntrenamientos() {
        PanelEntrenamientos panel = ventana.getEntrenamientos();
        panel.getComboTipo().cargar(lista(new String[] {"Disciplina individual", "Equipo"}));
        panel.getComboDisciplina().addActionListener(e -> cargarInstalacionesSesion());
        panel.getBotonProgramar().addActionListener(e -> programarSesion());
    }

    private void cargarInstalacionesSesion() {
        PanelEntrenamientos panel = ventana.getEntrenamientos();
        DisciplinaIndividual disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
        List<Opcion> opciones = new ArrayList<>();
        if (disciplina != null) {
            for (Instalacion instalacion : disciplina.getInstalaciones()) {
                opciones.add(new Opcion(instalacion.getNombre(), instalacion));
            }
        }
        panel.getComboInstalacion().cargar(opciones);
    }

    private void refrescarEntrenamientos() {
        PanelEntrenamientos panel = ventana.getEntrenamientos();
        List<Opcion> equipos = new ArrayList<>();
        for (Equipo equipo : club.getGestionDeportiva().getEquipos()) {
            equipos.add(new Opcion(equipo.getNombre(), equipo));
        }
        panel.getComboEquipo().cargar(equipos);
        List<Opcion> disciplinas = new ArrayList<>();
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            disciplinas.add(new Opcion(disciplina.getNombre(), disciplina));
        }
        panel.getComboDisciplina().cargar(disciplinas);
        cargarInstalacionesSesion();

        List<Opcion> socios = new ArrayList<>();
        for (Usuario candidato : club.getGestionUsuarios().getUsuarios()) {
            if (candidato.esSocio()) {
                socios.add(new Opcion(candidato.getLogin(), candidato));
            }
        }
        List<Opcion> seleccion = panel.getListaConvocados().getSelectedValuesList();
        DefaultListModel<Opcion> modelo = new DefaultListModel<>();
        for (Opcion socio : socios) {
            modelo.addElement(socio);
        }
        panel.getListaConvocados().setModel(modelo);
        for (int i = 0; i < modelo.size(); i++) {
            for (Opcion elegida : seleccion) {
                if (elegida.getValor() == modelo.get(i).getValor()) {
                    panel.getListaConvocados().addSelectionInterval(i, i);
                }
            }
        }

        List<Object[]> filas = new ArrayList<>();
        for (SesionEntrenamiento sesion : misSesiones()) {
            filas.add(new Object[] {Formato.fecha(sesion.getFecha()), sesion.getHora(), sesion.getDuracionMinutos(),
                sesion.esEntrenamientoEquipo() ? "Equipo: " + sesion.getEquipo().getNombre() : "Disciplina: " + sesion.getDisciplina().getNombre(),
                sesion.getInstalacion().getNombre(), sesion.getConvocados().size(), sesion.getAsistencias().size()});
        }
        panel.getTablaSesiones().setDatos(new String[] {"Fecha", "Hora", "Min", "Objetivo", "Instalación", "Convocados", "Asistencias"}, filas);
    }

    private void programarSesion() {
        PanelEntrenamientos panel = ventana.getEntrenamientos();
        Instalacion instalacion = (Instalacion) panel.getComboInstalacion().getValor();
        if (instalacion == null) {
            fallo(panel, "Selecciona una disciplina con instalaciones.");
            return;
        }
        boolean porEquipo = panel.getComboTipo().getTextoSeleccionado().equals("Equipo");
        Date fecha = Campos.fechaDe(panel.getFecha());
        String hora = Campos.horaDe(panel.getHora());
        int duracion = Campos.enteroDe(panel.getDuracion());
        SesionEntrenamiento sesion;
        if (porEquipo) {
            Equipo equipo = (Equipo) panel.getComboEquipo().getValor();
            if (equipo == null) {
                fallo(panel, "Selecciona un equipo.");
                return;
            }
            sesion = new SesionEntrenamiento(fecha, hora, duracion, entrenador(), instalacion, equipo);
        } else {
            DisciplinaIndividual disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
            sesion = new SesionEntrenamiento(fecha, hora, duracion, entrenador(), instalacion, disciplina);
        }
        if (!club.getGestionDeportiva().programarSesion(sesion)) {
            fallo(panel, "Sesión rechazada: revisa cruces de horario, instalación o entrenador.");
            return;
        }
        int convocados = 0;
        int rechazados = 0;
        for (Opcion elegido : panel.getListaConvocados().getSelectedValuesList()) {
            if (sesion.convocarSocio((Socio) elegido.getValor())) {
                convocados++;
            } else {
                rechazados++;
            }
        }
        String mensaje = "Sesión programada con " + convocados + " convocado(s).";
        if (rechazados > 0) {
            mensaje += " " + rechazados + " socio(s) no pudieron convocarse.";
        }
        exito(panel, mensaje);
        refrescarTodo();
    }

    // ------------------------------------------------------------------
    // Asistencia y evaluacion
    // ------------------------------------------------------------------

    private void conectarAsistencia() {
        PanelAsistencia panel = ventana.getAsistencia();
        panel.getComboEstado().cargar(lista(new String[] {"ASISTIO", "FALTO", "LLEGO TARDE"}));
        panel.getComboSesion().addActionListener(e -> cargarConvocados());
        panel.getBotonRegistrar().addActionListener(e -> registrarAsistencia());
    }

    private void cargarConvocados() {
        PanelAsistencia panel = ventana.getAsistencia();
        SesionEntrenamiento sesion = (SesionEntrenamiento) panel.getComboSesion().getValor();
        List<Opcion> opciones = new ArrayList<>();
        List<Object[]> filas = new ArrayList<>();
        if (sesion != null) {
            for (Socio socio : sesion.getConvocados()) {
                opciones.add(new Opcion(socio.getLogin(), socio));
            }
            for (Asistencia asistencia : sesion.getAsistencias()) {
                filas.add(new Object[] {asistencia.getSocio().getLogin(), asistencia.getEstado(),
                    asistencia.tieneEvaluacion() ? asistencia.getNota() : "-"});
            }
        }
        panel.getComboConvocado().cargar(opciones);
        panel.getTablaAsistencias().setDatos(new String[] {"Socio", "Estado", "Nota"}, filas);
    }

    private void refrescarAsistencia() {
        ventana.getAsistencia().getComboSesion().cargar(opcionesSesiones());
        cargarConvocados();
    }

    private void registrarAsistencia() {
        PanelAsistencia panel = ventana.getAsistencia();
        SesionEntrenamiento sesion = (SesionEntrenamiento) panel.getComboSesion().getValor();
        Socio socio = (Socio) panel.getComboConvocado().getValor();
        if (sesion == null || socio == null) {
            fallo(panel, "Elige una sesión y un convocado.");
            return;
        }
        Asistencia asistencia = new Asistencia(sesion, socio, panel.getComboEstado().getTextoSeleccionado());
        if (!sesion.registrarAsistencia(asistencia)) {
            fallo(panel, "No se pudo registrar: estado inválido, socio no convocado o asistencia ya registrada.");
            return;
        }
        exito(panel, "Asistencia guardada para " + socio.getLogin() + ".");
        refrescarTodo();
    }

    private void conectarEvaluacion() {
        PanelEvaluacion panel = ventana.getEvaluacion();
        panel.getComboSesion().addActionListener(e -> cargarAsistenciasEvaluables());
        panel.getBotonEvaluar().addActionListener(e -> evaluar());
    }

    private void cargarAsistenciasEvaluables() {
        PanelEvaluacion panel = ventana.getEvaluacion();
        SesionEntrenamiento sesion = (SesionEntrenamiento) panel.getComboSesion().getValor();
        List<Opcion> opciones = new ArrayList<>();
        List<Object[]> filas = new ArrayList<>();
        if (sesion != null) {
            for (Asistencia asistencia : sesion.getAsistencias()) {
                opciones.add(new Opcion(asistencia.getSocio().getLogin() + " (" + asistencia.getEstado() + ")", asistencia));
                if (asistencia.tieneEvaluacion()) {
                    filas.add(new Object[] {asistencia.getSocio().getLogin(), asistencia.getNota(), asistencia.getComentario()});
                }
            }
        }
        panel.getComboAsistencia().cargar(opciones);
        panel.getTablaEvaluaciones().setDatos(new String[] {"Socio", "Nota", "Comentario"}, filas);
    }

    private void refrescarEvaluacion() {
        ventana.getEvaluacion().getComboSesion().cargar(opcionesSesiones());
        cargarAsistenciasEvaluables();
    }

    private void evaluar() {
        PanelEvaluacion panel = ventana.getEvaluacion();
        Asistencia asistencia = (Asistencia) panel.getComboAsistencia().getValor();
        if (asistencia == null) {
            fallo(panel, "Primero registra la asistencia del socio.");
            return;
        }
        int nota = Campos.enteroDe(panel.getNota());
        if (!asistencia.registrarEvaluacion(nota, panel.getComentario().getText().trim())) {
            fallo(panel, "No se pudo evaluar (la nota debe estar entre 1 y 5).");
            return;
        }
        panel.getComentario().setText("");
        exito(panel, "Evaluación registrada.");
        refrescarTodo();
    }

    // ------------------------------------------------------------------
    // Habilitados
    // ------------------------------------------------------------------

    private void conectarHabilitados() {
        ventana.getHabilitados().getBotonConsultar().addActionListener(e -> consultarHabilitados());
        ventana.getHabilitados().getComboEquipo().addActionListener(e -> consultarHabilitados());
    }

    private void refrescarHabilitados() {
        List<Opcion> opciones = new ArrayList<>();
        for (Equipo equipo : club.getGestionDeportiva().getEquipos()) {
            opciones.add(new Opcion(equipo.getNombre(), equipo));
        }
        ventana.getHabilitados().getComboEquipo().cargar(opciones);
        consultarHabilitados();
    }

    private void consultarHabilitados() {
        PanelHabilitados panel = ventana.getHabilitados();
        Equipo equipo = (Equipo) panel.getComboEquipo().getValor();
        List<Object[]> filas = new ArrayList<>();
        if (equipo == null) {
            panel.getEtiquetaResumen().setText("Selecciona un equipo.");
        } else {
            panel.getEtiquetaResumen().setText("Habilitados: " + equipo.cantidadJugadoresHabilitados() + " de " + equipo.getJugadores().size()
                + (equipo.puedeJugarPartido() ? " - puede jugar." : " - no cumple el mínimo."));
            for (JugadorEquipo jugador : equipo.getJugadores()) {
                filas.add(new Object[] {jugador.getSocio().getLogin(), jugador.getPosicion(), jugador.getNumeroCamiseta(),
                    Formato.siNo(jugador.isHabilitado())});
            }
        }
        panel.getTablaJugadores().setDatos(new String[] {"Jugador", "Posición", "Camiseta", "Habilitado"}, filas);
    }

    // ------------------------------------------------------------------
    // Estadisticas de partidos de equipo
    // ------------------------------------------------------------------

    private void conectarEstadisticas() {
        PanelEstadisticaEquipo panel = ventana.getEstadisticas();
        panel.getComboPartido().addActionListener(e -> cargarJugadoresPartido());
        panel.getComboJugador().addActionListener(e -> cargarAcciones());
        panel.getBotonRegistrar().addActionListener(e -> registrarEstadistica());
    }

    private String descripcionPartido(Partido partido) {
        if (partido.esInterno()) {
            PartidoInterno interno = (PartidoInterno) partido;
            return Formato.fecha(partido.getFecha()) + " " + interno.getEquipo1().getNombre() + " vs " + interno.getEquipo2().getNombre();
        }
        PartidoCompetencia externo = (PartidoCompetencia) partido;
        return Formato.fecha(partido.getFecha()) + " " + externo.getInscripcion().getEquipo().getNombre() + " vs " + externo.getInstitucionRival();
    }

    private void refrescarEstadisticas() {
        PanelEstadisticaEquipo panel = ventana.getEstadisticas();
        List<Opcion> partidos = new ArrayList<>();
        for (Partido partido : club.getGestionDeportiva().getPartidos()) {
            partidos.add(new Opcion(descripcionPartido(partido), partido));
        }
        panel.getComboPartido().cargar(partidos);
        cargarJugadoresPartido();
    }

    private List<JugadorEquipo> jugadoresDe(Partido partido) {
        List<JugadorEquipo> jugadores = new ArrayList<>();
        if (partido.esInterno()) {
            PartidoInterno interno = (PartidoInterno) partido;
            jugadores.addAll(interno.getEquipo1().getJugadores());
            jugadores.addAll(interno.getEquipo2().getJugadores());
        } else if (partido.esCompetencia()) {
            jugadores.addAll(((PartidoCompetencia) partido).getInscripcion().getEquipo().getJugadores());
        }
        return jugadores;
    }

    private String[] accionesDe(String deporte) {
        if (deporte.equalsIgnoreCase("Futbol")) {
            return new String[] {"Gol", "Asistencia", "Tarjeta amarilla", "Tarjeta roja"};
        }
        if (deporte.equalsIgnoreCase("Baloncesto")) {
            return new String[] {"Puntos", "Rebote"};
        }
        return new String[] {"Ace", "Bloqueo"};
    }

    private void cargarJugadoresPartido() {
        PanelEstadisticaEquipo panel = ventana.getEstadisticas();
        Partido partido = (Partido) panel.getComboPartido().getValor();
        List<Opcion> jugadores = new ArrayList<>();
        List<Object[]> filas = new ArrayList<>();
        if (partido != null) {
            for (JugadorEquipo jugador : jugadoresDe(partido)) {
                jugadores.add(new Opcion(jugador.getSocio().getLogin() + " (" + jugador.getEquipo().getNombre() + ")", jugador));
            }
            for (EstadisticaJugador estadistica : partido.getEstadisticas()) {
                filas.add(new Object[] {estadistica.getJugador().getSocio().getLogin(), resumen(estadistica)});
            }
        }
        panel.getComboJugador().cargar(jugadores);
        panel.getTablaRegistradas().setDatos(new String[] {"Jugador", "Estadística"}, filas);
        cargarAcciones();
    }

    private void cargarAcciones() {
        PanelEstadisticaEquipo panel = ventana.getEstadisticas();
        JugadorEquipo jugador = (JugadorEquipo) panel.getComboJugador().getValor();
        if (jugador == null) {
            panel.getComboEstadistica().cargar(new ArrayList<Opcion>());
        } else {
            panel.getComboEstadistica().cargar(lista(accionesDe(jugador.getEquipo().getDeporte().getNombre())));
        }
    }

    private String resumen(EstadisticaJugador estadistica) {
        if (estadistica instanceof EstadisticaFutbol) {
            EstadisticaFutbol f = (EstadisticaFutbol) estadistica;
            return "Goles " + f.getGoles() + ", asistencias " + f.getAsistencias() + ", amarillas " + f.getTarjetasAmarillas()
                + ", rojas " + f.getTarjetasRojas();
        }
        if (estadistica instanceof EstadisticaBaloncesto) {
            EstadisticaBaloncesto b = (EstadisticaBaloncesto) estadistica;
            return "Puntos " + b.getPuntos() + ", rebotes " + b.getRebotes();
        }
        EstadisticaVoleibol v = (EstadisticaVoleibol) estadistica;
        return "Aces " + v.getAces() + ", bloqueos " + v.getBloqueos();
    }

    private void registrarEstadistica() {
        PanelEstadisticaEquipo panel = ventana.getEstadisticas();
        Partido partido = (Partido) panel.getComboPartido().getValor();
        JugadorEquipo jugador = (JugadorEquipo) panel.getComboJugador().getValor();
        if (partido == null || jugador == null) {
            fallo(panel, "Elige un partido y un jugador.");
            return;
        }
        String accion = panel.getComboEstadistica().getTextoSeleccionado();
        int cantidad = Campos.enteroDe(panel.getCantidad());
        String deporte = jugador.getEquipo().getDeporte().getNombre();
        EstadisticaJugador estadistica;
        if (deporte.equalsIgnoreCase("Futbol")) {
            EstadisticaFutbol futbol = new EstadisticaFutbol(jugador, partido);
            for (int i = 0; i < cantidad; i++) {
                if (accion.equals("Gol")) {
                    futbol.registrarGol();
                } else if (accion.equals("Asistencia")) {
                    futbol.registrarAsistencia();
                } else if (accion.equals("Tarjeta amarilla")) {
                    futbol.registrarAmarilla();
                } else {
                    futbol.registrarRoja();
                }
            }
            estadistica = futbol;
        } else if (deporte.equalsIgnoreCase("Baloncesto")) {
            EstadisticaBaloncesto basket = new EstadisticaBaloncesto(jugador, partido);
            if (accion.equals("Puntos")) {
                basket.agregarPuntos(cantidad);
            } else {
                for (int i = 0; i < cantidad; i++) {
                    basket.registrarRebote();
                }
            }
            estadistica = basket;
        } else {
            EstadisticaVoleibol volei = new EstadisticaVoleibol(jugador, partido);
            for (int i = 0; i < cantidad; i++) {
                if (accion.equals("Ace")) {
                    volei.registrarAce();
                } else {
                    volei.registrarBloqueo();
                }
            }
            estadistica = volei;
        }
        partido.agregarEstadistica(estadistica);
        exito(panel, "Estadística registrada para " + jugador.getSocio().getLogin() + ".");
        cargarJugadoresPartido();
    }

    // ------------------------------------------------------------------
    // Resultados de practica (alimenta el ranking ELO)
    // ------------------------------------------------------------------

    private boolean esMesa(DisciplinaIndividual disciplina) {
        return disciplina.getNombre().toLowerCase().contains("mesa");
    }

    private void conectarPractica() {
        PanelResultadoPractica panel = ventana.getPractica();
        panel.getComboDisciplina().addActionListener(e -> cargarPartidosPractica());
        panel.getComboPartido().addActionListener(e -> cargarParticipantes());
        panel.getBotonRegistrar().addActionListener(e -> registrarResultadoPractica());
    }

    private void refrescarPractica() {
        PanelResultadoPractica panel = ventana.getPractica();
        List<Opcion> disciplinas = new ArrayList<>();
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            disciplinas.add(new Opcion(disciplina.getNombre(), disciplina));
        }
        panel.getComboDisciplina().cargar(disciplinas);
        cargarPartidosPractica();
    }

    private void cargarPartidosPractica() {
        PanelResultadoPractica panel = ventana.getPractica();
        DisciplinaIndividual disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
        List<Opcion> partidos = new ArrayList<>();
        if (disciplina != null) {
            for (PartidoPractica partido : disciplina.getPartidosPractica()) {
                if (partido.getEstadisticas().isEmpty()) {
                    StringBuilder nombres = new StringBuilder();
                    for (InscripcionDisciplina inscripcion : partido.getParticipantes()) {
                        if (nombres.length() > 0) {
                            nombres.append(" vs ");
                        }
                        nombres.append(inscripcion.getTitular().getLogin());
                    }
                    partidos.add(new Opcion(Formato.fecha(partido.getFecha()) + " " + nombres, partido));
                }
            }
        }
        panel.getComboPartido().cargar(partidos);
        cargarParticipantes();
    }

    private void cargarParticipantes() {
        PanelResultadoPractica panel = ventana.getPractica();
        DisciplinaIndividual disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
        PartidoPractica partido = (PartidoPractica) panel.getComboPartido().getValor();
        List<Object[]> filas = new ArrayList<>();
        List<InscripcionDisciplina> objetos = new ArrayList<>();
        if (partido != null) {
            for (InscripcionDisciplina inscripcion : partido.getParticipantes()) {
                objetos.add(inscripcion);
                if (esMesa(disciplina)) {
                    filas.add(new Object[] {inscripcion.getTitular().getLogin(), 0, 0});
                } else {
                    filas.add(new Object[] {inscripcion.getTitular().getLogin(), 0, 0, 0, 0});
                }
            }
        }
        if (disciplina != null && esMesa(disciplina)) {
            panel.getTablaParticipantes().setDatos(new String[] {"Jugador", "Sets ganados", "Puntos totales"}, filas, objetos);
            panel.getTablaParticipantes().setColumnasEditables(1, 2);
        } else {
            panel.getTablaParticipantes().setDatos(new String[] {"Jugador", "Sets ganados", "Games ganados", "Aces", "Errores no forzados"}, filas, objetos);
            panel.getTablaParticipantes().setColumnasEditables(1, 2, 3, 4);
        }
    }

    private void registrarResultadoPractica() {
        PanelResultadoPractica panel = ventana.getPractica();
        DisciplinaIndividual disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
        PartidoPractica partido = (PartidoPractica) panel.getComboPartido().getValor();
        if (partido == null) {
            fallo(panel, "No hay partidos pendientes de resultado.");
            return;
        }
        panel.getTablaParticipantes().detenerEdicion();
        for (int fila = 0; fila < panel.getTablaParticipantes().cantidadFilas(); fila++) {
            InscripcionDisciplina inscripcion = (InscripcionDisciplina) panel.getTablaParticipantes().getObjeto(fila);
            int sets = Math.max(0, panel.getTablaParticipantes().getEntero(fila, 1));
            EstadisticaPractica estadistica;
            if (esMesa(disciplina)) {
                EstadisticaTenisMesa mesa = new EstadisticaTenisMesa(inscripcion, partido);
                for (int i = 0; i < sets; i++) {
                    mesa.registrarSetGanado();
                }
                mesa.agregarPuntos(Math.max(0, panel.getTablaParticipantes().getEntero(fila, 2)));
                estadistica = mesa;
            } else {
                EstadisticaTenisPadel raqueta = new EstadisticaTenisPadel(inscripcion, partido);
                for (int i = 0; i < sets; i++) {
                    raqueta.registrarSetGanado();
                }
                int games = Math.max(0, panel.getTablaParticipantes().getEntero(fila, 2));
                for (int i = 0; i < games; i++) {
                    raqueta.registrarGameGanado();
                }
                int aces = Math.max(0, panel.getTablaParticipantes().getEntero(fila, 3));
                for (int i = 0; i < aces; i++) {
                    raqueta.registrarAce();
                }
                int errores = Math.max(0, panel.getTablaParticipantes().getEntero(fila, 4));
                for (int i = 0; i < errores; i++) {
                    raqueta.registrarErrorNoForzado();
                }
                estadistica = raqueta;
            }
            partido.agregarEstadistica(estadistica);
        }
        partido.actualizarRankings();
        exito(panel, "Resultado registrado y ranking ELO actualizado.");
        refrescarTodo();
    }
}
