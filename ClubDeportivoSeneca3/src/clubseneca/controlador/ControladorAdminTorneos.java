package clubseneca.controlador;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import clubseneca.deportes.Categoria;
import clubseneca.deportes.Deporte;
import clubseneca.deportes.Equipo;
import clubseneca.individual.DisciplinaIndividual;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.torneos.EncuentroTorneo;
import clubseneca.torneos.EquipoInvitadoTorneo;
import clubseneca.torneos.InscripcionTorneo;
import clubseneca.torneos.Torneo;
import clubseneca.torneos.TorneoCompetitivo;
import clubseneca.torneos.TorneoRecreativo;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.VentanaAdministrador;
import clubseneca.vista.componentes.Campos;
import clubseneca.vista.componentes.Opcion;
import clubseneca.vista.paneles.PanelAdminCrearTorneo;
import clubseneca.vista.paneles.PanelAdminGestionTorneo;

/** Parte del controlador del administrador dedicada a crear y gestionar torneos. */
public class ControladorAdminTorneos extends ControladorBase {
    private static final String COLECTIVO = "Deporte de conjunto";
    private static final String INDIVIDUAL = "Disciplina individual";

    private VentanaAdministrador ventana;

    public ControladorAdminTorneos(VentanaAdministrador ventana, ClubDeportivoSeneca club, Usuario usuario) {
        super(club, usuario);
        this.ventana = ventana;

        PanelAdminCrearTorneo crear = ventana.getCrearTorneo();
        crear.getComboClase().cargar(lista(new String[] {COLECTIVO, INDIVIDUAL}));
        crear.getComboNivel().cargar(lista(new String[] {"Principiante", "Intermedio", "Avanzado"}));
        crear.getComboModalidad().cargar(lista(new String[] {"Sencillos", "Dobles"}));
        crear.getComboTipo().cargar(lista(new String[] {"Recreativo", "Competitivo"}));
        crear.getBotonCrear().addActionListener(e -> crearTorneo());

        PanelAdminGestionTorneo gestion = ventana.getGestionTorneo();
        gestion.getTablaTorneos().getTabla().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccionado();
            }
        });
        gestion.getBotonDestacar().addActionListener(e -> destacar());
        gestion.getBotonInscribirEquipo().addActionListener(e -> inscribirEquipo());
        gestion.getBotonInscribirInvitado().addActionListener(e -> inscribirInvitado());
        gestion.getBotonRetirar().addActionListener(e -> retirar());
        gestion.getBotonLiberar().addActionListener(e -> liberar());
        gestion.getBotonIniciar().addActionListener(e -> iniciar());
        gestion.getBotonEncuentro().addActionListener(e -> programarEncuentro());
        gestion.getBotonMarcador().addActionListener(e -> registrarMarcador());
        gestion.getBotonPosicion().addActionListener(e -> registrarPosicion());
        gestion.getBotonFinalizar().addActionListener(e -> finalizar());
    }

    public void refrescar() {
        refrescarCrear();
        refrescarGestion();
    }

    // ------------------------------------------------------------------
    // Crear torneo
    // ------------------------------------------------------------------

    private void refrescarCrear() {
        PanelAdminCrearTorneo panel = ventana.getCrearTorneo();
        List<Opcion> equipos = new ArrayList<>();
        for (Equipo equipo : club.getGestionDeportiva().getEquipos()) {
            equipos.add(new Opcion(equipo.getNombre() + " (" + equipo.getDeporte().getNombre() + " " + equipo.getCategoria().getNombre() + ")", equipo));
        }
        panel.getComboEquipoReferencia().cargar(equipos);
        List<Opcion> disciplinas = new ArrayList<>();
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            disciplinas.add(new Opcion(disciplina.getNombre(), disciplina));
        }
        panel.getComboDisciplina().cargar(disciplinas);
    }

    private void crearTorneo() {
        PanelAdminCrearTorneo panel = ventana.getCrearTorneo();
        String nombre = panel.getCampoNombre().getText().trim();
        if (vacio(nombre)) {
            fallo(panel, "Escribe el nombre del torneo.");
            return;
        }
        Deporte deporte = null;
        Categoria categoria = null;
        DisciplinaIndividual disciplina = null;
        String nivel = null;
        boolean dobles = false;
        if (panel.getComboClase().getTextoSeleccionado().equals(COLECTIVO)) {
            Equipo referencia = (Equipo) panel.getComboEquipoReferencia().getValor();
            if (referencia == null) {
                fallo(panel, "Primero crea un equipo de ese deporte y categoría para usarlo de referencia.");
                return;
            }
            deporte = referencia.getDeporte();
            categoria = referencia.getCategoria();
        } else {
            disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
            if (disciplina == null) {
                fallo(panel, "Selecciona una disciplina.");
                return;
            }
            nivel = panel.getComboNivel().getTextoSeleccionado();
            dobles = panel.getComboModalidad().getTextoSeleccionado().equals("Dobles");
        }
        Date fecha = Campos.fechaDe(panel.getFecha());
        int cupos = Campos.enteroDe(panel.getCupos());
        Torneo torneo;
        if (panel.getComboTipo().getTextoSeleccionado().equals("Recreativo")) {
            torneo = new TorneoRecreativo(nombre, fecha, deporte, categoria, disciplina, nivel, dobles, cupos, Campos.decimalDe(panel.getValorBono()));
        } else {
            torneo = new TorneoCompetitivo(nombre, fecha, deporte, categoria, disciplina, nivel, dobles, cupos,
                Campos.decimalDe(panel.getTarifa()), Campos.decimalDe(panel.getPorcentajePremio()) / 100);
        }
        if (!club.getGestionTorneos().agregarTorneo(torneo)) {
            fallo(panel, "Torneo rechazado: revisa que el nombre sea único y los datos válidos.");
            return;
        }
        panel.getCampoNombre().setText("");
        exito(panel, "Torneo creado; cupos preferenciales: " + torneo.getCuposPreferenciales() + ".");
        refrescarGestion();
    }

    // ------------------------------------------------------------------
    // Gestionar torneos
    // ------------------------------------------------------------------

    private Torneo seleccionado() {
        return (Torneo) ventana.getGestionTorneo().getTablaTorneos().getSeleccionado();
    }

    private void refrescarGestion() {
        PanelAdminGestionTorneo panel = ventana.getGestionTorneo();
        Object anterior = panel.getTablaTorneos().getSeleccionado();
        List<Object[]> filas = new ArrayList<>();
        List<Torneo> torneos = club.getGestionTorneos().getTorneos();
        int indiceAnterior = -1;
        for (int i = 0; i < torneos.size(); i++) {
            Torneo torneo = torneos.get(i);
            if (torneo == anterior) {
                indiceAnterior = i;
            }
            filas.add(new Object[] {torneo.getNombre(), torneo.getTipo(), torneo.getEstado(), Formato.fecha(torneo.getFecha()),
                Formato.clase(torneo), torneo.getCuposOcupados() + "/" + torneo.getCupos()});
        }
        panel.getTablaTorneos().setDatos(new String[] {"Torneo", "Tipo", "Estado", "Fecha", "Clase", "Cupos"}, filas, torneos);
        List<Opcion> equipos = new ArrayList<>();
        for (Equipo equipo : club.getGestionDeportiva().getEquipos()) {
            if (equipo.isActivo()) {
                equipos.add(new Opcion(equipo.getNombre(), equipo));
            }
        }
        panel.getComboEquipo().cargar(equipos);
        if (indiceAnterior >= 0) {
            panel.getTablaTorneos().getTabla().setRowSelectionInterval(indiceAnterior, indiceAnterior);
        }
        mostrarSeleccionado();
    }

    private void mostrarSeleccionado() {
        PanelAdminGestionTorneo panel = ventana.getGestionTorneo();
        Torneo torneo = seleccionado();
        panel.getAreaDetalle().setText(Formato.detalleTorneo(torneo));
        panel.getAreaDetalle().setCaretPosition(0);
        List<Opcion> participantes = new ArrayList<>();
        List<Object[]> filas = new ArrayList<>();
        if (torneo != null) {
            for (InscripcionTorneo inscripcion : torneo.getInscripciones()) {
                participantes.add(new Opcion(inscripcion.getIdentificador(), inscripcion));
            }
            for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
                filas.add(new Object[] {Formato.fecha(encuentro.getFecha()), encuentro.getPrimero().getIdentificador(),
                    encuentro.getSegundo().getIdentificador(),
                    encuentro.isFinalizado() ? encuentro.getMarcadorPrimero() + " - " + encuentro.getMarcadorSegundo() : "Pendiente"});
            }
        }
        panel.getComboParticipante1().cargar(participantes);
        panel.getComboParticipante2().cargar(participantes);
        panel.getTablaEncuentros().setDatos(new String[] {"Fecha", "Participante 1", "Participante 2", "Resultado"}, filas);
    }

    private Torneo exigirTorneo() {
        Torneo torneo = seleccionado();
        if (torneo == null) {
            fallo(ventana.getGestionTorneo(), "Selecciona un torneo en la tabla.");
        }
        return torneo;
    }

    private String identificadorElegido() {
        PanelAdminGestionTorneo panel = ventana.getGestionTorneo();
        String escrito = panel.getCampoIdentificador().getText().trim();
        if (!vacio(escrito)) {
            return escrito;
        }
        InscripcionTorneo elegida = (InscripcionTorneo) panel.getComboParticipante1().getValor();
        return elegida == null ? "" : elegida.getIdentificador();
    }

    private void terminar(String mensaje) {
        exito(ventana.getGestionTorneo(), mensaje);
        refrescarGestion();
    }

    private void destacar() {
        Torneo torneo = exigirTorneo();
        if (torneo == null) {
            return;
        }
        if (!torneo.registrarDestacado(identificadorElegido())) {
            fallo(ventana.getGestionTorneo(), "No fue posible registrar el destacado (identificador, estado o cupos preferenciales).");
            return;
        }
        terminar("Clasificación destacada registrada.");
    }

    private void inscribirEquipo() {
        Torneo torneo = exigirTorneo();
        if (torneo == null) {
            return;
        }
        Equipo equipo = (Equipo) ventana.getGestionTorneo().getComboEquipo().getValor();
        if (torneo.isIndividual() || equipo == null) {
            fallo(ventana.getGestionTorneo(), "Elige un torneo colectivo y un equipo del club.");
            return;
        }
        InscripcionTorneo inscripcion = club.getGestionTorneos().inscribirEquipo(torneo, equipo);
        if (inscripcion == null) {
            fallo(ventana.getGestionTorneo(), "Inscripción rechazada por deporte, categoría, cupos o jugadores habilitados.");
            return;
        }
        terminar("Equipo inscrito; tarifa: " + Formato.dinero(inscripcion.getTarifa()) + ".");
    }

    private void inscribirInvitado() {
        PanelAdminGestionTorneo panel = ventana.getGestionTorneo();
        Torneo torneo = exigirTorneo();
        if (torneo == null) {
            return;
        }
        String texto = panel.getCampoIdentificador().getText().trim();
        int separador = texto.indexOf(':');
        if (torneo.isIndividual() || separador <= 0) {
            fallo(panel, "Elige un torneo colectivo y escribe: Nombre del equipo: login1, login2, ...");
            return;
        }
        EquipoInvitadoTorneo invitado = new EquipoInvitadoTorneo(texto.substring(0, separador).trim(), torneo.getDeporte(), torneo.getCategoria());
        for (String login : texto.substring(separador + 1).split(",")) {
            Usuario jugador = club.getGestionUsuarios().buscarUsuario(login.trim());
            if (jugador == null || !invitado.agregarJugador(jugador)) {
                fallo(panel, "Jugador inválido o duplicado: " + login.trim());
                return;
            }
        }
        InscripcionTorneo inscripcion = club.getGestionTorneos().inscribirEquipoInvitado(torneo, invitado);
        if (inscripcion == null) {
            fallo(panel, "Inscripción rechazada por cupos, mínimo de jugadores o condiciones del torneo.");
            return;
        }
        panel.getCampoIdentificador().setText("");
        terminar("Equipo invitado inscrito; tarifa: " + Formato.dinero(inscripcion.getTarifa()) + ".");
    }

    private void retirar() {
        Torneo torneo = exigirTorneo();
        if (torneo == null) {
            return;
        }
        if (!club.getGestionTorneos().retirar(torneo, identificadorElegido())) {
            fallo(ventana.getGestionTorneo(), "No se pudo retirar: el torneo ya inició o el identificador no existe.");
            return;
        }
        terminar("Inscripción retirada; el cupo quedó libre.");
    }

    private void liberar() {
        Torneo torneo = exigirTorneo();
        if (torneo == null) {
            return;
        }
        if (!torneo.liberarPreferenciales()) {
            fallo(ventana.getGestionTorneo(), "No se pueden liberar los cupos después del inicio.");
            return;
        }
        terminar("Cupos preferenciales vacantes liberados como regulares.");
    }

    private void iniciar() {
        Torneo torneo = exigirTorneo();
        if (torneo == null) {
            return;
        }
        if (!torneo.iniciar()) {
            fallo(ventana.getGestionTorneo(), "Se necesitan al menos dos inscripciones y que el torneo esté en inscripción.");
            return;
        }
        terminar("Torneo en curso.");
    }

    private void programarEncuentro() {
        PanelAdminGestionTorneo panel = ventana.getGestionTorneo();
        Torneo torneo = exigirTorneo();
        InscripcionTorneo uno = (InscripcionTorneo) panel.getComboParticipante1().getValor();
        InscripcionTorneo dos = (InscripcionTorneo) panel.getComboParticipante2().getValor();
        if (torneo == null) {
            return;
        }
        if (uno == null || dos == null || uno == dos) {
            fallo(panel, "Elige dos participantes distintos.");
            return;
        }
        if (!torneo.registrarEncuentro(new EncuentroTorneo(Campos.fechaDe(panel.getFechaEncuentro()), uno, dos))) {
            fallo(panel, "El torneo no ha iniciado o los participantes no son válidos.");
            return;
        }
        terminar("Encuentro programado.");
    }

    private void registrarMarcador() {
        PanelAdminGestionTorneo panel = ventana.getGestionTorneo();
        Torneo torneo = exigirTorneo();
        if (torneo == null) {
            return;
        }
        InscripcionTorneo uno = (InscripcionTorneo) panel.getComboParticipante1().getValor();
        InscripcionTorneo dos = (InscripcionTorneo) panel.getComboParticipante2().getValor();
        for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
            boolean directo = encuentro.getPrimero() == uno && encuentro.getSegundo() == dos;
            boolean inverso = encuentro.getPrimero() == dos && encuentro.getSegundo() == uno;
            if ((directo || inverso) && !encuentro.isFinalizado()) {
                int a = Campos.enteroDe(panel.getMarcador1());
                int b = Campos.enteroDe(panel.getMarcador2());
                if (!(directo ? encuentro.registrarMarcador(a, b) : encuentro.registrarMarcador(b, a))) {
                    fallo(panel, "Marcador inválido o ya registrado.");
                    return;
                }
                terminar("Marcador guardado.");
                return;
            }
        }
        fallo(panel, "No hay un encuentro pendiente entre esos dos participantes.");
    }

    private void registrarPosicion() {
        PanelAdminGestionTorneo panel = ventana.getGestionTorneo();
        Torneo torneo = exigirTorneo();
        if (torneo == null) {
            return;
        }
        if (!torneo.registrarPosicion(identificadorElegido(), Campos.enteroDe(panel.getPosicion()))) {
            fallo(panel, "Posición inválida, ya ocupada o participante inexistente.");
            return;
        }
        terminar("Posición registrada.");
    }

    private void finalizar() {
        PanelAdminGestionTorneo panel = ventana.getGestionTorneo();
        Torneo torneo = exigirTorneo();
        if (torneo == null) {
            return;
        }
        InscripcionTorneo ganador = (InscripcionTorneo) panel.getComboParticipante1().getValor();
        if (ganador == null) {
            fallo(panel, "Elige al ganador en «Participante 1».");
            return;
        }
        if (!torneo.finalizar(ganador)) {
            fallo(panel, "No se pudo finalizar: revisa encuentros pendientes y el estado del torneo.");
            return;
        }
        String mensaje = "Torneo finalizado; ganador: " + ganador.getIdentificador() + ".";
        if (torneo instanceof TorneoCompetitivo) {
            TorneoCompetitivo competitivo = (TorneoCompetitivo) torneo;
            mensaje += " Recaudo " + Formato.dinero(competitivo.getTotalRecaudado()) + ", premio " + Formato.dinero(competitivo.getPremioEfectivo()) + ".";
        } else {
            mensaje += " Los bonos de los socios ganadores quedaron guardados.";
        }
        terminar(mensaje);
    }
}
