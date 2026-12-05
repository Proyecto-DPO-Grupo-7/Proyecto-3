package clubseneca.controlador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.JLabel;
import clubseneca.deportes.Equipo;
import clubseneca.deportes.EstadisticaBaloncesto;
import clubseneca.deportes.EstadisticaFutbol;
import clubseneca.deportes.EstadisticaJugador;
import clubseneca.deportes.EstadisticaVoleibol;
import clubseneca.deportes.JugadorEquipo;
import clubseneca.deportes.Partido;
import clubseneca.deportes.PartidoCompetencia;
import clubseneca.deportes.PartidoInterno;
import clubseneca.individual.DisciplinaIndividual;
import clubseneca.individual.InscripcionDisciplina;
import clubseneca.individual.Instalacion;
import clubseneca.individual.PartidoPractica;
import clubseneca.individual.Reserva;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.torneos.BonoDescuento;
import clubseneca.torneos.InscripcionTorneo;
import clubseneca.torneos.Torneo;
import clubseneca.usuarios.InvitadoTorneo;
import clubseneca.usuarios.Socio;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.VentanaSocio;
import clubseneca.vista.componentes.Campos;
import clubseneca.vista.componentes.Opcion;
import clubseneca.vista.componentes.TablaDatos;
import clubseneca.vista.paneles.PanelAcceso;
import clubseneca.vista.paneles.PanelBonos;
import clubseneca.vista.paneles.PanelDisciplinas;
import clubseneca.vista.paneles.PanelEquipos;
import clubseneca.vista.paneles.PanelMisReservas;
import clubseneca.vista.paneles.PanelPracticas;
import clubseneca.vista.paneles.PanelRanking;
import clubseneca.vista.paneles.PanelReservar;
import clubseneca.vista.paneles.PanelResultados;

/**
 * Controlador de la ventana del socio (y del participante invitado a torneos).
 * Traduce los clics de la interfaz en llamadas a la logica de dominio del club.
 */
public class ControladorSocio extends ControladorBase {
    private VentanaSocio ventana;
    private ControladorCompra compra;
    private ControladorTorneosUsuario torneos;
    private ControladorTorneosUsuario inscripcion;
    private ControladorGraficas graficas;
    private JLabel resumenDisciplinas;
    private JLabel resumenReservas;
    private JLabel resumenTorneos;
    private JLabel resumenRanking;
    private JLabel resumenBonos;

    public ControladorSocio(VentanaSocio ventana, ClubDeportivoSeneca club, Usuario usuario) {
        super(club, usuario);
        this.ventana = ventana;
        configurarSesion(ventana);

        compra = new ControladorCompra(ventana.getCompra(), club, usuario);
        torneos = new ControladorTorneosUsuario(ventana.getTorneos(), club, usuario);
        inscripcion = new ControladorTorneosUsuario(ventana.getInscripcion(), club, usuario);

        if (ventana.isInvitado()) {
            resumenTorneos = ventana.getInicio().agregarTarjeta("Torneos", "Consulta e inscríbete en torneos", VentanaSocio.TORNEOS);
            resumenBonos = ventana.getInicio().agregarTarjeta("Bonos", "Descuentos ganados en torneos", VentanaSocio.BONOS);
            ventana.getInicio().agregarTarjeta("Tienda y cafetería", "Compra con tus bonos", VentanaSocio.TIENDA);
        } else {
            resumenDisciplinas = ventana.getInicio().agregarTarjeta("Mis disciplinas", "Consulta tus inscripciones", VentanaSocio.DISCIPLINAS);
            resumenReservas = ventana.getInicio().agregarTarjeta("Reservas", "Consulta tus instalaciones", VentanaSocio.MIS_RESERVAS);
            resumenTorneos = ventana.getInicio().agregarTarjeta("Torneos", "Consulta tus competencias", VentanaSocio.TORNEOS);
            resumenRanking = ventana.getInicio().agregarTarjeta("Ranking", "Revisa tu posición", VentanaSocio.RANKING);
            resumenBonos = ventana.getInicio().agregarTarjeta("Bonos y puntos", "Tus puntos de fidelidad", VentanaSocio.BONOS);
            ventana.getInicio().agregarTarjeta("Mis gráficas", "Resultados y evolución", VentanaSocio.GRAFICAS);
            graficas = new ControladorGraficas(ventana.getGraficas(), club, usuario);
            conectarDisciplinas();
            conectarReservar();
            conectarPracticas();
            conectarEquipos();
            conectarAcceso();
            conectarRanking();
        }
        ventana.setAlMostrarSeccion(nombre -> refrescarTodo());
        refrescarTodo();
    }

    private Socio socio() {
        return (Socio) usuario;
    }

    private void refrescarTodo() {
        compra.refrescar();
        torneos.refrescar();
        inscripcion.refrescar();
        refrescarBonos();
        if (!ventana.isInvitado()) {
            refrescarDisciplinas();
            refrescarReservar();
            refrescarPracticas();
            refrescarEquipos();
            refrescarMisReservas();
            refrescarAcceso();
            refrescarResultados();
            refrescarRanking();
            graficas.refrescar();
        }
        refrescarInicio();
    }

    private void refrescarInicio() {
        int torneosInscritos = 0;
        for (Torneo torneo : club.getGestionTorneos().getTorneos()) {
            for (InscripcionTorneo actual : torneo.getInscripciones()) {
                if (actual.contieneJugador(usuario)) {
                    torneosInscritos++;
                }
            }
        }
        resumenTorneos.setText(torneosInscritos + " inscripción(es) en torneos");
        if (ventana.isInvitado()) {
            resumenBonos.setText(bonosDisponibles() + " bono(s) disponible(s)");
            return;
        }
        int inscripciones = 0;
        double mejor = 0;
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            InscripcionDisciplina actual = club.getGestionDeportiva().buscarInscripcion(usuario, disciplina);
            if (actual != null) {
                inscripciones++;
                mejor = Math.max(mejor, actual.getRankingElo());
            }
        }
        int reservas = 0;
        for (Reserva reserva : club.getGestionDeportiva().getReservas()) {
            if (reserva.getSocio() != null && reserva.getSocio().getLogin().equals(usuario.getLogin())) {
                reservas++;
            }
        }
        resumenDisciplinas.setText(inscripciones + " disciplina(s)");
        resumenReservas.setText(reservas + " reserva(s)");
        resumenRanking.setText(inscripciones == 0 ? "Sin ranking aún" : "Mejor ELO: " + Formato.decimal(mejor));
        resumenBonos.setText(Formato.decimal(socio().getPuntosFidelidad()) + " puntos · " + bonosDisponibles() + " bono(s)");
    }

    private int bonosDisponibles() {
        int cantidad = 0;
        for (BonoDescuento bono : listaBonos()) {
            if (!bono.isUsado()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private List<BonoDescuento> listaBonos() {
        if (usuario.esSocio()) {
            return socio().getBonos();
        }
        return ((InvitadoTorneo) usuario).getBonos();
    }

    // ------------------------------------------------------------------
    // Bonos y puntos
    // ------------------------------------------------------------------

    private void refrescarBonos() {
        PanelBonos panel = ventana.getBonos();
        if (usuario.esSocio()) {
            panel.getEtiquetaPuntos().setText("Puntos de fidelidad: " + Formato.decimal(socio().getPuntosFidelidad()));
        } else {
            panel.getEtiquetaPuntos().setText("Participante invitado (" + ((InvitadoTorneo) usuario).getTipo() + ")");
        }
        List<Object[]> filas = new ArrayList<>();
        for (BonoDescuento bono : listaBonos()) {
            filas.add(new Object[] {bono.getNombreTorneo(), Formato.dinero(bono.getValor()), bono.isUsado() ? "Usado" : "Disponible"});
        }
        panel.getTablaBonos().setDatos(new String[] {"Torneo que lo otorgó", "Valor", "Estado"}, filas);
    }

    // ------------------------------------------------------------------
    // Disciplinas
    // ------------------------------------------------------------------

    private void conectarDisciplinas() {
        ventana.getDisciplinas().getComboNivel().cargar(lista(new String[] {"Principiante", "Intermedio", "Avanzado"}));
        ventana.getDisciplinas().getBotonInscribir().addActionListener(e -> inscribirDisciplina());
    }

    private List<Opcion> opcionesDisciplinas() {
        List<Opcion> opciones = new ArrayList<>();
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            opciones.add(new Opcion(disciplina.getNombre(), disciplina));
        }
        return opciones;
    }

    private void refrescarDisciplinas() {
        PanelDisciplinas panel = ventana.getDisciplinas();
        panel.getComboDisciplina().cargar(opcionesDisciplinas());
        List<Object[]> propias = new ArrayList<>();
        List<Object[]> todas = new ArrayList<>();
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            InscripcionDisciplina actual = club.getGestionDeportiva().buscarInscripcion(usuario, disciplina);
            if (actual != null) {
                propias.add(new Object[] {disciplina.getNombre(), actual.getNivel(), Formato.decimal(actual.getRankingElo())});
            }
            todas.add(new Object[] {disciplina.getNombre(), disciplina.getInstalaciones().size(), disciplina.getInscripciones().size(),
                disciplina.getMaxInstalacionesSimultaneas()});
        }
        panel.getTablaMisInscripciones().setDatos(new String[] {"Disciplina", "Nivel", "Ranking ELO"}, propias);
        panel.getTablaDisciplinas().setDatos(new String[] {"Disciplina", "Instalaciones", "Inscritos", "Máx. simultáneas"}, todas);
    }

    private void inscribirDisciplina() {
        PanelDisciplinas panel = ventana.getDisciplinas();
        DisciplinaIndividual disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
        if (disciplina == null) {
            fallo(panel, "No hay disciplinas disponibles.");
            return;
        }
        InscripcionDisciplina resultado = club.getGestionDeportiva().inscribirUsuarioEnDisciplina(usuario, disciplina,
            panel.getComboNivel().getTextoSeleccionado());
        if (resultado == null) {
            fallo(panel, "Inscripción rechazada: ya estás inscrito o el nivel no es válido.");
            return;
        }
        exito(panel, "Inscripción registrada en " + disciplina.getNombre() + ".");
        refrescarTodo();
    }

    // ------------------------------------------------------------------
    // Reservas
    // ------------------------------------------------------------------

    private void conectarReservar() {
        PanelReservar panel = ventana.getReservar();
        panel.getComboModalidad().cargar(lista(new String[] {"Sencillos", "Dobles"}));
        panel.getComboDisciplina().addActionListener(e -> cargarInstalaciones(panel.getComboDisciplina().getValor(), panel.getComboInstalacion()));
        panel.getBotonReservar().addActionListener(e -> reservar());
    }

    private void cargarInstalaciones(Object disciplinaSeleccionada, clubseneca.vista.componentes.ComboOpciones combo) {
        List<Opcion> opciones = new ArrayList<>();
        if (disciplinaSeleccionada != null) {
            for (Instalacion instalacion : ((DisciplinaIndividual) disciplinaSeleccionada).getInstalaciones()) {
                opciones.add(new Opcion(instalacion.getNombre() + " (cap. " + instalacion.getCapacidadMaxima() + ")", instalacion));
            }
        }
        combo.cargar(opciones);
    }

    private void refrescarReservar() {
        PanelReservar panel = ventana.getReservar();
        panel.getComboDisciplina().cargar(opcionesDisciplinas());
        cargarInstalaciones(panel.getComboDisciplina().getValor(), panel.getComboInstalacion());
        cargarTablaReservas(panel.getTablaReservas());
    }

    private void cargarTablaReservas(TablaDatos tabla) {
        List<Object[]> filas = new ArrayList<>();
        for (Reserva reserva : club.getGestionDeportiva().getReservas()) {
            if (reserva.getSocio() != null && reserva.getSocio().getLogin().equals(usuario.getLogin())) {
                filas.add(new Object[] {reserva.getInstalacion().getNombre(), reserva.getInstalacion().getDisciplina().getNombre(),
                    Formato.fecha(reserva.getFecha()), reserva.getHoraInicio(), reserva.getHoraFin(),
                    reserva.getCantidadJugadores(), reserva.getModalidad()});
            }
        }
        tabla.setDatos(new String[] {"Instalación", "Disciplina", "Fecha", "Inicio", "Fin", "Jugadores", "Modalidad"}, filas);
    }

    private void reservar() {
        PanelReservar panel = ventana.getReservar();
        Instalacion instalacion = (Instalacion) panel.getComboInstalacion().getValor();
        if (instalacion == null) {
            fallo(panel, "Selecciona una instalación.");
            return;
        }
        String inicio = Campos.horaDe(panel.getHoraInicio());
        String fin = Campos.horaDe(panel.getHoraFin());
        if (fin.compareTo(inicio) <= 0) {
            fallo(panel, "La hora final debe ser posterior a la inicial.");
            return;
        }
        Reserva reserva = club.getGestionDeportiva().reservarInstalacion(socio(), instalacion, Campos.fechaDe(panel.getFecha()),
            inicio, fin, Campos.enteroDe(panel.getCantidadJugadores()), panel.getComboModalidad().getTextoSeleccionado());
        if (reserva == null) {
            fallo(panel, "Reserva rechazada: verifica inscripción, capacidad, horario, modalidad y disponibilidad.");
            return;
        }
        exito(panel, "Reserva realizada en " + instalacion.getNombre() + ".");
        refrescarTodo();
    }

    // ------------------------------------------------------------------
    // Partidos de practica
    // ------------------------------------------------------------------

    private void conectarPracticas() {
        PanelPracticas panel = ventana.getPracticas();
        panel.getComboDisciplina().addActionListener(e -> cargarRivales());
        panel.getBotonProgramar().addActionListener(e -> programarPractica());
    }

    private void cargarRivales() {
        PanelPracticas panel = ventana.getPracticas();
        DisciplinaIndividual disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
        List<Opcion> opciones = new ArrayList<>();
        if (disciplina != null) {
            for (InscripcionDisciplina inscripcion : disciplina.getInscripciones()) {
                if (!inscripcion.getTitular().getLogin().equals(usuario.getLogin())) {
                    opciones.add(new Opcion(inscripcion.getTitular().getLogin() + " - " + inscripcion.getNivel(), inscripcion));
                }
            }
        }
        panel.getComboRival().cargar(opciones);
    }

    private void refrescarPracticas() {
        PanelPracticas panel = ventana.getPracticas();
        panel.getComboDisciplina().cargar(opcionesDisciplinas());
        cargarRivales();
        cargarTablaPracticas(panel.getTablaPartidos());
    }

    private void cargarTablaPracticas(TablaDatos tabla) {
        List<Object[]> filas = new ArrayList<>();
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            for (PartidoPractica partido : disciplina.getPartidosPractica()) {
                boolean participa = false;
                StringBuilder nombres = new StringBuilder();
                for (InscripcionDisciplina inscripcion : partido.getParticipantes()) {
                    if (inscripcion.getTitular().getLogin().equals(usuario.getLogin())) {
                        participa = true;
                    }
                    if (nombres.length() > 0) {
                        nombres.append(" vs ");
                    }
                    nombres.append(inscripcion.getTitular().getLogin());
                }
                if (participa) {
                    filas.add(new Object[] {disciplina.getNombre(), Formato.fecha(partido.getFecha()), nombres.toString(),
                        partido.getEstadisticas().size() >= 2 ? "Resultado registrado" : "Pendiente"});
                }
            }
        }
        tabla.setDatos(new String[] {"Disciplina", "Fecha", "Participantes", "Estado"}, filas);
    }

    private void programarPractica() {
        PanelPracticas panel = ventana.getPracticas();
        DisciplinaIndividual disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
        InscripcionDisciplina rival = (InscripcionDisciplina) panel.getComboRival().getValor();
        if (disciplina == null || rival == null) {
            fallo(panel, "Elige la disciplina y al otro participante.");
            return;
        }
        InscripcionDisciplina propia = club.getGestionDeportiva().buscarInscripcion(usuario, disciplina);
        if (propia == null) {
            fallo(panel, "Primero debes estar inscrito en la disciplina.");
            return;
        }
        PartidoPractica partido = new PartidoPractica(Campos.fechaDe(panel.getFecha()), disciplina);
        partido.agregarParticipante(propia);
        partido.agregarParticipante(rival);
        if (!club.getGestionDeportiva().programarPartidoPractica(partido)) {
            fallo(panel, "Partido rechazado por modalidad o por niveles incompatibles.");
            return;
        }
        exito(panel, "Partido programado contra " + rival.getTitular().getLogin() + ".");
        refrescarTodo();
    }

    // ------------------------------------------------------------------
    // Equipos
    // ------------------------------------------------------------------

    private void conectarEquipos() {
        ventana.getEquipos().getBotonInscribir().addActionListener(e -> inscribirEquipo());
    }

    private void refrescarEquipos() {
        PanelEquipos panel = ventana.getEquipos();
        List<Opcion> opciones = new ArrayList<>();
        List<Object[]> todos = new ArrayList<>();
        List<Object[]> propios = new ArrayList<>();
        for (Equipo equipo : club.getGestionDeportiva().getEquipos()) {
            opciones.add(new Opcion(equipo.getNombre() + " - " + equipo.getDeporte().getNombre(), equipo));
            todos.add(new Object[] {equipo.getNombre(), equipo.getDeporte().getNombre(), equipo.getCategoria().getNombre(),
                equipo.getJugadores().size(), equipo.cantidadJugadoresHabilitados(), equipo.isActivo() ? "Activo" : "De baja"});
            JugadorEquipo jugador = equipo.buscarJugador(socio());
            if (jugador != null) {
                propios.add(new Object[] {equipo.getNombre(), jugador.getPosicion(), jugador.getNumeroCamiseta(),
                    Formato.siNo(jugador.isHabilitado())});
            }
        }
        panel.getComboEquipo().cargar(opciones);
        panel.getTablaEquipos().setDatos(new String[] {"Equipo", "Deporte", "Categoría", "Jugadores", "Habilitados", "Estado"}, todos);
        panel.getTablaMisEquipos().setDatos(new String[] {"Equipo", "Posición", "Camiseta", "Habilitado"}, propios);
    }

    private void inscribirEquipo() {
        PanelEquipos panel = ventana.getEquipos();
        Equipo equipo = (Equipo) panel.getComboEquipo().getValor();
        String posicion = panel.getCampoPosicion().getText().trim();
        if (equipo == null) {
            fallo(panel, "No hay equipos disponibles.");
            return;
        }
        if (vacio(posicion)) {
            fallo(panel, "Escribe tu posición.");
            return;
        }
        if (!club.getGestionDeportiva().inscribirSocioEnEquipo(socio(), equipo, posicion, Campos.enteroDe(panel.getNumeroCamiseta()))) {
            fallo(panel, "Inscripción rechazada por edad, cupo, camiseta ocupada o porque ya juegas ese deporte.");
            return;
        }
        exito(panel, "Quedaste inscrito en " + equipo.getNombre() + ".");
        refrescarTodo();
    }

    // ------------------------------------------------------------------
    // Mis reservas y partidos / Acceso
    // ------------------------------------------------------------------

    private void refrescarMisReservas() {
        PanelMisReservas panel = ventana.getMisReservas();
        cargarTablaReservas(panel.getTablaReservas());
        cargarTablaPracticas(panel.getTablaPartidos());
    }

    private void conectarAcceso() {
        PanelAcceso panel = ventana.getAcceso();
        panel.getComboDisciplina().addActionListener(e -> cargarInstalaciones(panel.getComboDisciplina().getValor(), panel.getComboInstalacion()));
        panel.getBotonConsultar().addActionListener(e -> consultarAcceso());
    }

    private void refrescarAcceso() {
        PanelAcceso panel = ventana.getAcceso();
        panel.getComboDisciplina().cargar(opcionesDisciplinas());
        cargarInstalaciones(panel.getComboDisciplina().getValor(), panel.getComboInstalacion());
    }

    private void consultarAcceso() {
        PanelAcceso panel = ventana.getAcceso();
        Instalacion instalacion = (Instalacion) panel.getComboInstalacion().getValor();
        if (instalacion == null) {
            fallo(panel, "Selecciona una instalación.");
            return;
        }
        socio().setTieneBebidaCaliente(panel.getBebidaCaliente().isSelected());
        if (club.getGestionDeportiva().puedeUsarInstalacion(socio(), instalacion)) {
            panel.getEtiquetaResultado().setText("Acceso permitido a " + instalacion.getNombre());
            panel.getEtiquetaResultado().setForeground(clubseneca.vista.componentes.EstiloGUI.VERDE);
        } else {
            panel.getEtiquetaResultado().setText("Acceso denegado por seguridad en " + instalacion.getNombre());
            panel.getEtiquetaResultado().setForeground(clubseneca.vista.componentes.EstiloGUI.ROJO);
        }
        guardar();
    }

    // ------------------------------------------------------------------
    // Resultados y ranking
    // ------------------------------------------------------------------

    private boolean participa(Partido partido) {
        if (partido.esInterno()) {
            PartidoInterno interno = (PartidoInterno) partido;
            return interno.getEquipo1().buscarJugador(socio()) != null || interno.getEquipo2().buscarJugador(socio()) != null;
        }
        if (partido.esCompetencia()) {
            return ((PartidoCompetencia) partido).getInscripcion().getEquipo().buscarJugador(socio()) != null;
        }
        return false;
    }

    private void refrescarResultados() {
        PanelResultados panel = ventana.getResultados();
        List<Object[]> partidos = new ArrayList<>();
        List<Object[]> estadisticas = new ArrayList<>();
        for (Partido partido : club.getGestionDeportiva().getPartidos()) {
            if (!participa(partido)) {
                continue;
            }
            String tipo = "Interno";
            String detalle = "";
            if (partido.esInterno()) {
                PartidoInterno interno = (PartidoInterno) partido;
                detalle = interno.getEquipo1().getNombre() + " vs " + interno.getEquipo2().getNombre();
            } else {
                PartidoCompetencia externo = (PartidoCompetencia) partido;
                tipo = "Competencia: " + externo.getCompetencia().getNombre();
                detalle = externo.getInscripcion().getEquipo().getNombre() + " vs " + externo.getInstitucionRival();
            }
            partidos.add(new Object[] {Formato.fecha(partido.getFecha()), tipo, detalle,
                partido.getMarcadorEquipo1() + " - " + partido.getMarcadorEquipo2()});
            for (EstadisticaJugador estadistica : partido.getEstadisticas()) {
                if (estadistica.getJugador().getSocio().getLogin().equals(usuario.getLogin())) {
                    estadisticas.add(new Object[] {Formato.fecha(partido.getFecha()), detalle, describir(estadistica)});
                }
            }
        }
        panel.getTablaPartidos().setDatos(new String[] {"Fecha", "Tipo", "Encuentro", "Marcador"}, partidos);
        panel.getTablaEstadisticas().setDatos(new String[] {"Fecha", "Partido", "Estadística"}, estadisticas);
    }

    private String describir(EstadisticaJugador estadistica) {
        if (estadistica instanceof EstadisticaFutbol) {
            EstadisticaFutbol f = (EstadisticaFutbol) estadistica;
            return "Goles " + f.getGoles() + ", asistencias " + f.getAsistencias() + ", amarillas " + f.getTarjetasAmarillas()
                + ", rojas " + f.getTarjetasRojas();
        }
        if (estadistica instanceof EstadisticaBaloncesto) {
            EstadisticaBaloncesto b = (EstadisticaBaloncesto) estadistica;
            return "Puntos " + b.getPuntos() + ", rebotes " + b.getRebotes();
        }
        if (estadistica instanceof EstadisticaVoleibol) {
            EstadisticaVoleibol v = (EstadisticaVoleibol) estadistica;
            return "Aces " + v.getAces() + ", bloqueos " + v.getBloqueos();
        }
        return estadistica.getClass().getSimpleName();
    }

    private void conectarRanking() {
        ventana.getRanking().getComboDisciplina().addActionListener(e -> cargarClasificacion());
    }

    private void refrescarRanking() {
        PanelRanking panel = ventana.getRanking();
        panel.getComboDisciplina().cargar(opcionesDisciplinas());
        List<Object[]> filas = new ArrayList<>();
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            InscripcionDisciplina propia = club.getGestionDeportiva().buscarInscripcion(usuario, disciplina);
            if (propia != null) {
                int posicion = 1;
                for (InscripcionDisciplina otra : disciplina.getInscripciones()) {
                    if (otra.getRankingElo() > propia.getRankingElo()) {
                        posicion++;
                    }
                }
                filas.add(new Object[] {disciplina.getNombre(), propia.getNivel(), Formato.decimal(propia.getRankingElo()),
                    posicion + " de " + disciplina.getInscripciones().size()});
            }
        }
        panel.getTablaMiRanking().setDatos(new String[] {"Disciplina", "Nivel", "ELO", "Posición"}, filas);
        cargarClasificacion();
    }

    private void cargarClasificacion() {
        PanelRanking panel = ventana.getRanking();
        DisciplinaIndividual disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
        List<Object[]> filas = new ArrayList<>();
        if (disciplina != null) {
            List<InscripcionDisciplina> lista = disciplina.getInscripciones();
            Collections.sort(lista, new Comparator<InscripcionDisciplina>() {
                public int compare(InscripcionDisciplina a, InscripcionDisciplina b) {
                    return Double.compare(b.getRankingElo(), a.getRankingElo());
                }
            });
            int posicion = 1;
            for (InscripcionDisciplina inscripcion : lista) {
                filas.add(new Object[] {posicion++, inscripcion.getTitular().getLogin(), inscripcion.getNivel(),
                    Formato.decimal(inscripcion.getRankingElo())});
            }
        }
        panel.getTablaClasificacion().setDatos(new String[] {"#", "Jugador", "Nivel", "ELO"}, filas);
    }
}
