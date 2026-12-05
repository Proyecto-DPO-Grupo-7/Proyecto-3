package clubseneca.demo;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Random;
import clubseneca.comercial.ArticuloTienda;
import clubseneca.comercial.PagoMensualidad;
import clubseneca.comercial.Producto;
import clubseneca.comercial.UbicacionInventario;
import clubseneca.comercial.Venta;
import clubseneca.deportes.Categoria;
import clubseneca.deportes.Competencia;
import clubseneca.deportes.Deporte;
import clubseneca.deportes.Equipo;
import clubseneca.deportes.EstadisticaBaloncesto;
import clubseneca.deportes.EstadisticaFutbol;
import clubseneca.deportes.InscripcionCompetencia;
import clubseneca.deportes.JugadorEquipo;
import clubseneca.deportes.Partido;
import clubseneca.deportes.PartidoCompetencia;
import clubseneca.deportes.PartidoInterno;
import clubseneca.individual.Asistencia;
import clubseneca.individual.DisciplinaIndividual;
import clubseneca.individual.EstadisticaTenisMesa;
import clubseneca.individual.EstadisticaTenisPadel;
import clubseneca.individual.InscripcionDisciplina;
import clubseneca.individual.PartidoPractica;
import clubseneca.individual.SesionEntrenamiento;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.torneos.EncuentroTorneo;
import clubseneca.torneos.InscripcionTorneo;
import clubseneca.torneos.Torneo;
import clubseneca.torneos.TorneoCompetitivo;
import clubseneca.torneos.TorneoRecreativo;
import clubseneca.turnos.TurnoSemanal;
import clubseneca.usuarios.Empleado;
import clubseneca.usuarios.Socio;
import clubseneca.usuarios.Usuario;

/**
 * Datos de demostracion para probar las graficas del club. Es idempotente: si el
 * usuario demo01 ya existe no vuelve a cargar nada. Los usuarios demo tienen la
 * contrasena demo123 (demo01 ... demo24).
 */
public class DatosDemo {
    private static final String CLAVE = "demo123";

    private DatosDemo() {
    }

    public static String cargar(ClubDeportivoSeneca club) {
        if (club.getGestionUsuarios().existeLogin("demo01")) {
            return "Los datos de demostración ya estaban cargados.";
        }
        Random azar = new Random(2026);
        List<Socio> socios = crearSocios(club);
        Equipo futbolA = equipo(club, "Seneca A", "Futbol", 7, 20, "Mayores", 18, 110);
        Equipo futbolB = equipo(club, "Seneca B", "Futbol", 7, 20, "Mayores", 18, 110);
        Equipo baloncesto = equipo(club, "Seneca Basket", "Baloncesto", 5, 12, "Mayores", 18, 110);
        inscribir(club, futbolA, socios.subList(0, 8), "Delantero");
        inscribir(club, futbolB, socios.subList(8, 16), "Defensa");
        inscribir(club, baloncesto, socios.subList(16, 24), "Alero");

        int partidosEquipo = crearPartidosEquipos(club, futbolA, futbolB, baloncesto, azar);
        int practicas = crearPracticas(club, socios, azar);
        int sesiones = crearSesiones(club, futbolA, socios, azar);
        int ventas = crearVentas(club, socios, azar);
        int torneos = crearTorneos(club, futbolA, futbolB);
        crearTurnos(club);

        return "Datos de demostración cargados:\n - 24 socios (demo01 a demo24, clave " + CLAVE + ")\n - " + partidosEquipo
            + " partidos de equipo\n - " + practicas + " partidos de práctica con ranking ELO\n - " + sesiones
            + " sesiones de entrenamiento\n - " + ventas + " ventas y mensualidades\n - " + torneos + " torneos";
    }

    private static Date hace(int dias) {
        Calendar calendario = new GregorianCalendar();
        calendario.add(Calendar.DAY_OF_MONTH, -dias);
        calendario.set(Calendar.HOUR_OF_DAY, 12);
        calendario.set(Calendar.MINUTE, 0);
        calendario.set(Calendar.SECOND, 0);
        calendario.set(Calendar.MILLISECOND, 0);
        return calendario.getTime();
    }

    private static List<Socio> crearSocios(ClubDeportivoSeneca club) {
        List<Socio> socios = new ArrayList<>();
        for (int i = 1; i <= 24; i++) {
            String login = String.format("demo%02d", i);
            Socio socio = new Socio(login, CLAVE, new GregorianCalendar(1988 + i % 12, Calendar.MARCH, 1 + i % 27).getTime());
            club.getGestionUsuarios().agregarUsuario(socio);
            socios.add(socio);
        }
        return socios;
    }

    private static Equipo equipo(ClubDeportivoSeneca club, String nombre, String deporte, int minimo, int cupo, String categoria, int edadMin, int edadMax) {
        Equipo existente = club.getGestionDeportiva().buscarEquipo(nombre);
        if (existente != null) {
            return existente;
        }
        Equipo equipo = new Equipo(nombre, cupo, new Deporte(deporte, minimo), new Categoria(categoria, edadMin, edadMax));
        club.getGestionDeportiva().agregarEquipo(equipo);
        return equipo;
    }

    private static void inscribir(ClubDeportivoSeneca club, Equipo equipo, List<Socio> socios, String posicion) {
        int camiseta = 1;
        for (Socio socio : socios) {
            club.getGestionDeportiva().inscribirSocioEnEquipo(socio, equipo, posicion, camiseta++);
        }
    }

    // ------------------------------------------------------------------
    // Partidos de equipo
    // ------------------------------------------------------------------

    private static int crearPartidosEquipos(ClubDeportivoSeneca club, Equipo a, Equipo b, Equipo basket, Random azar) {
        int total = 0;
        int[][] marcadores = {{3, 1}, {0, 2}, {2, 2}, {1, 0}, {4, 3}, {1, 1}};
        for (int i = 0; i < marcadores.length; i++) {
            PartidoInterno partido = new PartidoInterno(hace(50 - i * 8), a, b);
            if (club.getGestionDeportiva().registrarPartido(partido)) {
                partido.registrarMarcador(marcadores[i][0], marcadores[i][1]);
                estadisticasFutbol(partido, a, marcadores[i][0], azar);
                estadisticasFutbol(partido, b, marcadores[i][1], azar);
                total++;
            }
        }

        Competencia copa = new Competencia("Copa Metropolitana", "Liga de Bogotá", 2026, "Todos contra todos", a.getDeporte(), a.getCategoria());
        club.getGestionDeportiva().registrarCompetencia(copa);
        InscripcionCompetencia inscripcionCopa = club.getGestionDeportiva().inscribirEquipoEnCompetencia(a, copa, hace(60), "A");
        nomina(a, inscripcionCopa);
        String[] rivales = {"Club Andes", "Real Sabana", "Atlético Norte", "Deportivo Sur"};
        int[][] resultados = {{2, 0}, {1, 3}, {2, 2}, {3, 1}};
        for (int i = 0; inscripcionCopa != null && i < rivales.length; i++) {
            PartidoCompetencia partido = new PartidoCompetencia(hace(45 - i * 9), rivales[i], "Estadio Municipal", "Fase de grupos", copa, inscripcionCopa);
            if (club.getGestionDeportiva().registrarPartido(partido)) {
                partido.registrarMarcador(resultados[i][0], resultados[i][1]);
                copa.registrarPartido(partido);
                estadisticasFutbol(partido, a, resultados[i][0], azar);
                total++;
            }
        }

        Competencia liga = new Competencia("Liga Universitaria de Baloncesto", "ASCUN", 2026, "Eliminación", basket.getDeporte(), basket.getCategoria());
        club.getGestionDeportiva().registrarCompetencia(liga);
        InscripcionCompetencia inscripcionLiga = club.getGestionDeportiva().inscribirEquipoEnCompetencia(basket, liga, hace(40), "B");
        nomina(basket, inscripcionLiga);
        int[][] puntos = {{78, 71}, {64, 70}, {82, 80}};
        String[] rivalesBasket = {"Los Cerros", "Quimbaya", "Halcones"};
        for (int i = 0; inscripcionLiga != null && i < puntos.length; i++) {
            PartidoCompetencia partido = new PartidoCompetencia(hace(30 - i * 10), rivalesBasket[i], "Coliseo Central", "Ronda " + (i + 1), liga, inscripcionLiga);
            if (club.getGestionDeportiva().registrarPartido(partido)) {
                partido.registrarMarcador(puntos[i][0], puntos[i][1]);
                liga.registrarPartido(partido);
                estadisticasBaloncesto(partido, basket, puntos[i][0], azar);
                total++;
            }
        }
        return total;
    }

    private static void nomina(Equipo equipo, InscripcionCompetencia inscripcion) {
        if (inscripcion != null) {
            for (JugadorEquipo jugador : equipo.getJugadores()) {
                inscripcion.agregarJugador(jugador);
            }
        }
    }

    private static void estadisticasFutbol(Partido partido, Equipo equipo, int goles, Random azar) {
        List<JugadorEquipo> jugadores = equipo.getJugadores();
        if (jugadores.isEmpty()) {
            return;
        }
        EstadisticaFutbol[] registro = new EstadisticaFutbol[jugadores.size()];
        for (int i = 0; i < jugadores.size(); i++) {
            registro[i] = new EstadisticaFutbol(jugadores.get(i), partido);
        }
        for (int g = 0; g < goles; g++) {
            registro[azar.nextInt(registro.length)].registrarGol();
            if (azar.nextInt(3) != 0) {
                registro[azar.nextInt(registro.length)].registrarAsistencia();
            }
        }
        for (EstadisticaFutbol estadistica : registro) {
            partido.agregarEstadistica(estadistica);
        }
    }

    private static void estadisticasBaloncesto(Partido partido, Equipo equipo, int total, Random azar) {
        List<JugadorEquipo> jugadores = equipo.getJugadores();
        EstadisticaBaloncesto[] registro = new EstadisticaBaloncesto[jugadores.size()];
        for (int i = 0; i < jugadores.size(); i++) {
            registro[i] = new EstadisticaBaloncesto(jugadores.get(i), partido);
        }
        int restante = total;
        for (int i = 0; i < registro.length; i++) {
            int aporte = i == registro.length - 1 ? restante : Math.min(restante, 4 + azar.nextInt(Math.max(1, total / 5)));
            if (aporte > 0) {
                registro[i].agregarPuntos(aporte);
            }
            restante -= aporte;
            int rebotes = azar.nextInt(7);
            for (int r = 0; r < rebotes; r++) {
                registro[i].registrarRebote();
            }
        }
        for (EstadisticaBaloncesto estadistica : registro) {
            partido.agregarEstadistica(estadistica);
        }
    }

    // ------------------------------------------------------------------
    // Partidos de practica (alimentan el ranking ELO)
    // ------------------------------------------------------------------

    private static DisciplinaIndividual disciplina(ClubDeportivoSeneca club, String nombre) {
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            if (disciplina.getNombre().equalsIgnoreCase(nombre)) {
                return disciplina;
            }
        }
        return null;
    }

    private static int crearPracticas(ClubDeportivoSeneca club, List<Socio> socios, Random azar) {
        int total = 0;
        DisciplinaIndividual tenis = disciplina(club, "Tenis");
        DisciplinaIndividual padel = disciplina(club, "Padel");
        DisciplinaIndividual mesa = disciplina(club, "Tenis de mesa");
        List<Usuario> jugadoresTenis = new ArrayList<>();
        Usuario base = club.getGestionUsuarios().buscarUsuario("socio");
        if (base != null) {
            jugadoresTenis.add(base);
        }
        for (int i = 0; i < 5; i++) {
            jugadoresTenis.add(socios.get(i));
        }
        if (tenis != null) {
            total += practicas(club, tenis, jugadoresTenis, 14, false, azar);
        }
        if (padel != null) {
            total += practicas(club, padel, new ArrayList<Usuario>(socios.subList(0, 4)), 8, false, azar);
        }
        if (mesa != null) {
            total += practicas(club, mesa, new ArrayList<Usuario>(socios.subList(6, 10)), 9, true, azar);
        }
        return total;
    }

    private static int practicas(ClubDeportivoSeneca club, DisciplinaIndividual disciplina, List<Usuario> jugadores, int cantidad, boolean mesa, Random azar) {
        List<InscripcionDisciplina> inscripciones = new ArrayList<>();
        for (Usuario jugador : jugadores) {
            InscripcionDisciplina inscripcion = club.getGestionDeportiva().buscarInscripcion(jugador, disciplina);
            if (inscripcion == null) {
                inscripcion = club.getGestionDeportiva().inscribirUsuarioEnDisciplina(jugador, disciplina, "Intermedio");
            }
            if (inscripcion != null) {
                inscripciones.add(inscripcion);
            }
        }
        int creados = 0;
        for (int i = 0; i < cantidad && inscripciones.size() >= 2; i++) {
            int uno = azar.nextInt(inscripciones.size());
            int dos = (uno + 1 + azar.nextInt(inscripciones.size() - 1)) % inscripciones.size();
            InscripcionDisciplina a = inscripciones.get(uno);
            InscripcionDisciplina b = inscripciones.get(dos);
            PartidoPractica partido = new PartidoPractica(hace(cantidad * 5 - i * 5), disciplina);
            partido.agregarParticipante(a);
            partido.agregarParticipante(b);
            if (!club.getGestionDeportiva().programarPartidoPractica(partido)) {
                continue;
            }
            boolean gana = azar.nextInt(100) < 55 + (uno < dos ? 10 : -10);
            int setsGanador = 2;
            int setsPerdedor = azar.nextInt(2);
            registrarResultado(partido, a, gana ? setsGanador : setsPerdedor, mesa, azar);
            registrarResultado(partido, b, gana ? setsPerdedor : setsGanador, mesa, azar);
            partido.actualizarRankings();
            creados++;
        }
        return creados;
    }

    private static void registrarResultado(PartidoPractica partido, InscripcionDisciplina inscripcion, int sets, boolean mesa, Random azar) {
        if (mesa) {
            EstadisticaTenisMesa estadistica = new EstadisticaTenisMesa(inscripcion, partido);
            for (int s = 0; s < sets; s++) {
                estadistica.registrarSetGanado();
            }
            estadistica.agregarPuntos(sets * 11 + azar.nextInt(14));
            partido.agregarEstadistica(estadistica);
        } else {
            EstadisticaTenisPadel estadistica = new EstadisticaTenisPadel(inscripcion, partido);
            for (int s = 0; s < sets; s++) {
                estadistica.registrarSetGanado();
            }
            int games = sets * 6 + azar.nextInt(6);
            for (int g = 0; g < games; g++) {
                estadistica.registrarGameGanado();
            }
            int aces = azar.nextInt(6);
            for (int g = 0; g < aces; g++) {
                estadistica.registrarAce();
            }
            int errores = azar.nextInt(10);
            for (int g = 0; g < errores; g++) {
                estadistica.registrarErrorNoForzado();
            }
            partido.agregarEstadistica(estadistica);
        }
    }

    // ------------------------------------------------------------------
    // Entrenamientos con asistencia
    // ------------------------------------------------------------------

    private static int crearSesiones(ClubDeportivoSeneca club, Equipo equipo, List<Socio> socios, Random azar) {
        Usuario usuario = club.getGestionUsuarios().buscarUsuario("entrenador");
        DisciplinaIndividual tenis = disciplina(club, "Tenis");
        if (usuario == null || !usuario.esEntrenador() || tenis == null || tenis.getInstalaciones().isEmpty()) {
            return 0;
        }
        clubseneca.usuarios.Entrenador entrenador = (clubseneca.usuarios.Entrenador) usuario;
        String[] estados = {"ASISTIO", "ASISTIO", "ASISTIO", "LLEGO TARDE", "FALTO"};
        int total = 0;
        for (int semana = 0; semana < 8; semana++) {
            SesionEntrenamiento sesion = new SesionEntrenamiento(hace(7 * (8 - semana)), "17:00", 90, entrenador, tenis.getInstalaciones().get(0), equipo);
            if (!club.getGestionDeportiva().programarSesion(sesion)) {
                continue;
            }
            for (Socio socio : socios.subList(0, 8)) {
                sesion.convocarSocio(socio);
            }
            for (Socio socio : socios.subList(0, 8)) {
                int pesoFalta = semana < 3 ? 1 : 0;
                String estado = estados[azar.nextInt(estados.length - 1 + pesoFalta)];
                Asistencia asistencia = new Asistencia(sesion, socio, estado);
                if (sesion.registrarAsistencia(asistencia) && !estado.equals("FALTO")) {
                    asistencia.registrarEvaluacion(2 + azar.nextInt(4), "Buen trabajo");
                }
            }
            total++;
        }
        for (int semana = 0; semana < 4; semana++) {
            SesionEntrenamiento sesion = new SesionEntrenamiento(hace(7 * (4 - semana) + 2), "09:00", 60, entrenador, tenis.getInstalaciones().get(0), tenis);
            if (!club.getGestionDeportiva().programarSesion(sesion)) {
                continue;
            }
            for (Socio socio : socios.subList(0, 5)) {
                sesion.convocarSocio(socio);
                sesion.registrarAsistencia(new Asistencia(sesion, socio, estados[azar.nextInt(estados.length)]));
            }
            total++;
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Ventas y mensualidades
    // ------------------------------------------------------------------

    private static int crearVentas(ClubDeportivoSeneca club, List<Socio> socios, Random azar) {
        UbicacionInventario bodega = null;
        for (UbicacionInventario ubicacion : club.getGestionComercial().getUbicaciones()) {
            bodega = ubicacion;
            break;
        }
        Producto pelota = club.getGestionComercial().buscarProducto("Pelota");
        if (bodega != null && pelota != null && pelota.esArticuloTienda()) {
            club.getGestionComercial().reabastecerArticulo((ArticuloTienda) pelota, bodega, 80);
        }
        String[] productos = {"Pelota", "Cafe", "Agua", "Barra"};
        int total = 0;
        for (int dia = 0; dia < 30; dia++) {
            int ventasDia = 2 + azar.nextInt(4);
            for (int v = 0; v < ventasDia; v++) {
                Socio comprador = socios.get(azar.nextInt(socios.size()));
                Venta venta = new Venta(hace(dia), comprador);
                Producto producto = club.getGestionComercial().buscarProducto(productos[azar.nextInt(productos.length)]);
                if (producto != null && venta.agregarDetalle(producto, 1 + azar.nextInt(2)) && club.getGestionComercial().registrarVenta(venta)) {
                    total++;
                }
            }
            if (dia % 3 == 0) {
                Socio pagador = socios.get(azar.nextInt(socios.size()));
                club.getGestionComercial().registrarMensualidad(new PagoMensualidad(hace(dia), 90000, pagador));
                total++;
            }
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Torneos y turnos
    // ------------------------------------------------------------------

    private static int crearTorneos(ClubDeportivoSeneca club, Equipo a, Equipo b) {
        int total = 0;
        DisciplinaIndividual tenis = disciplina(club, "Tenis");
        if (tenis != null) {
            Torneo relampago = new TorneoRecreativo("Relámpago de Tenis", hace(15), null, null, tenis, "Intermedio", false, 8, 25000);
            if (club.getGestionTorneos().agregarTorneo(relampago)) {
                List<InscripcionTorneo> inscritos = new ArrayList<>();
                for (int i = 1; i <= 4; i++) {
                    List<Usuario> jugador = new ArrayList<>();
                    jugador.add(club.getGestionUsuarios().buscarUsuario(String.format("demo%02d", i)));
                    InscripcionTorneo inscripcion = club.getGestionTorneos().inscribirIndividual(relampago, jugador, club.getGestionDeportiva(), club.getGestionTurnos());
                    if (inscripcion != null) {
                        inscritos.add(inscripcion);
                    }
                }
                if (inscritos.size() >= 2 && relampago.iniciar()) {
                    EncuentroTorneo encuentro = new EncuentroTorneo(hace(14), inscritos.get(0), inscritos.get(1));
                    if (relampago.registrarEncuentro(encuentro)) {
                        encuentro.registrarMarcador(2, 1);
                        relampago.finalizar(inscritos.get(0));
                    }
                }
                total++;
            }
        }
        Torneo copaInterna = new TorneoCompetitivo("Copa Interna de Fútbol", hace(5), a.getDeporte(), a.getCategoria(), null, null, false, 4, 120000, 0.6);
        if (club.getGestionTorneos().agregarTorneo(copaInterna)) {
            club.getGestionTorneos().inscribirEquipo(copaInterna, a);
            club.getGestionTorneos().inscribirEquipo(copaInterna, b);
            total++;
        }
        return total;
    }

    private static void crearTurnos(ClubDeportivoSeneca club) {
        Usuario entrenador = club.getGestionUsuarios().buscarUsuario("entrenador");
        Usuario fisio = club.getGestionUsuarios().buscarUsuario("fisio");
        if (entrenador instanceof Empleado) {
            club.getGestionTurnos().asignarTurno(new TurnoSemanal("LUNES", "08:00", "14:00", (Empleado) entrenador));
            club.getGestionTurnos().asignarTurno(new TurnoSemanal("MIERCOLES", "14:00", "20:00", (Empleado) entrenador));
        }
        if (fisio instanceof Empleado) {
            club.getGestionTurnos().asignarTurno(new TurnoSemanal("MARTES", "08:00", "14:00", (Empleado) fisio));
        }
    }
}
