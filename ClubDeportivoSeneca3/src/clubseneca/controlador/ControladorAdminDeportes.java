package clubseneca.controlador;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import clubseneca.deportes.Categoria;
import clubseneca.deportes.Competencia;
import clubseneca.deportes.Deporte;
import clubseneca.deportes.Equipo;
import clubseneca.deportes.InscripcionCompetencia;
import clubseneca.deportes.JugadorEquipo;
import clubseneca.deportes.Partido;
import clubseneca.deportes.PartidoCompetencia;
import clubseneca.deportes.PartidoInterno;
import clubseneca.individual.DisciplinaIndividual;
import clubseneca.individual.Instalacion;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.usuarios.Administrador;
import clubseneca.usuarios.Entrenador;
import clubseneca.usuarios.Fisioterapeuta;
import clubseneca.usuarios.InvitadoTorneo;
import clubseneca.usuarios.Socio;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.VentanaAdministrador;
import clubseneca.vista.componentes.Campos;
import clubseneca.vista.componentes.Opcion;
import clubseneca.vista.paneles.PanelAdminCompetencias;
import clubseneca.vista.paneles.PanelAdminDisciplinas;
import clubseneca.vista.paneles.PanelAdminEquipos;
import clubseneca.vista.paneles.PanelAdminPartidosInternos;
import clubseneca.vista.paneles.PanelAdminUsuarios;

/**
 * Parte del controlador del administrador dedicada a usuarios, equipos, disciplinas,
 * competencias externas y partidos internos.
 */
public class ControladorAdminDeportes extends ControladorBase {
    private static final String[] TIPOS_USUARIO = {"Socio", "Entrenador", "Fisioterapeuta", "Estudiante universidad", "Externo", "Administrador"};
    private static final String[] NIVELES = {"Principiante", "Intermedio", "Avanzado"};
    private static final String[] DEPORTES = {"Futbol", "Baloncesto", "Voleibol"};
    private static final String[] CATEGORIAS = {"Sub-13", "Sub-15", "Sub-17", "Mayores"};

    private VentanaAdministrador ventana;

    public ControladorAdminDeportes(VentanaAdministrador ventana, ClubDeportivoSeneca club, Usuario usuario) {
        super(club, usuario);
        this.ventana = ventana;

        PanelAdminUsuarios usuarios = ventana.getUsuarios();
        usuarios.getComboTipo().cargar(lista(TIPOS_USUARIO));
        usuarios.getComboNivel().cargar(lista(NIVELES));
        usuarios.getBotonRegistrar().addActionListener(e -> registrarUsuario());
        usuarios.getBotonBaja().addActionListener(e -> bajaSocio());

        PanelAdminEquipos equipos = ventana.getEquipos();
        equipos.getComboDeporte().cargar(lista(DEPORTES));
        equipos.getComboCategoria().cargar(lista(CATEGORIAS));
        equipos.getBotonCrear().addActionListener(e -> crearEquipo());
        equipos.getBotonBaja().addActionListener(e -> bajaEquipo());

        PanelAdminDisciplinas disciplinas = ventana.getDisciplinas();
        disciplinas.getBotonCrearDisciplina().addActionListener(e -> crearDisciplina());
        disciplinas.getBotonCrearInstalacion().addActionListener(e -> crearInstalacion());

        PanelAdminCompetencias competencias = ventana.getCompetencias();
        competencias.getBotonRegistrar().addActionListener(e -> registrarCompetencia());
        competencias.getBotonPartido().addActionListener(e -> registrarPartidoCompetencia());
        competencias.getComboCompetencia().addActionListener(e -> cargarInscripciones());

        ventana.getPartidosInternos().getBotonRegistrar().addActionListener(e -> registrarPartidoInterno());
    }

    public void refrescar() {
        refrescarUsuarios();
        refrescarEquipos();
        refrescarDisciplinas();
        refrescarCompetencias();
        refrescarPartidosInternos();
    }

    // ------------------------------------------------------------------
    // Usuarios
    // ------------------------------------------------------------------

    private void refrescarUsuarios() {
        List<Object[]> filas = new ArrayList<>();
        List<Usuario> objetos = new ArrayList<>();
        List<Usuario> ordenados = new ArrayList<>(club.getGestionUsuarios().getUsuarios());
        java.util.Collections.sort(ordenados, (x, y) -> x.getLogin().compareToIgnoreCase(y.getLogin()));
        for (Usuario actual : ordenados) {
            String estado = "Activo";
            if (actual.esSocio() && !((Socio) actual).isActivo()) {
                estado = "De baja";
            }
            filas.add(new Object[] {actual.getLogin(), Formato.tipoUsuario(actual), detalleUsuario(actual), estado});
            objetos.add(actual);
        }
        ventana.getUsuarios().getTablaUsuarios().setDatos(new String[] {"Login", "Tipo", "Detalle", "Estado"}, filas, objetos);
    }

    private String detalleUsuario(Usuario actual) {
        if (actual.esSocio()) {
            Socio socio = (Socio) actual;
            return "Edad " + socio.calcularEdad() + " · " + Formato.decimal(socio.getPuntosFidelidad()) + " puntos";
        }
        if (actual.esEmpleado()) {
            return "Código de descuento " + ((clubseneca.usuarios.Empleado) actual).getCodigoDescuento();
        }
        if (actual.esInvitadoTorneo()) {
            InvitadoTorneo invitado = (InvitadoTorneo) actual;
            return invitado.getTipo() + " · nivel " + invitado.getNivel();
        }
        return "Acceso total";
    }

    private void registrarUsuario() {
        PanelAdminUsuarios panel = ventana.getUsuarios();
        String login = panel.getCampoLogin().getText().trim();
        String clave = new String(panel.getCampoClave().getPassword());
        if (vacio(login) || vacio(clave)) {
            fallo(panel, "Escribe el login y la contraseña.");
            return;
        }
        if (club.getGestionUsuarios().existeLogin(login)) {
            fallo(panel, "Ese login ya existe.");
            return;
        }
        String tipo = panel.getComboTipo().getTextoSeleccionado();
        Usuario nuevo;
        if (tipo.equals("Socio")) {
            nuevo = new Socio(login, clave, Campos.fechaDe(panel.getFechaNacimiento()));
        } else if (tipo.equals("Entrenador") || tipo.equals("Fisioterapeuta")) {
            String codigo = panel.getCampoCodigo().getText().trim();
            if (vacio(codigo)) {
                fallo(panel, "Escribe el código de descuento del empleado.");
                return;
            }
            nuevo = tipo.equals("Entrenador") ? new Entrenador(login, clave, codigo) : new Fisioterapeuta(login, clave, codigo);
        } else if (tipo.equals("Administrador")) {
            nuevo = new Administrador(login, clave);
        } else {
            InvitadoTorneo invitado = new InvitadoTorneo(login, clave, tipo.equals("Externo") ? "EXTERNO" : "ESTUDIANTE", "Principiante");
            if (!invitado.cambiarNivel(panel.getComboNivel().getTextoSeleccionado())) {
                fallo(panel, "Nivel inválido.");
                return;
            }
            nuevo = invitado;
        }
        if (!club.getGestionUsuarios().agregarUsuario(nuevo)) {
            fallo(panel, "No se pudo registrar el usuario.");
            return;
        }
        panel.getCampoLogin().setText("");
        panel.getCampoClave().setText("");
        panel.getCampoCodigo().setText("");
        exito(panel, "Usuario " + login + " registrado.");
        refrescarUsuarios();
    }

    private void bajaSocio() {
        PanelAdminUsuarios panel = ventana.getUsuarios();
        Object seleccionado = panel.getTablaUsuarios().getSeleccionado();
        if (seleccionado == null || !((Usuario) seleccionado).esSocio()) {
            fallo(panel, "Selecciona un socio en la tabla.");
            return;
        }
        if (!club.getGestionUsuarios().darDeBajaSocio(((Usuario) seleccionado).getLogin())) {
            fallo(panel, "No se pudo dar de baja al socio.");
            return;
        }
        exito(panel, "Socio dado de baja.");
        refrescarUsuarios();
    }

    // ------------------------------------------------------------------
    // Equipos
    // ------------------------------------------------------------------

    private void refrescarEquipos() {
        List<Object[]> filas = new ArrayList<>();
        List<Equipo> objetos = new ArrayList<>();
        for (Equipo equipo : club.getGestionDeportiva().getEquipos()) {
            filas.add(new Object[] {equipo.getNombre(), equipo.getDeporte().getNombre(), equipo.getCategoria().getNombre(),
                equipo.getJugadores().size(), equipo.cantidadJugadoresHabilitados(), equipo.isActivo() ? "Activo" : "De baja"});
            objetos.add(equipo);
        }
        ventana.getEquipos().getTablaEquipos().setDatos(new String[] {"Equipo", "Deporte", "Categoría", "Jugadores", "Habilitados", "Estado"}, filas, objetos);
    }

    private void crearEquipo() {
        PanelAdminEquipos panel = ventana.getEquipos();
        String nombre = panel.getCampoNombre().getText().trim();
        if (vacio(nombre)) {
            fallo(panel, "Escribe el nombre del equipo.");
            return;
        }
        String deporte = panel.getComboDeporte().getTextoSeleccionado();
        int minimo = 6;
        if (deporte.equalsIgnoreCase("Futbol")) {
            minimo = 7;
        } else if (deporte.equalsIgnoreCase("Baloncesto")) {
            minimo = 5;
        }
        String categoria = panel.getComboCategoria().getTextoSeleccionado();
        int minEdad = 0;
        int maxEdad = 110;
        if (categoria.equals("Sub-13")) {
            maxEdad = 12;
        } else if (categoria.equals("Sub-15")) {
            minEdad = 13;
            maxEdad = 14;
        } else if (categoria.equals("Sub-17")) {
            minEdad = 15;
            maxEdad = 16;
        } else {
            minEdad = 17;
        }
        int cupo = Campos.enteroDe(panel.getCupo());
        if (cupo < minimo) {
            fallo(panel, "El cupo mínimo para " + deporte + " es " + minimo + ".");
            return;
        }
        Equipo equipo = new Equipo(nombre, cupo, new Deporte(deporte, minimo), new Categoria(categoria, minEdad, maxEdad));
        if (!club.getGestionDeportiva().agregarEquipo(equipo)) {
            fallo(panel, "Ya existe un equipo con ese nombre.");
            return;
        }
        panel.getCampoNombre().setText("");
        exito(panel, "Equipo " + nombre + " creado.");
        refrescarEquipos();
        refrescarPartidosInternos();
        refrescarCompetencias();
    }

    private void bajaEquipo() {
        PanelAdminEquipos panel = ventana.getEquipos();
        Equipo equipo = (Equipo) panel.getTablaEquipos().getSeleccionado();
        if (equipo == null) {
            fallo(panel, "Selecciona un equipo en la tabla.");
            return;
        }
        equipo.darDeBaja();
        exito(panel, "Equipo " + equipo.getNombre() + " dado de baja.");
        refrescarEquipos();
    }

    // ------------------------------------------------------------------
    // Disciplinas e instalaciones
    // ------------------------------------------------------------------

    private void refrescarDisciplinas() {
        PanelAdminDisciplinas panel = ventana.getDisciplinas();
        List<Opcion> opciones = new ArrayList<>();
        List<Object[]> filas = new ArrayList<>();
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            opciones.add(new Opcion(disciplina.getNombre(), disciplina));
            for (Instalacion instalacion : disciplina.getInstalaciones()) {
                filas.add(new Object[] {disciplina.getNombre(), instalacion.getNombre(), instalacion.getCapacidadMaxima(),
                    Formato.siNo(instalacion.isTechada())});
            }
        }
        panel.getComboDisciplina().cargar(opciones);
        panel.getTablaInstalaciones().setDatos(new String[] {"Disciplina", "Instalación", "Capacidad", "Cubierta"}, filas);
    }

    private void crearDisciplina() {
        PanelAdminDisciplinas panel = ventana.getDisciplinas();
        String nombre = panel.getCampoDisciplina().getText().trim();
        if (vacio(nombre)) {
            fallo(panel, "Escribe el nombre de la disciplina.");
            return;
        }
        for (DisciplinaIndividual existente : club.getGestionDeportiva().getDisciplinas()) {
            if (existente.getNombre().equalsIgnoreCase(nombre)) {
                fallo(panel, "Esa disciplina ya existe.");
                return;
            }
        }
        club.getGestionDeportiva().agregarDisciplina(new DisciplinaIndividual(nombre, Campos.enteroDe(panel.getMaxSimultaneas())));
        panel.getCampoDisciplina().setText("");
        exito(panel, "Disciplina " + nombre + " creada.");
        refrescarDisciplinas();
    }

    private void crearInstalacion() {
        PanelAdminDisciplinas panel = ventana.getDisciplinas();
        DisciplinaIndividual disciplina = (DisciplinaIndividual) panel.getComboDisciplina().getValor();
        String nombre = panel.getCampoInstalacion().getText().trim();
        if (disciplina == null || vacio(nombre)) {
            fallo(panel, "Elige la disciplina y escribe el nombre de la instalación.");
            return;
        }
        disciplina.agregarInstalacion(new Instalacion(nombre, Campos.enteroDe(panel.getCapacidad()), panel.getTechada().isSelected(), disciplina));
        panel.getCampoInstalacion().setText("");
        exito(panel, "Instalación " + nombre + " creada en " + disciplina.getNombre() + ".");
        refrescarDisciplinas();
    }

    // ------------------------------------------------------------------
    // Competencias externas
    // ------------------------------------------------------------------

    private void refrescarCompetencias() {
        PanelAdminCompetencias panel = ventana.getCompetencias();
        List<Opcion> equipos = new ArrayList<>();
        for (Equipo equipo : club.getGestionDeportiva().getEquipos()) {
            if (equipo.isActivo()) {
                equipos.add(new Opcion(equipo.getNombre(), equipo));
            }
        }
        panel.getComboEquipo().cargar(equipos);
        List<Opcion> competencias = new ArrayList<>();
        List<Object[]> filas = new ArrayList<>();
        for (Competencia competencia : club.getGestionDeportiva().getCompetencias()) {
            competencias.add(new Opcion(competencia.getNombre() + " " + competencia.getAnio(), competencia));
            if (competencia.getPartidos().isEmpty()) {
                filas.add(new Object[] {competencia.getNombre(), competencia.getAnio(), competencia.getInscripciones().size(), "-", "-", "-"});
            }
            for (PartidoCompetencia partido : competencia.getPartidos()) {
                filas.add(new Object[] {competencia.getNombre(), competencia.getAnio(), competencia.getInscripciones().size(),
                    partido.getInscripcion().getEquipo().getNombre() + " vs " + partido.getInstitucionRival(), partido.getFase(),
                    partido.getMarcadorEquipo1() + " - " + partido.getMarcadorEquipo2()});
            }
        }
        panel.getComboCompetencia().cargar(competencias);
        panel.getTablaCompetencias().setDatos(new String[] {"Competencia", "Año", "Equipos", "Partido", "Fase", "Marcador"}, filas);
        cargarInscripciones();
    }

    private void cargarInscripciones() {
        PanelAdminCompetencias panel = ventana.getCompetencias();
        Competencia competencia = (Competencia) panel.getComboCompetencia().getValor();
        List<Opcion> opciones = new ArrayList<>();
        if (competencia != null) {
            for (InscripcionCompetencia inscripcion : competencia.getInscripciones()) {
                opciones.add(new Opcion(inscripcion.getEquipo().getNombre() + " (grupo " + inscripcion.getGrupo() + ")", inscripcion));
            }
        }
        panel.getComboInscripcion().cargar(opciones);
    }

    private void registrarCompetencia() {
        PanelAdminCompetencias panel = ventana.getCompetencias();
        Equipo equipo = (Equipo) panel.getComboEquipo().getValor();
        String nombre = panel.getCampoNombre().getText().trim();
        String organizador = panel.getCampoOrganizador().getText().trim();
        String formato = panel.getCampoFormato().getText().trim();
        if (equipo == null || vacio(nombre) || vacio(organizador) || vacio(formato)) {
            fallo(panel, "Completa equipo, nombre, organizador y formato.");
            return;
        }
        Competencia competencia = new Competencia(nombre, organizador, Campos.enteroDe(panel.getAnio()), formato, equipo.getDeporte(), equipo.getCategoria());
        club.getGestionDeportiva().registrarCompetencia(competencia);
        String grupo = panel.getCampoGrupo().getText().trim();
        InscripcionCompetencia inscripcion = club.getGestionDeportiva().inscribirEquipoEnCompetencia(equipo, competencia, new Date(), vacio(grupo) ? "A" : grupo);
        if (inscripcion == null) {
            exito(panel, "Competencia registrada, pero el equipo no cumple los habilitados mínimos para inscribirse.");
        } else {
            // la nómina de la competencia se arma con los jugadores habilitados del equipo
            for (JugadorEquipo jugador : equipo.getJugadores()) {
                inscripcion.agregarJugador(jugador);
            }
            exito(panel, "Competencia registrada y equipo inscrito con " + inscripcion.cantidadJugadoresHabilitados() + " jugador(es) en la nómina.");
        }
        refrescarCompetencias();
    }

    private void registrarPartidoCompetencia() {
        PanelAdminCompetencias panel = ventana.getCompetencias();
        Competencia competencia = (Competencia) panel.getComboCompetencia().getValor();
        InscripcionCompetencia inscripcion = (InscripcionCompetencia) panel.getComboInscripcion().getValor();
        String rival = panel.getCampoRival().getText().trim();
        if (competencia == null || inscripcion == null || vacio(rival)) {
            fallo(panel, "Elige competencia y equipo inscrito, y escribe la institución rival.");
            return;
        }
        PartidoCompetencia partido = new PartidoCompetencia(Campos.fechaDe(panel.getFecha()), rival, panel.getCampoEscenario().getText().trim(),
            panel.getCampoFase().getText().trim(), competencia, inscripcion);
        if (!club.getGestionDeportiva().registrarPartido(partido)) {
            fallo(panel, "Partido rechazado: no hay jugadores habilitados suficientes.");
            return;
        }
        partido.registrarMarcador(Campos.enteroDe(panel.getMarcadorPropio()), Campos.enteroDe(panel.getMarcadorRival()));
        competencia.registrarPartido(partido);
        exito(panel, "Partido externo registrado.");
        refrescarCompetencias();
    }

    // ------------------------------------------------------------------
    // Partidos internos
    // ------------------------------------------------------------------

    private void refrescarPartidosInternos() {
        PanelAdminPartidosInternos panel = ventana.getPartidosInternos();
        List<Opcion> equipos = new ArrayList<>();
        for (Equipo equipo : club.getGestionDeportiva().getEquipos()) {
            if (equipo.isActivo()) {
                equipos.add(new Opcion(equipo.getNombre() + " - " + equipo.getDeporte().getNombre() + " " + equipo.getCategoria().getNombre(), equipo));
            }
        }
        panel.getComboEquipo1().cargar(equipos);
        panel.getComboEquipo2().cargar(equipos);
        List<Object[]> filas = new ArrayList<>();
        for (Partido partido : club.getGestionDeportiva().getPartidos()) {
            if (partido.esInterno()) {
                PartidoInterno interno = (PartidoInterno) partido;
                filas.add(new Object[] {Formato.fecha(partido.getFecha()), interno.getEquipo1().getNombre(), interno.getEquipo2().getNombre(),
                    partido.getMarcadorEquipo1() + " - " + partido.getMarcadorEquipo2()});
            }
        }
        panel.getTablaPartidos().setDatos(new String[] {"Fecha", "Equipo 1", "Equipo 2", "Marcador"}, filas);
    }

    private void registrarPartidoInterno() {
        PanelAdminPartidosInternos panel = ventana.getPartidosInternos();
        Equipo uno = (Equipo) panel.getComboEquipo1().getValor();
        Equipo dos = (Equipo) panel.getComboEquipo2().getValor();
        if (uno == null || dos == null || uno == dos) {
            fallo(panel, "Elige dos equipos distintos.");
            return;
        }
        PartidoInterno partido = new PartidoInterno(Campos.fechaDe(panel.getFecha()), uno, dos);
        if (!club.getGestionDeportiva().registrarPartido(partido)) {
            fallo(panel, "Partido rechazado: revisa deporte, categoría y jugadores habilitados.");
            return;
        }
        partido.registrarMarcador(Campos.enteroDe(panel.getMarcador1()), Campos.enteroDe(panel.getMarcador2()));
        exito(panel, "Partido interno registrado.");
        refrescarPartidosInternos();
    }
}
