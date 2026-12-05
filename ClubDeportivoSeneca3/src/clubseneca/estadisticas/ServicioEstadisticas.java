package clubseneca.estadisticas;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import clubseneca.individual.InscripcionDisciplina;
import clubseneca.individual.Instalacion;
import clubseneca.individual.PartidoPractica;
import clubseneca.individual.Reserva;
import clubseneca.individual.SesionEntrenamiento;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.torneos.EncuentroTorneo;
import clubseneca.torneos.InscripcionTorneo;
import clubseneca.torneos.Torneo;
import clubseneca.turnos.TurnoSemanal;
import clubseneca.usuarios.Usuario;

/**
 * Servicio de consulta (rol de MODELO dentro de MVC) que calcula los datos que
 * alimentan las graficas. No modifica nada del club: solo lee los objetos del
 * dominio, de modo que las vistas siempre muestran la informacion dinamica del sistema.
 */
public class ServicioEstadisticas {
    public static final String VICTORIAS = "Victorias";
    public static final String DERROTAS = "Derrotas";
    public static final String EMPATES = "Empates";

    public static final String TODOS = "Todos los tipos";
    public static final String INTERNOS = "Partidos internos";
    public static final String COMPETENCIAS = "Competencias externas";
    public static final String TORNEOS = "Torneos internos";
    public static final String PRACTICA = "Partidos de práctica";

    public static final String[] DIAS = {"LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO"};

    private ClubDeportivoSeneca club;

    public ServicioEstadisticas(ClubDeportivoSeneca club) {
        this.club = club;
    }

    // ------------------------------------------------------------------
    // 1. Distribucion de resultados (grafica de pastel)
    // ------------------------------------------------------------------

    /** Resultados de un equipo (o de todos si equipo es null) filtrados por tipo de competencia y fecha minima. */
    public Map<String, Integer> distribucionResultadosEquipo(Equipo equipo, String tipo, Date desde) {
        Map<String, Integer> resultado = nuevoConteo();
        boolean todos = TODOS.equals(tipo);
        boolean internos = todos || INTERNOS.equals(tipo);
        boolean competencias = todos || COMPETENCIAS.equals(tipo);
        boolean torneos = todos || TORNEOS.equals(tipo);

        for (Partido partido : club.getGestionDeportiva().getPartidos()) {
            if (!desdeFecha(partido.getFecha(), desde)) {
                continue;
            }
            if (partido.esInterno() && internos) {
                PartidoInterno interno = (PartidoInterno) partido;
                if (coincide(equipo, interno.getEquipo1())) {
                    contar(resultado, partido.getMarcadorEquipo1(), partido.getMarcadorEquipo2());
                }
                if (coincide(equipo, interno.getEquipo2())) {
                    contar(resultado, partido.getMarcadorEquipo2(), partido.getMarcadorEquipo1());
                }
            }
            if (partido.esCompetencia() && competencias) {
                PartidoCompetencia externo = (PartidoCompetencia) partido;
                if (coincide(equipo, externo.getInscripcion().getEquipo())) {
                    contar(resultado, partido.getMarcadorEquipo1(), partido.getMarcadorEquipo2());
                }
            }
        }

        if (torneos) {
            for (Torneo torneo : club.getGestionTorneos().getTorneos()) {
                if (torneo.isIndividual()) {
                    continue;
                }
                for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
                    if (!encuentro.isFinalizado() || !desdeFecha(encuentro.getFecha(), desde)) {
                        continue;
                    }
                    if (coincide(equipo, encuentro.getPrimero().getEquipo())) {
                        contar(resultado, encuentro.getMarcadorPrimero(), encuentro.getMarcadorSegundo());
                    }
                    if (coincide(equipo, encuentro.getSegundo().getEquipo())) {
                        contar(resultado, encuentro.getMarcadorSegundo(), encuentro.getMarcadorPrimero());
                    }
                }
            }
        }
        return resultado;
    }

    /**
     * Resultados de un jugador en disciplinas individuales. Tipo puede ser TODOS,
     * PRACTICA o TORNEOS. La disciplina null significa todas las disciplinas.
     */
    public Map<String, Integer> distribucionResultadosJugador(Usuario jugador, DisciplinaIndividual disciplina, String tipo, Date desde) {
        Map<String, Integer> resultado = nuevoConteo();
        if (jugador == null) {
            return resultado;
        }
        boolean todos = TODOS.equals(tipo);

        if (todos || PRACTICA.equals(tipo)) {
            for (DisciplinaIndividual actual : club.getGestionDeportiva().getDisciplinas()) {
                if (disciplina != null && actual != disciplina) {
                    continue;
                }
                for (PartidoPractica partido : actual.getPartidosPractica()) {
                    if (!desdeFecha(partido.getFecha(), desde)) {
                        continue;
                    }
                    EstadisticaPractica propia = buscarEstadistica(partido, jugador);
                    if (propia == null || partido.getEstadisticas().size() < 2) {
                        continue;
                    }
                    int maximo = maximoSets(partido);
                    if (todosIgualesEnSets(partido)) {
                        resultado.put(EMPATES, resultado.get(EMPATES) + 1);
                    } else if (propia.getSetsGanados() == maximo) {
                        resultado.put(VICTORIAS, resultado.get(VICTORIAS) + 1);
                    } else {
                        resultado.put(DERROTAS, resultado.get(DERROTAS) + 1);
                    }
                }
            }
        }

        if (todos || TORNEOS.equals(tipo)) {
            for (Torneo torneo : club.getGestionTorneos().getTorneos()) {
                if (!torneo.isIndividual()) {
                    continue;
                }
                if (disciplina != null && torneo.getDisciplina() != disciplina) {
                    continue;
                }
                for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
                    if (!encuentro.isFinalizado() || !desdeFecha(encuentro.getFecha(), desde)) {
                        continue;
                    }
                    if (encuentro.getPrimero().contieneJugador(jugador)) {
                        contar(resultado, encuentro.getMarcadorPrimero(), encuentro.getMarcadorSegundo());
                    } else if (encuentro.getSegundo().contieneJugador(jugador)) {
                        contar(resultado, encuentro.getMarcadorSegundo(), encuentro.getMarcadorPrimero());
                    }
                }
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------------
    // 2. Desempeno por jugador de un equipo (grafica de barras)
    // ------------------------------------------------------------------

    public List<String> estadisticasDisponibles(Equipo equipo) {
        List<String> lista = new ArrayList<>();
        if (equipo == null) {
            return lista;
        }
        String deporte = equipo.getDeporte().getNombre();
        if (deporte.equalsIgnoreCase("Futbol") || deporte.equalsIgnoreCase("Fútbol")) {
            lista.add("Goles");
            lista.add("Asistencias");
            lista.add("Tarjetas amarillas");
            lista.add("Tarjetas rojas");
        } else if (deporte.equalsIgnoreCase("Baloncesto")) {
            lista.add("Puntos");
            lista.add("Rebotes");
        } else {
            lista.add("Aces");
            lista.add("Bloqueos");
        }
        return lista;
    }

    /** Suma de una estadistica por jugador del equipo; incluye en cero a quienes aun no tienen registros. */
    public Map<String, Integer> desempenoPorJugador(Equipo equipo, String estadistica, String tipo, Date desde) {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        if (equipo == null || estadistica == null) {
            return resultado;
        }
        for (JugadorEquipo jugador : equipo.getJugadores()) {
            resultado.put(jugador.getSocio().getLogin(), 0);
        }
        boolean todos = TODOS.equals(tipo);
        for (Partido partido : club.getGestionDeportiva().getPartidos()) {
            if (!desdeFecha(partido.getFecha(), desde)) {
                continue;
            }
            if (partido.esInterno() && !(todos || INTERNOS.equals(tipo))) {
                continue;
            }
            if (partido.esCompetencia() && !(todos || COMPETENCIAS.equals(tipo))) {
                continue;
            }
            for (EstadisticaJugador registro : partido.getEstadisticas()) {
                if (registro.getJugador().getEquipo() != equipo) {
                    continue;
                }
                String login = registro.getJugador().getSocio().getLogin();
                Integer actual = resultado.get(login);
                if (actual == null) {
                    actual = 0;
                }
                resultado.put(login, actual + valorEstadistica(registro, estadistica));
            }
        }
        return resultado;
    }

    private int valorEstadistica(EstadisticaJugador registro, String estadistica) {
        if (registro instanceof EstadisticaFutbol) {
            EstadisticaFutbol futbol = (EstadisticaFutbol) registro;
            if (estadistica.equals("Goles")) return futbol.getGoles();
            if (estadistica.equals("Asistencias")) return futbol.getAsistencias();
            if (estadistica.equals("Tarjetas amarillas")) return futbol.getTarjetasAmarillas();
            if (estadistica.equals("Tarjetas rojas")) return futbol.getTarjetasRojas();
        }
        if (registro instanceof EstadisticaBaloncesto) {
            EstadisticaBaloncesto baloncesto = (EstadisticaBaloncesto) registro;
            if (estadistica.equals("Puntos")) return baloncesto.getPuntos();
            if (estadistica.equals("Rebotes")) return baloncesto.getRebotes();
        }
        if (registro instanceof EstadisticaVoleibol) {
            EstadisticaVoleibol voleibol = (EstadisticaVoleibol) registro;
            if (estadistica.equals("Aces")) return voleibol.getAces();
            if (estadistica.equals("Bloqueos")) return voleibol.getBloqueos();
        }
        return 0;
    }

    // ------------------------------------------------------------------
    // 3. Ingresos por rubro en un rango de dias (grafica de barras)
    // ------------------------------------------------------------------

    /**
     * Ingresos diarios de un rubro (tienda, cafeteria o mensualidades) sin impuestos.
     * Reutiliza GestionComercial.calcularVentasPorRubro, que trabaja sobre el subtotal
     * (antes de impuestos), asi que el resultado ya descuenta el IVA / impuesto al consumo.
     */
    public double[] ingresosPorDia(String rubro, Date inicio, int dias) {
        double[] resultado = new double[dias];
        Calendar dia = new GregorianCalendar();
        dia.setTime(inicio);
        inicioDelDia(dia);
        for (int i = 0; i < dias; i++) {
            Date desde = dia.getTime();
            Calendar fin = (Calendar) dia.clone();
            fin.add(Calendar.DAY_OF_MONTH, 1);
            fin.add(Calendar.MILLISECOND, -1);
            resultado[i] = club.getGestionComercial().calcularVentasPorRubro(rubro, desde, fin.getTime());
            dia.add(Calendar.DAY_OF_MONTH, 1);
        }
        return resultado;
    }

    // ------------------------------------------------------------------
    // 4. Evolucion en el tiempo (grafica de lineas)
    // ------------------------------------------------------------------

    /**
     * Evolucion del ranking ELO de un jugador en una disciplina. El ranking se
     * reconstruye repitiendo, en orden cronologico, la regla de PartidoPractica.actualizarRankings
     * (+10 al ganador, -10 al perdedor, sin cambios si todos empatan).
     */
    public SerieTemporal evolucionRanking(Usuario jugador, DisciplinaIndividual disciplina, boolean porSemana) {
        SerieTemporal serie = new SerieTemporal();
        if (jugador == null || disciplina == null) {
            return serie;
        }
        List<PartidoPractica> partidos = new ArrayList<>(disciplina.getPartidosPractica());
        Collections.sort(partidos, new Comparator<PartidoPractica>() {
            public int compare(PartidoPractica a, PartidoPractica b) {
                return a.getFecha().compareTo(b.getFecha());
            }
        });

        List<Date> fechas = new ArrayList<>();
        List<Double> valores = new ArrayList<>();
        List<String> detalles = new ArrayList<>();
        double ranking = 1000;
        for (PartidoPractica partido : partidos) {
            EstadisticaPractica propia = buscarEstadistica(partido, jugador);
            if (propia == null || partido.getEstadisticas().size() < 2) {
                continue;
            }
            String resultado = "Empate (sin cambio)";
            if (!todosIgualesEnSets(partido)) {
                if (propia.getSetsGanados() == maximoSets(partido)) {
                    ranking += 10;
                    resultado = "Victoria (+10)";
                } else {
                    ranking -= 10;
                    resultado = "Derrota (-10)";
                }
                if (ranking < 0) {
                    ranking = 0;
                }
            }
            fechas.add(partido.getFecha());
            valores.add(ranking);
            detalles.add(resultado + " - sets ganados: " + propia.getSetsGanados());
        }
        if (fechas.isEmpty()) {
            return serie;
        }

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM");
        serie.agregar("Inicio", 1000, "Ranking inicial", sumarDias(inicioDeSemana(fechas.get(0)), -1));
        if (!porSemana) {
            for (int i = 0; i < fechas.size(); i++) {
                serie.agregar(formato.format(fechas.get(i)), valores.get(i), formato.format(fechas.get(i)) + ": " + detalles.get(i), fechas.get(i));
            }
            return serie;
        }

        Date semanaActual = inicioDeSemana(fechas.get(0));
        Date ultimaSemana = inicioDeSemana(fechas.get(fechas.size() - 1));
        double valorSemana = 1000;
        int indice = 0;
        while (!semanaActual.after(ultimaSemana)) {
            Date siguiente = sumarDias(semanaActual, 7);
            String detalle = "Sin partidos esta semana";
            while (indice < fechas.size() && fechas.get(indice).before(siguiente)) {
                valorSemana = valores.get(indice);
                detalle = detalles.get(indice);
                indice++;
            }
            serie.agregar(formato.format(semanaActual), valorSemana, "Semana del " + formato.format(semanaActual) + ": " + detalle, semanaActual);
            semanaActual = siguiente;
        }
        return serie;
    }

    /** Porcentaje semanal de asistencia a entrenamientos de un equipo (asistio o llego tarde / convocados). */
    public SerieTemporal asistenciaSemanal(Equipo equipo) {
        SerieTemporal serie = new SerieTemporal();
        if (equipo == null) {
            return serie;
        }
        List<SesionEntrenamiento> sesiones = new ArrayList<>();
        for (SesionEntrenamiento sesion : club.getGestionDeportiva().getSesionesEntrenamiento()) {
            if (sesion.getEquipo() == equipo) {
                sesiones.add(sesion);
            }
        }
        if (sesiones.isEmpty()) {
            return serie;
        }
        Collections.sort(sesiones, new Comparator<SesionEntrenamiento>() {
            public int compare(SesionEntrenamiento a, SesionEntrenamiento b) {
                return a.getFecha().compareTo(b.getFecha());
            }
        });

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM");
        Date semana = inicioDeSemana(sesiones.get(0).getFecha());
        Date ultima = inicioDeSemana(sesiones.get(sesiones.size() - 1).getFecha());
        while (!semana.after(ultima)) {
            Date siguiente = sumarDias(semana, 7);
            int convocados = 0;
            int asistieron = 0;
            int cantidadSesiones = 0;
            for (SesionEntrenamiento sesion : sesiones) {
                if (!sesion.getFecha().before(semana) && sesion.getFecha().before(siguiente)) {
                    cantidadSesiones++;
                    convocados += sesion.getConvocados().size();
                    for (Asistencia asistencia : sesion.getAsistencias()) {
                        if (asistencia.getEstado().equalsIgnoreCase("ASISTIO")
                                || asistencia.getEstado().equalsIgnoreCase("TARDE")
                                || asistencia.getEstado().equalsIgnoreCase("LLEGO TARDE")) {
                            asistieron++;
                        }
                    }
                }
            }
            String etiqueta = formato.format(semana);
            if (convocados == 0) {
                serie.agregar(etiqueta, Double.NaN, "Semana del " + etiqueta + ": sin entrenamientos", semana);
            } else {
                double porcentaje = asistieron * 100.0 / convocados;
                serie.agregar(etiqueta, porcentaje, "Semana del " + etiqueta + ": " + asistieron + " de " + convocados
                        + " convocados asistieron (" + cantidadSesiones + " sesion(es))", semana);
            }
            semana = siguiente;
        }
        return serie;
    }

    // ------------------------------------------------------------------
    // 5. Graficas complementarias
    // ------------------------------------------------------------------

    /**
     * Horas de uso de cada instalacion en un periodo: [0] = reservas de socios,
     * [1] = sesiones de entrenamiento. Resuelve la necesidad de saber que
     * instalaciones estan sobre o subutilizadas.
     */
    public Map<String, double[]> usoInstalaciones(DisciplinaIndividual disciplina, Date desde, Date hasta) {
        Map<String, double[]> resultado = new LinkedHashMap<>();
        List<Instalacion> instalaciones = new ArrayList<>();
        for (DisciplinaIndividual actual : club.getGestionDeportiva().getDisciplinas()) {
            if (disciplina == null || actual == disciplina) {
                instalaciones.addAll(actual.getInstalaciones());
            }
        }
        for (Instalacion instalacion : instalaciones) {
            resultado.put(instalacion.getNombre(), new double[2]);
        }
        for (Reserva reserva : club.getGestionDeportiva().getReservas()) {
            double[] horas = resultado.get(reserva.getInstalacion().getNombre());
            if (horas != null && dentroDeRango(reserva.getFecha(), desde, hasta)) {
                horas[0] += minutosDeHora(reserva.getHoraFin()) / 60.0 - minutosDeHora(reserva.getHoraInicio()) / 60.0;
            }
        }
        for (SesionEntrenamiento sesion : club.getGestionDeportiva().getSesionesEntrenamiento()) {
            double[] horas = resultado.get(sesion.getInstalacion().getNombre());
            if (horas != null && dentroDeRango(sesion.getFecha(), desde, hasta)) {
                horas[1] += sesion.getDuracionMinutos() / 60.0;
            }
        }
        return resultado;
    }

    /** Cantidad de entrenadores [0] y fisioterapeutas [1] con turno asignado cada dia de la semana. */
    public Map<String, int[]> personalPorDia() {
        Map<String, int[]> resultado = new LinkedHashMap<>();
        Map<String, List<String>> contados = new LinkedHashMap<>();
        for (String dia : DIAS) {
            resultado.put(dia, new int[2]);
            contados.put(dia, new ArrayList<String>());
        }
        for (TurnoSemanal turno : club.getGestionTurnos().getTurnos()) {
            String dia = turno.getDia().toUpperCase();
            int[] cantidad = resultado.get(dia);
            if (cantidad == null) {
                continue;
            }
            String login = turno.getEmpleado().getLogin();
            if (contados.get(dia).contains(login)) {
                continue;
            }
            contados.get(dia).add(login);
            if (turno.getEmpleado().esEntrenador()) {
                cantidad[0]++;
            }
            if (turno.getEmpleado().esFisioterapeuta()) {
                cantidad[1]++;
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------------
    // Utilidades privadas
    // ------------------------------------------------------------------

    private Map<String, Integer> nuevoConteo() {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        conteo.put(VICTORIAS, 0);
        conteo.put(DERROTAS, 0);
        conteo.put(EMPATES, 0);
        return conteo;
    }

    private void contar(Map<String, Integer> conteo, int propio, int rival) {
        String clave = EMPATES;
        if (propio > rival) {
            clave = VICTORIAS;
        } else if (propio < rival) {
            clave = DERROTAS;
        }
        conteo.put(clave, conteo.get(clave) + 1);
    }

    private boolean coincide(Equipo filtro, Equipo candidato) {
        return candidato != null && (filtro == null || filtro == candidato);
    }

    private boolean desdeFecha(Date fecha, Date desde) {
        return desde == null || fecha == null || !fecha.before(desde);
    }

    private boolean dentroDeRango(Date fecha, Date desde, Date hasta) {
        if (fecha == null) {
            return false;
        }
        if (desde != null && fecha.before(desde)) {
            return false;
        }
        return hasta == null || !fecha.after(hasta);
    }

    private EstadisticaPractica buscarEstadistica(PartidoPractica partido, Usuario jugador) {
        for (EstadisticaPractica estadistica : partido.getEstadisticas()) {
            InscripcionDisciplina inscripcion = estadistica.getInscripcion();
            if (inscripcion.getTitular().getLogin().equals(jugador.getLogin())) {
                return estadistica;
            }
        }
        return null;
    }

    private int maximoSets(PartidoPractica partido) {
        int maximo = 0;
        for (EstadisticaPractica estadistica : partido.getEstadisticas()) {
            if (estadistica.getSetsGanados() > maximo) {
                maximo = estadistica.getSetsGanados();
            }
        }
        return maximo;
    }

    private boolean todosIgualesEnSets(PartidoPractica partido) {
        List<EstadisticaPractica> lista = partido.getEstadisticas();
        for (EstadisticaPractica estadistica : lista) {
            if (estadistica.getSetsGanados() != lista.get(0).getSetsGanados()) {
                return false;
            }
        }
        return true;
    }

    private int minutosDeHora(String hora) {
        try {
            return Integer.parseInt(hora.substring(0, 2)) * 60 + Integer.parseInt(hora.substring(3, 5));
        } catch (RuntimeException e) {
            return 0;
        }
    }

    private void inicioDelDia(Calendar calendario) {
        calendario.set(Calendar.HOUR_OF_DAY, 0);
        calendario.set(Calendar.MINUTE, 0);
        calendario.set(Calendar.SECOND, 0);
        calendario.set(Calendar.MILLISECOND, 0);
    }

    private Date inicioDeSemana(Date fecha) {
        Calendar calendario = new GregorianCalendar();
        calendario.setFirstDayOfWeek(Calendar.MONDAY);
        calendario.setTime(fecha);
        inicioDelDia(calendario);
        int dia = calendario.get(Calendar.DAY_OF_WEEK);
        int retroceso = (dia + 5) % 7;
        calendario.add(Calendar.DAY_OF_MONTH, -retroceso);
        return calendario.getTime();
    }

    private Date sumarDias(Date fecha, int dias) {
        Calendar calendario = new GregorianCalendar();
        calendario.setTime(fecha);
        calendario.add(Calendar.DAY_OF_MONTH, dias);
        return calendario.getTime();
    }
}
