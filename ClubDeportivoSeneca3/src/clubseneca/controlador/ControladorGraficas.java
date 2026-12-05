package clubseneca.controlador;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import clubseneca.deportes.Equipo;
import clubseneca.deportes.JugadorEquipo;
import clubseneca.estadisticas.SerieTemporal;
import clubseneca.estadisticas.ServicioEstadisticas;
import clubseneca.individual.DisciplinaIndividual;
import clubseneca.individual.InscripcionDisciplina;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.componentes.Campos;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.Opcion;
import clubseneca.vista.paneles.PanelEstadisticas;
import clubseneca.vista.paneles.PanelGraficaComplementaria;
import clubseneca.vista.paneles.PanelGraficaDesempeno;
import clubseneca.vista.paneles.PanelGraficaEvolucion;
import clubseneca.vista.paneles.PanelGraficaIngresos;
import clubseneca.vista.paneles.PanelGraficaResultados;

/**
 * Controlador de las graficas. Lee los filtros elegidos en las vistas, pide los
 * datos al ServicioEstadisticas y se los entrega a cada grafica para que se redibuje.
 * Si el usuario es un socio, los filtros se limitan a sus propios equipos y a su ranking.
 */
public class ControladorGraficas extends ControladorBase {
    private static final String ANALIZAR_EQUIPO = "Equipo";
    private static final String ANALIZAR_JUGADOR = "Jugador (disciplina individual)";
    private static final String METRICA_RANKING = "Ranking de un jugador";
    private static final String METRICA_ASISTENCIA = "Asistencia de un equipo";
    private static final String VISTA_DIAS = "Por día";
    private static final String VISTA_TOTAL = "Total del rango";
    private static final String VISTA_USO = "Uso de instalaciones";
    private static final String VISTA_PERSONAL = "Cobertura de personal";

    private PanelEstadisticas panel;
    private ServicioEstadisticas servicio;
    private boolean soloPropio;

    public ControladorGraficas(PanelEstadisticas panel, ClubDeportivoSeneca club, Usuario usuario) {
        super(club, usuario);
        this.panel = panel;
        this.servicio = new ServicioEstadisticas(club);
        this.soloPropio = usuario.esSocio();
        conectar();
        refrescar();
    }

    private void conectar() {
        PanelGraficaResultados r = panel.getResultados();
        r.getComboAnalizar().addActionListener(e -> {
            cargarTiposResultados();
            actualizarResultados();
        });
        for (ComboOpciones combo : new ComboOpciones[] {r.getComboEquipo(), r.getComboJugador(), r.getComboDisciplina(), r.getComboTipo(), r.getComboPeriodo()}) {
            combo.addActionListener(e -> actualizarResultados());
        }
        r.getBotonActualizar().addActionListener(e -> actualizarResultados());

        PanelGraficaDesempeno d = panel.getDesempeno();
        d.getComboEquipo().addActionListener(e -> {
            cargarEstadisticas();
            actualizarDesempeno();
        });
        for (ComboOpciones combo : new ComboOpciones[] {d.getComboEstadistica(), d.getComboTipo(), d.getComboPeriodo()}) {
            combo.addActionListener(e -> actualizarDesempeno());
        }
        d.getBotonActualizar().addActionListener(e -> actualizarDesempeno());

        if (panel.getIngresos() != null) {
            PanelGraficaIngresos i = panel.getIngresos();
            i.getBotonActualizar().addActionListener(e -> actualizarIngresos());
            i.getComboVista().addActionListener(e -> actualizarIngresos());
            i.getFechaInicio().addChangeListener(e -> actualizarIngresos());
        }

        PanelGraficaEvolucion v = panel.getEvolucion();
        v.getComboMetrica().addActionListener(e -> {
            habilitarEvolucion();
            actualizarEvolucion();
        });
        v.getComboDisciplina().addActionListener(e -> {
            cargarJugadoresEvolucion();
            actualizarEvolucion();
        });
        for (ComboOpciones combo : new ComboOpciones[] {v.getComboJugador(), v.getComboComparar(), v.getComboEquipo(), v.getComboGranularidad()}) {
            combo.addActionListener(e -> actualizarEvolucion());
        }
        v.getBotonActualizar().addActionListener(e -> actualizarEvolucion());

        if (panel.getComplementaria() != null) {
            PanelGraficaComplementaria c = panel.getComplementaria();
            c.getComboVista().addActionListener(e -> {
                c.getComboDisciplina().setEnabled(VISTA_USO.equals(c.getComboVista().getValor()));
                c.getComboPeriodo().setEnabled(VISTA_USO.equals(c.getComboVista().getValor()));
                actualizarComplementaria();
            });
            c.getComboDisciplina().addActionListener(e -> actualizarComplementaria());
            c.getComboPeriodo().addActionListener(e -> actualizarComplementaria());
            c.getBotonActualizar().addActionListener(e -> actualizarComplementaria());
        }
    }

    /** Recarga los combos con los datos actuales del club y redibuja todas las graficas. */
    public void refrescar() {
        List<Opcion> equipos = new ArrayList<>();
        for (Equipo equipo : club.getGestionDeportiva().getEquipos()) {
            if (!soloPropio || equipo.buscarJugador(socioActual()) != null) {
                equipos.add(new Opcion(equipo.getNombre(), equipo));
            }
        }
        List<Opcion> disciplinas = new ArrayList<>();
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            disciplinas.add(new Opcion(disciplina.getNombre(), disciplina));
        }
        List<Opcion> disciplinasTodas = new ArrayList<>();
        disciplinasTodas.add(new Opcion("Todas las disciplinas", null));
        disciplinasTodas.addAll(disciplinas);
        List<Opcion> periodos = new ArrayList<>();
        periodos.add(new Opcion("Toda la temporada", Integer.valueOf(0)));
        periodos.add(new Opcion("Últimos 30 días", Integer.valueOf(30)));
        periodos.add(new Opcion("Últimos 7 días", Integer.valueOf(7)));

        PanelGraficaResultados r = panel.getResultados();
        List<Opcion> equiposResultados = new ArrayList<>();
        if (!soloPropio) {
            equiposResultados.add(new Opcion("Todos los equipos", null));
        }
        equiposResultados.addAll(equipos);
        r.getComboAnalizar().cargar(lista(new String[] {ANALIZAR_EQUIPO, ANALIZAR_JUGADOR}));
        r.getComboEquipo().cargar(equiposResultados);
        r.getComboJugador().cargar(jugadoresIndividuales());
        r.getComboDisciplina().cargar(disciplinasTodas);
        r.getComboPeriodo().cargar(periodos);
        cargarTiposResultados();

        PanelGraficaDesempeno d = panel.getDesempeno();
        d.getComboEquipo().cargar(equipos);
        d.getComboTipo().cargar(lista(new String[] {ServicioEstadisticas.TODOS, ServicioEstadisticas.INTERNOS, ServicioEstadisticas.COMPETENCIAS}));
        d.getComboPeriodo().cargar(periodos);
        cargarEstadisticas();

        if (panel.getIngresos() != null) {
            PanelGraficaIngresos i = panel.getIngresos();
            if (i.getComboVista().estaVacio()) {
                i.getComboVista().cargar(lista(new String[] {VISTA_DIAS, VISTA_TOTAL}));
                Calendar inicio = new GregorianCalendar();
                inicio.add(Calendar.DAY_OF_MONTH, -4);
                Campos.ponerFecha(i.getFechaInicio(), inicio.getTime());
            }
        }

        PanelGraficaEvolucion v = panel.getEvolucion();
        v.getComboMetrica().cargar(lista(new String[] {METRICA_RANKING, METRICA_ASISTENCIA}));
        v.getComboDisciplina().cargar(disciplinas);
        v.getComboEquipo().cargar(equipos);
        v.getComboGranularidad().cargar(lista(new String[] {"Por semana", "Por partido"}));
        cargarJugadoresEvolucion();
        habilitarEvolucion();

        if (panel.getComplementaria() != null) {
            PanelGraficaComplementaria c = panel.getComplementaria();
            c.getComboVista().cargar(lista(new String[] {VISTA_USO, VISTA_PERSONAL}));
            c.getComboDisciplina().cargar(disciplinasTodas);
            c.getComboPeriodo().cargar(periodos);
        }
        actualizarTodo();
    }

    public void actualizarTodo() {
        actualizarResultados();
        actualizarDesempeno();
        if (panel.getIngresos() != null) {
            actualizarIngresos();
        }
        actualizarEvolucion();
        if (panel.getComplementaria() != null) {
            actualizarComplementaria();
        }
    }

    // ------------------------------------------------------------------
    // Carga de combos dependientes
    // ------------------------------------------------------------------

    private clubseneca.usuarios.Socio socioActual() {
        if (usuario.esSocio()) {
            return (clubseneca.usuarios.Socio) usuario;
        }
        return null;
    }

    private List<Opcion> jugadoresIndividuales() {
        List<Opcion> opciones = new ArrayList<>();
        if (soloPropio) {
            opciones.add(new Opcion(usuario.getLogin(), usuario));
            return opciones;
        }
        List<String> vistos = new ArrayList<>();
        for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
            for (InscripcionDisciplina inscripcion : disciplina.getInscripciones()) {
                Usuario titular = inscripcion.getTitular();
                if (!vistos.contains(titular.getLogin())) {
                    vistos.add(titular.getLogin());
                    opciones.add(new Opcion(titular.getLogin(), titular));
                }
            }
        }
        return opciones;
    }

    private void cargarTiposResultados() {
        PanelGraficaResultados r = panel.getResultados();
        boolean equipo = ANALIZAR_EQUIPO.equals(r.getComboAnalizar().getValor());
        if (equipo) {
            r.getComboTipo().cargar(lista(new String[] {ServicioEstadisticas.TODOS, ServicioEstadisticas.INTERNOS,
                ServicioEstadisticas.COMPETENCIAS, ServicioEstadisticas.TORNEOS}));
        } else {
            r.getComboTipo().cargar(lista(new String[] {ServicioEstadisticas.TODOS, ServicioEstadisticas.PRACTICA, ServicioEstadisticas.TORNEOS}));
        }
        r.getComboEquipo().setEnabled(equipo);
        r.getComboJugador().setEnabled(!equipo && !soloPropio);
        r.getComboDisciplina().setEnabled(!equipo);
    }

    private void cargarEstadisticas() {
        PanelGraficaDesempeno d = panel.getDesempeno();
        Equipo equipo = (Equipo) d.getComboEquipo().getValor();
        d.getComboEstadistica().cargar(lista(servicio.estadisticasDisponibles(equipo).toArray(new String[0])));
    }

    private void cargarJugadoresEvolucion() {
        PanelGraficaEvolucion v = panel.getEvolucion();
        DisciplinaIndividual disciplina = (DisciplinaIndividual) v.getComboDisciplina().getValor();
        List<Opcion> jugadores = new ArrayList<>();
        List<Opcion> comparar = new ArrayList<>();
        comparar.add(new Opcion("Ninguno", null));
        if (disciplina != null) {
            for (InscripcionDisciplina inscripcion : disciplina.getInscripciones()) {
                Usuario titular = inscripcion.getTitular();
                Opcion opcion = new Opcion(titular.getLogin(), titular);
                if (!soloPropio || titular.getLogin().equals(usuario.getLogin())) {
                    jugadores.add(opcion);
                }
                if (!soloPropio) {
                    comparar.add(new Opcion(titular.getLogin(), titular));
                }
            }
        }
        v.getComboJugador().cargar(jugadores);
        v.getComboComparar().cargar(comparar);
    }

    private void habilitarEvolucion() {
        PanelGraficaEvolucion v = panel.getEvolucion();
        boolean ranking = METRICA_RANKING.equals(v.getComboMetrica().getValor());
        v.getComboDisciplina().setEnabled(ranking);
        v.getComboJugador().setEnabled(ranking && !soloPropio);
        v.getComboComparar().setEnabled(ranking && !soloPropio);
        v.getComboGranularidad().setEnabled(ranking);
        v.getComboEquipo().setEnabled(!ranking);
    }

    private Date desdePeriodo(ComboOpciones combo) {
        Object valor = combo.getValor();
        if (valor == null || ((Integer) valor) == 0) {
            return null;
        }
        Calendar calendario = new GregorianCalendar();
        calendario.add(Calendar.DAY_OF_MONTH, -((Integer) valor));
        calendario.set(Calendar.HOUR_OF_DAY, 0);
        calendario.set(Calendar.MINUTE, 0);
        calendario.set(Calendar.SECOND, 0);
        calendario.set(Calendar.MILLISECOND, 0);
        return calendario.getTime();
    }

    // ------------------------------------------------------------------
    // Actualizacion de cada grafica
    // ------------------------------------------------------------------

    private void actualizarResultados() {
        PanelGraficaResultados r = panel.getResultados();
        String tipo = r.getComboTipo().getTextoSeleccionado();
        Date desde = desdePeriodo(r.getComboPeriodo());
        Map<String, Integer> conteo;
        String titulo;
        if (ANALIZAR_EQUIPO.equals(r.getComboAnalizar().getValor())) {
            Equipo equipo = (Equipo) r.getComboEquipo().getValor();
            conteo = servicio.distribucionResultadosEquipo(equipo, tipo, desde);
            titulo = "Resultados de " + (equipo == null ? "todos los equipos" : equipo.getNombre());
        } else {
            Usuario jugador = (Usuario) r.getComboJugador().getValor();
            DisciplinaIndividual disciplina = (DisciplinaIndividual) r.getComboDisciplina().getValor();
            conteo = servicio.distribucionResultadosJugador(jugador, disciplina, tipo, desde);
            titulo = "Resultados de " + (jugador == null ? "-" : jugador.getLogin()) + " en "
                + (disciplina == null ? "todas las disciplinas" : disciplina.getNombre());
        }
        List<String> etiquetas = new ArrayList<>();
        List<Double> valores = new ArrayList<>();
        for (Map.Entry<String, Integer> entrada : conteo.entrySet()) {
            etiquetas.add(entrada.getKey());
            valores.add((double) entrada.getValue());
        }
        List<Color> colores = new ArrayList<>();
        colores.add(new Color(59, 166, 118));
        colores.add(new Color(209, 73, 91));
        colores.add(new Color(224, 180, 58));
        r.getGrafica().setTitulos(titulo, (tipo == null ? "" : tipo) + " · " + r.getComboPeriodo().getTextoSeleccionado());
        r.getGrafica().setDatos(etiquetas, valores, colores, "partidos");
    }

    private void actualizarDesempeno() {
        PanelGraficaDesempeno d = panel.getDesempeno();
        Equipo equipo = (Equipo) d.getComboEquipo().getValor();
        String estadistica = d.getComboEstadistica().getTextoSeleccionado();
        if (equipo == null || estadistica == null) {
            d.getGrafica().setTitulos("Desempeño por jugador", "");
            d.getGrafica().limpiar();
            return;
        }
        String tipo = d.getComboTipo().getTextoSeleccionado();
        Map<String, Integer> datos = servicio.desempenoPorJugador(equipo, estadistica, tipo, desdePeriodo(d.getComboPeriodo()));
        List<String> categorias = new ArrayList<>(datos.keySet());
        double[] valores = new double[categorias.size()];
        boolean hayAlgo = false;
        for (int i = 0; i < categorias.size(); i++) {
            valores[i] = datos.get(categorias.get(i));
            if (valores[i] > 0) {
                hayAlgo = true;
            }
        }
        d.getGrafica().setTitulos(estadistica + " por jugador - " + equipo.getNombre(),
            tipo + " · " + d.getComboPeriodo().getTextoSeleccionado());
        d.getGrafica().setMensajeVacio("Aún no hay estadísticas registradas con estos filtros.");
        if (!hayAlgo) {
            d.getGrafica().limpiar();
            return;
        }
        d.getGrafica().setDatos(categorias, lista1(estadistica), new double[][] {valores}, estadistica);
    }

    private void actualizarIngresos() {
        PanelGraficaIngresos i = panel.getIngresos();
        Date inicio = Campos.fechaDe(i.getFechaInicio());
        String[] rubros = {"tienda", "cafeteria", "mensualidades"};
        String[] nombres = {"Tienda", "Cafetería", "Mensualidades"};
        java.text.SimpleDateFormat formato = new java.text.SimpleDateFormat("dd/MM");
        Calendar fin = new GregorianCalendar();
        fin.setTime(inicio);
        fin.add(Calendar.DAY_OF_MONTH, 4);
        double[][] porDia = new double[3][];
        boolean hayAlgo = false;
        for (int k = 0; k < 3; k++) {
            porDia[k] = servicio.ingresosPorDia(rubros[k], inicio, 5);
            for (double valor : porDia[k]) {
                if (valor > 0) {
                    hayAlgo = true;
                }
            }
        }
        i.getGrafica().setTitulos("Ingresos netos por rubro",
            "Del " + formato.format(inicio) + " al " + formato.format(fin.getTime()) + " · sin impuestos");
        i.getGrafica().setMensajeVacio("No hubo ingresos en estos 5 días.");
        if (!hayAlgo) {
            i.getGrafica().limpiar();
            return;
        }
        if (VISTA_TOTAL.equals(i.getComboVista().getValor())) {
            double[][] totales = new double[1][3];
            for (int k = 0; k < 3; k++) {
                for (double valor : porDia[k]) {
                    totales[0][k] += valor;
                }
            }
            List<String> categorias = new ArrayList<>();
            for (String nombre : nombres) {
                categorias.add(nombre);
            }
            i.getGrafica().setDatos(categorias, lista1("Ingresos del rango"), totales, "Pesos (sin impuestos)");
            return;
        }
        List<String> dias = new ArrayList<>();
        Calendar dia = new GregorianCalendar();
        dia.setTime(inicio);
        for (int k = 0; k < 5; k++) {
            dias.add(formato.format(dia.getTime()));
            dia.add(Calendar.DAY_OF_MONTH, 1);
        }
        List<String> series = new ArrayList<>();
        for (String nombre : nombres) {
            series.add(nombre);
        }
        i.getGrafica().setDatos(dias, series, porDia, "Pesos (sin impuestos)");
    }

    private void actualizarEvolucion() {
        PanelGraficaEvolucion v = panel.getEvolucion();
        v.getGrafica().setMensajeVacio("No hay datos suficientes con estos filtros.");
        if (METRICA_ASISTENCIA.equals(v.getComboMetrica().getValor())) {
            Equipo equipo = (Equipo) v.getComboEquipo().getValor();
            SerieTemporal serie = servicio.asistenciaSemanal(equipo);
            v.getGrafica().setRangoFijo(true, 0, 100);
            v.getGrafica().setTitulos("Asistencia semanal a entrenamientos" + (equipo == null ? "" : " - " + equipo.getNombre()),
                "Porcentaje de convocados que asistieron");
            if (!serie.tieneValores()) {
                v.getGrafica().limpiar();
                return;
            }
            v.getGrafica().setDatos(serie.getEtiquetas(), lista1("% de asistencia"), new double[][] {aArreglo(serie)},
                new String[][] {serie.getDetalles().toArray(new String[0])}, "% de convocados");
            return;
        }

        v.getGrafica().setRangoFijo(false, 0, 0);
        DisciplinaIndividual disciplina = (DisciplinaIndividual) v.getComboDisciplina().getValor();
        Usuario jugador = (Usuario) v.getComboJugador().getValor();
        Usuario otro = (Usuario) v.getComboComparar().getValor();
        boolean porSemana = "Por semana".equals(v.getComboGranularidad().getValor()) || otro != null;
        v.getGrafica().setTitulos("Evolución del ranking ELO" + (disciplina == null ? "" : " - " + disciplina.getNombre()),
            porSemana ? "Puntaje al cierre de cada semana" : "Puntaje después de cada partido de práctica");
        if (disciplina == null || jugador == null) {
            v.getGrafica().limpiar();
            return;
        }
        SerieTemporal primera = servicio.evolucionRanking(jugador, disciplina, porSemana);
        if (!primera.tieneValores()) {
            v.getGrafica().limpiar();
            return;
        }
        if (otro == null) {
            v.getGrafica().setDatos(primera.getEtiquetas(), lista1(jugador.getLogin()), new double[][] {aArreglo(primera)},
                new String[][] {primera.getDetalles().toArray(new String[0])}, "Puntaje ELO");
            return;
        }
        SerieTemporal segunda = servicio.evolucionRanking(otro, disciplina, true);
        TreeMap<Long, String> ejeX = new TreeMap<>();
        agregarEje(ejeX, primera);
        agregarEje(ejeX, segunda);
        List<Long> claves = new ArrayList<>(ejeX.keySet());
        List<String> etiquetas = new ArrayList<>(ejeX.values());
        double[][] valores = new double[2][claves.size()];
        String[][] detalles = new String[2][claves.size()];
        rellenar(valores[0], detalles[0], claves, primera);
        rellenar(valores[1], detalles[1], claves, segunda);
        List<String> series = new ArrayList<>();
        series.add(jugador.getLogin());
        series.add(otro.getLogin());
        v.getGrafica().setDatos(etiquetas, series, valores, detalles, "Puntaje ELO");
    }

    private void agregarEje(TreeMap<Long, String> eje, SerieTemporal serie) {
        for (int i = 0; i < serie.tamanio(); i++) {
            if (!serie.getEtiquetas().get(i).equals("Inicio")) {
                eje.put(serie.getFechas().get(i).getTime(), serie.getEtiquetas().get(i));
            }
        }
    }

    private void rellenar(double[] valores, String[] detalles, List<Long> claves, SerieTemporal serie) {
        for (int i = 0; i < valores.length; i++) {
            valores[i] = Double.NaN;
        }
        for (int i = 0; i < serie.tamanio(); i++) {
            int indice = claves.indexOf(serie.getFechas().get(i).getTime());
            if (indice >= 0) {
                valores[indice] = serie.getValores().get(i);
                detalles[indice] = serie.getDetalles().get(i);
            }
        }
    }

    private double[] aArreglo(SerieTemporal serie) {
        List<Double> lista = serie.getValores();
        double[] arreglo = new double[lista.size()];
        for (int i = 0; i < arreglo.length; i++) {
            arreglo[i] = lista.get(i);
        }
        return arreglo;
    }

    private void actualizarComplementaria() {
        PanelGraficaComplementaria c = panel.getComplementaria();
        c.getGrafica().setReferencias(new ArrayList<Double>(), new ArrayList<String>());
        c.getGrafica().setFormatoMoneda(false);
        if (VISTA_PERSONAL.equals(c.getComboVista().getValor())) {
            Map<String, int[]> personal = servicio.personalPorDia();
            List<String> dias = new ArrayList<>(personal.keySet());
            double[][] valores = new double[2][dias.size()];
            boolean hayAlgo = false;
            for (int i = 0; i < dias.size(); i++) {
                valores[0][i] = personal.get(dias.get(i))[0];
                valores[1][i] = personal.get(dias.get(i))[1];
                if (valores[0][i] > 0 || valores[1][i] > 0) {
                    hayAlgo = true;
                }
            }
            c.getGrafica().setTitulos("Personal con turno por día de la semana",
                "Mínimo exigido en cada turno: 2 entrenadores y 1 fisioterapeuta");
            c.getGrafica().setMensajeVacio("Aún no hay turnos asignados.");
            if (!hayAlgo) {
                c.getGrafica().limpiar();
                return;
            }
            List<String> etiquetas = new ArrayList<>();
            for (String dia : dias) {
                etiquetas.add(dia.substring(0, 1) + dia.substring(1).toLowerCase());
            }
            List<String> series = new ArrayList<>();
            series.add("Entrenadores");
            series.add("Fisioterapeutas");
            c.getGrafica().setDatos(etiquetas, series, valores, "Personas con turno");
            List<Double> minimos = new ArrayList<>();
            minimos.add(2.0);
            minimos.add(1.0);
            List<String> nombres = new ArrayList<>();
            nombres.add("Mínimo entrenadores (2)");
            nombres.add("Mínimo fisio (1)");
            c.getGrafica().setReferencias(minimos, nombres);
            return;
        }

        DisciplinaIndividual disciplina = (DisciplinaIndividual) c.getComboDisciplina().getValor();
        Date desde = desdePeriodo(c.getComboPeriodo());
        Map<String, double[]> uso = servicio.usoInstalaciones(disciplina, desde, null);
        List<String> instalaciones = new ArrayList<>(uso.keySet());
        double[][] valores = new double[2][instalaciones.size()];
        boolean hayAlgo = false;
        for (int i = 0; i < instalaciones.size(); i++) {
            valores[0][i] = uso.get(instalaciones.get(i))[0];
            valores[1][i] = uso.get(instalaciones.get(i))[1];
            if (valores[0][i] > 0 || valores[1][i] > 0) {
                hayAlgo = true;
            }
        }
        c.getGrafica().setTitulos("Horas de uso por instalación",
            (disciplina == null ? "Todas las disciplinas" : disciplina.getNombre()) + " · " + c.getComboPeriodo().getTextoSeleccionado());
        c.getGrafica().setMensajeVacio("No hay reservas ni entrenamientos en el periodo.");
        if (!hayAlgo) {
            c.getGrafica().limpiar();
            return;
        }
        List<String> series = new ArrayList<>();
        series.add("Reservas de socios");
        series.add("Entrenamientos");
        c.getGrafica().setDatos(instalaciones, series, valores, "Horas");
    }

    private List<String> lista1(String valor) {
        List<String> lista = new ArrayList<>();
        lista.add(valor);
        return lista;
    }
}
