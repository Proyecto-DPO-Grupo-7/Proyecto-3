package clubseneca.pruebasunitarias;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Map;
import clubseneca.comercial.ArticuloTienda;
import clubseneca.comercial.Bebida;
import clubseneca.comercial.PagoMensualidad;
import clubseneca.comercial.UbicacionInventario;
import clubseneca.comercial.Venta;
import clubseneca.deportes.Categoria;
import clubseneca.deportes.Deporte;
import clubseneca.deportes.Equipo;
import clubseneca.deportes.EstadisticaFutbol;
import clubseneca.deportes.PartidoInterno;
import clubseneca.estadisticas.ServicioEstadisticas;
import clubseneca.estadisticas.SerieTemporal;
import clubseneca.individual.Asistencia;
import clubseneca.individual.DisciplinaIndividual;
import clubseneca.individual.EstadisticaTenisPadel;
import clubseneca.individual.InscripcionDisciplina;
import clubseneca.individual.Instalacion;
import clubseneca.individual.PartidoPractica;
import clubseneca.individual.SesionEntrenamiento;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.usuarios.Entrenador;
import clubseneca.usuarios.Socio;

public class PruebasEstadisticasTest {
    private ClubDeportivoSeneca club;
    private ServicioEstadisticas servicio;
    private Equipo equipoA;
    private Equipo equipoB;
    private Socio[] jugadores;
    private DisciplinaIndividual tenis;
    private Instalacion cancha;

    private Date dia(int anio, int mes, int dia) {
        return new GregorianCalendar(anio, mes, dia, 12, 0).getTime();
    }

    @BeforeEach
    public void preparar() {
        club = new ClubDeportivoSeneca();
        servicio = new ServicioEstadisticas(club);
        Deporte futbol = new Deporte("Futbol", 2);
        Categoria mayores = new Categoria("Mayores", 18, 99);
        equipoA = new Equipo("A", 10, futbol, mayores);
        equipoB = new Equipo("B", 10, futbol, mayores);
        club.getGestionDeportiva().agregarEquipo(equipoA);
        club.getGestionDeportiva().agregarEquipo(equipoB);
        jugadores = new Socio[4];
        for (int i = 0; i < 4; i++) {
            jugadores[i] = new Socio("j" + i, "clave", new GregorianCalendar(1995, 0, 1).getTime());
            club.getGestionUsuarios().agregarUsuario(jugadores[i]);
        }
        club.getGestionDeportiva().inscribirSocioEnEquipo(jugadores[0], equipoA, "Delantero", 9);
        club.getGestionDeportiva().inscribirSocioEnEquipo(jugadores[1], equipoA, "Defensa", 4);
        club.getGestionDeportiva().inscribirSocioEnEquipo(jugadores[2], equipoB, "Delantero", 9);
        club.getGestionDeportiva().inscribirSocioEnEquipo(jugadores[3], equipoB, "Defensa", 4);
        tenis = new DisciplinaIndividual("Tenis", 2);
        cancha = new Instalacion("Cancha 1", 4, false, tenis);
        tenis.agregarInstalacion(cancha);
        club.getGestionDeportiva().agregarDisciplina(tenis);
    }

    private PartidoInterno partido(Date fecha, int golesA, int golesB) {
        PartidoInterno partido = new PartidoInterno(fecha, equipoA, equipoB);
        assertTrue(club.getGestionDeportiva().registrarPartido(partido));
        partido.registrarMarcador(golesA, golesB);
        return partido;
    }

    @Test
    public void distribucionDeResultadosCuentaVictoriasDerrotasYEmpates() {
        partido(dia(2026, 0, 5), 2, 1);
        partido(dia(2026, 0, 12), 0, 3);
        partido(dia(2026, 0, 19), 1, 1);
        partido(dia(2026, 0, 26), 4, 0);
        Map<String, Integer> resultado = servicio.distribucionResultadosEquipo(equipoA, ServicioEstadisticas.TODOS, null);
        assertEquals(2, (int) resultado.get(ServicioEstadisticas.VICTORIAS));
        assertEquals(1, (int) resultado.get(ServicioEstadisticas.DERROTAS));
        assertEquals(1, (int) resultado.get(ServicioEstadisticas.EMPATES));
        Map<String, Integer> rival = servicio.distribucionResultadosEquipo(equipoB, ServicioEstadisticas.TODOS, null);
        assertEquals(1, (int) rival.get(ServicioEstadisticas.VICTORIAS));
        assertEquals(2, (int) rival.get(ServicioEstadisticas.DERROTAS));
    }

    @Test
    public void elFiltroDeFechaDescartaPartidosAnteriores() {
        partido(dia(2026, 0, 5), 2, 1);
        partido(dia(2026, 2, 5), 0, 1);
        Map<String, Integer> resultado = servicio.distribucionResultadosEquipo(equipoA, ServicioEstadisticas.TODOS, dia(2026, 1, 1));
        assertEquals(0, (int) resultado.get(ServicioEstadisticas.VICTORIAS));
        assertEquals(1, (int) resultado.get(ServicioEstadisticas.DERROTAS));
    }

    @Test
    public void desempenoPorJugadorSumaGolesYIncluyeJugadoresSinRegistros() {
        PartidoInterno primero = partido(dia(2026, 0, 5), 2, 0);
        EstadisticaFutbol estadistica = new EstadisticaFutbol(equipoA.buscarJugador(jugadores[0]), primero);
        estadistica.registrarGol();
        estadistica.registrarGol();
        primero.agregarEstadistica(estadistica);
        Map<String, Integer> goles = servicio.desempenoPorJugador(equipoA, "Goles", ServicioEstadisticas.TODOS, null);
        assertEquals(2, (int) goles.get("j0"));
        assertEquals(0, (int) goles.get("j1"));
        assertEquals(4, servicio.estadisticasDisponibles(equipoA).size());
    }

    @Test
    public void ingresosPorDiaUsanSubtotalSinImpuestos() {
        UbicacionInventario bodega = new UbicacionInventario("Bodega");
        club.getGestionComercial().agregarUbicacion(bodega);
        ArticuloTienda pelota = new ArticuloTienda("Pelota", 10000, "Deportes");
        club.getGestionComercial().agregarProducto(pelota);
        club.getGestionComercial().reabastecerArticulo(pelota, bodega, 10);
        Bebida cafe = new Bebida("Cafe", 5000, true);
        club.getGestionComercial().agregarProducto(cafe);
        Date lunes = dia(2026, 0, 5);
        Venta tienda = new Venta(lunes, jugadores[0]);
        tienda.agregarDetalle(pelota, 2);
        assertTrue(club.getGestionComercial().registrarVenta(tienda));
        Venta cafeteria = new Venta(dia(2026, 0, 6), jugadores[1]);
        cafeteria.agregarDetalle(cafe, 1);
        assertTrue(club.getGestionComercial().registrarVenta(cafeteria));
        club.getGestionComercial().registrarMensualidad(new PagoMensualidad(dia(2026, 0, 7), 90000, jugadores[2]));

        double[] tiendaPorDia = servicio.ingresosPorDia("tienda", lunes, 5);
        assertEquals(5, tiendaPorDia.length);
        assertEquals(20000, tiendaPorDia[0], 0.01);
        assertEquals(0, tiendaPorDia[1], 0.01);
        assertEquals(5000, servicio.ingresosPorDia("cafeteria", lunes, 5)[1], 0.01);
        assertEquals(90000, servicio.ingresosPorDia("mensualidades", lunes, 5)[2], 0.01);
    }

    @Test
    public void evolucionDelRankingReplicaLaRegla() {
        InscripcionDisciplina a = club.getGestionDeportiva().inscribirUsuarioEnDisciplina(jugadores[0], tenis, "Intermedio");
        InscripcionDisciplina b = club.getGestionDeportiva().inscribirUsuarioEnDisciplina(jugadores[1], tenis, "Intermedio");
        int[][] sets = {{2, 0}, {1, 2}, {2, 1}};
        for (int i = 0; i < sets.length; i++) {
            PartidoPractica partido = new PartidoPractica(dia(2026, 0, 5 + 7 * i), tenis);
            partido.agregarParticipante(a);
            partido.agregarParticipante(b);
            assertTrue(club.getGestionDeportiva().programarPartidoPractica(partido));
            EstadisticaTenisPadel ea = new EstadisticaTenisPadel(a, partido);
            EstadisticaTenisPadel eb = new EstadisticaTenisPadel(b, partido);
            for (int s = 0; s < sets[i][0]; s++) {
                ea.registrarSetGanado();
            }
            for (int s = 0; s < sets[i][1]; s++) {
                eb.registrarSetGanado();
            }
            partido.agregarEstadistica(ea);
            partido.agregarEstadistica(eb);
            partido.actualizarRankings();
        }
        SerieTemporal serie = servicio.evolucionRanking(jugadores[0], tenis, false);
        assertFalse(serie.estaVacia());
        // punto inicial (1000) + un punto por partido: gana, pierde, gana
        assertEquals(4, serie.tamanio());
        assertEquals(1000.0, serie.getValores().get(0), 0.01);
        assertEquals(1010.0, serie.getValores().get(1), 0.01);
        assertEquals(1000.0, serie.getValores().get(2), 0.01);
        assertEquals(1010.0, serie.getValores().get(3), 0.01);
        assertEquals(a.getRankingElo(), serie.getValores().get(3), 0.01);
    }

    @Test
    public void asistenciaSemanalCalculaElPorcentajeDeAsistentes() {
        Entrenador entrenador = new Entrenador("entrenador", "clave", "ENT");
        club.getGestionUsuarios().agregarUsuario(entrenador);
        SesionEntrenamiento sesion = new SesionEntrenamiento(dia(2026, 0, 5), "17:00", 60, entrenador, cancha, equipoA);
        assertTrue(club.getGestionDeportiva().programarSesion(sesion));
        sesion.convocarSocio(jugadores[0]);
        sesion.convocarSocio(jugadores[1]);
        sesion.registrarAsistencia(new Asistencia(sesion, jugadores[0], "ASISTIO"));
        sesion.registrarAsistencia(new Asistencia(sesion, jugadores[1], "FALTO"));
        SerieTemporal serie = servicio.asistenciaSemanal(equipoA);
        assertEquals(1, serie.tamanio());
        assertEquals(50.0, serie.getValores().get(0), 0.01);
        assertTrue(servicio.asistenciaSemanal(equipoB).estaVacia());
    }
}
