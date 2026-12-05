package clubseneca.controlador;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import clubseneca.comercial.ArticuloTienda;
import clubseneca.comercial.Bebida;
import clubseneca.comercial.Producto;
import clubseneca.comercial.Snack;
import clubseneca.comercial.StockArticulo;
import clubseneca.comercial.SugerenciaProducto;
import clubseneca.comercial.UbicacionInventario;
import clubseneca.deportes.EstadisticaJugador;
import clubseneca.deportes.Partido;
import clubseneca.individual.DisciplinaIndividual;
import clubseneca.individual.InscripcionDisciplina;
import clubseneca.individual.Reserva;
import clubseneca.individual.SesionEntrenamiento;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.turnos.SolicitudCambioTurno;
import clubseneca.turnos.TurnoSemanal;
import clubseneca.usuarios.Administrador;
import clubseneca.usuarios.Empleado;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.VentanaAdministrador;
import clubseneca.vista.componentes.Campos;
import clubseneca.vista.componentes.Opcion;
import clubseneca.vista.paneles.PanelAdminInventario;
import clubseneca.vista.paneles.PanelAdminProductos;
import clubseneca.vista.paneles.PanelAdminReportes;
import clubseneca.vista.paneles.PanelAdminSugerencias;
import clubseneca.vista.paneles.PanelAdminTurnos;

/** Parte del controlador del administrador dedicada a turnos, productos, inventario, sugerencias y reportes. */
public class ControladorAdminComercial extends ControladorBase {
    private static final String[] DIAS = {"LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO"};
    private static final String[] REPORTES = {"Ventas por rubro y periodo", "Reservas", "Partidos", "Entrenamientos", "Rankings"};
    private static final String[] RUBROS = {"tienda", "cafeteria", "mensualidades"};

    private VentanaAdministrador ventana;

    public ControladorAdminComercial(VentanaAdministrador ventana, ClubDeportivoSeneca club, Usuario usuario) {
        super(club, usuario);
        this.ventana = ventana;

        PanelAdminTurnos turnos = ventana.getTurnos();
        turnos.getComboDia().cargar(lista(DIAS));
        turnos.getBotonAsignar().addActionListener(e -> asignarTurno());
        turnos.getBotonAprobar().addActionListener(e -> resolverSolicitud(true));
        turnos.getBotonRechazar().addActionListener(e -> resolverSolicitud(false));

        PanelAdminProductos productos = ventana.getProductos();
        productos.getComboTipo().cargar(lista(new String[] {"Artículo de tienda", "Bebida", "Snack"}));
        productos.getBotonCrear().addActionListener(e -> crearProducto());

        PanelAdminInventario inventario = ventana.getInventario();
        inventario.getBotonCrearUbicacion().addActionListener(e -> crearUbicacion());
        inventario.getBotonReabastecer().addActionListener(e -> reabastecer());
        inventario.getBotonMover().addActionListener(e -> mover());

        PanelAdminSugerencias sugerencias = ventana.getSugerencias();
        sugerencias.getBotonAprobar().addActionListener(e -> resolverSugerencia(true));
        sugerencias.getBotonRechazar().addActionListener(e -> resolverSugerencia(false));

        PanelAdminReportes reportes = ventana.getReportes();
        reportes.getComboReporte().cargar(lista(REPORTES));
        reportes.getComboRubro().cargar(lista(RUBROS));
        reportes.getBotonGenerar().addActionListener(e -> generarReporte());
    }

    public void refrescar() {
        refrescarTurnos();
        refrescarProductos();
        refrescarInventario();
        refrescarSugerencias();
    }

    private Administrador administrador() {
        return (Administrador) usuario;
    }

    // ------------------------------------------------------------------
    // Turnos
    // ------------------------------------------------------------------

    private void refrescarTurnos() {
        PanelAdminTurnos panel = ventana.getTurnos();
        List<Opcion> empleados = new ArrayList<>();
        for (Usuario actual : club.getGestionUsuarios().getUsuarios()) {
            if (actual.esEmpleado()) {
                empleados.add(new Opcion(actual.getLogin() + " (" + Formato.tipoUsuario(actual) + ")", actual));
            }
        }
        panel.getComboEmpleado().cargar(empleados);
        List<Object[]> filas = new ArrayList<>();
        for (TurnoSemanal turno : club.getGestionTurnos().getTurnos()) {
            filas.add(new Object[] {turno.getEmpleado().getLogin(), Formato.tipoUsuario(turno.getEmpleado()), turno.getDia(),
                turno.getHoraInicio(), turno.getHoraFin()});
        }
        panel.getTablaTurnos().setDatos(new String[] {"Empleado", "Cargo", "Día", "Inicio", "Fin"}, filas);

        List<Object[]> solicitudes = new ArrayList<>();
        List<SolicitudCambioTurno> objetos = new ArrayList<>();
        for (SolicitudCambioTurno solicitud : club.getGestionTurnos().getSolicitudes()) {
            TurnoSemanal actual = solicitud.getTurnoActual();
            TurnoSemanal propuesto = solicitud.getTurnoPropuesto();
            solicitudes.add(new Object[] {solicitud.getEmpleado().getLogin(), Formato.fecha(solicitud.getFechaSolicitud()),
                actual.getDia() + " " + actual.getHoraInicio() + "-" + actual.getHoraFin(),
                propuesto.getDia() + " " + propuesto.getHoraInicio() + "-" + propuesto.getHoraFin(), solicitud.getEstado()});
            objetos.add(solicitud);
        }
        panel.getTablaSolicitudes().setDatos(new String[] {"Empleado", "Fecha", "Turno actual", "Turno propuesto", "Estado"}, solicitudes, objetos);
    }

    private void asignarTurno() {
        PanelAdminTurnos panel = ventana.getTurnos();
        Empleado empleado = (Empleado) panel.getComboEmpleado().getValor();
        if (empleado == null) {
            fallo(panel, "No hay empleados registrados.");
            return;
        }
        String inicio = Campos.horaDe(panel.getHoraInicio());
        String fin = Campos.horaDe(panel.getHoraFin());
        if (fin.compareTo(inicio) <= 0) {
            fallo(panel, "La hora final debe ser posterior a la inicial.");
            return;
        }
        club.getGestionTurnos().asignarTurno(new TurnoSemanal(panel.getComboDia().getTextoSeleccionado(), inicio, fin, empleado));
        exito(panel, "Turno asignado a " + empleado.getLogin() + ".");
        refrescarTurnos();
    }

    private void resolverSolicitud(boolean aprobar) {
        PanelAdminTurnos panel = ventana.getTurnos();
        SolicitudCambioTurno solicitud = (SolicitudCambioTurno) panel.getTablaSolicitudes().getSeleccionado();
        if (solicitud == null) {
            fallo(panel, "Selecciona una solicitud en la tabla.");
            return;
        }
        if (aprobar) {
            if (!club.getGestionTurnos().aprobarSolicitud(solicitud, administrador())) {
                fallo(panel, "No se aprobó: la solicitud ya fue resuelta o no se mantiene la cobertura mínima.");
                return;
            }
            exito(panel, "Cambio aprobado.");
        } else {
            club.getGestionTurnos().rechazarSolicitud(solicitud, administrador());
            exito(panel, "Solicitud rechazada.");
        }
        refrescarTurnos();
    }

    // ------------------------------------------------------------------
    // Productos
    // ------------------------------------------------------------------

    private void refrescarProductos() {
        List<Object[]> filas = new ArrayList<>();
        for (Producto producto : club.getGestionComercial().getProductos()) {
            String tipo = producto.esArticuloTienda() ? "Artículo" : (producto.esSnack() ? "Snack" : "Bebida");
            filas.add(new Object[] {producto.getNombre(), tipo, Formato.dinero(producto.getPrecio()),
                Math.round(producto.getTasaImpuesto() * 100) + " %"});
        }
        ventana.getProductos().getTablaProductos().setDatos(new String[] {"Producto", "Tipo", "Precio", "Impuesto"}, filas);
    }

    private void crearProducto() {
        PanelAdminProductos panel = ventana.getProductos();
        String nombre = panel.getCampoNombre().getText().trim();
        if (vacio(nombre)) {
            fallo(panel, "Escribe el nombre del producto.");
            return;
        }
        if (club.getGestionComercial().buscarProducto(nombre) != null) {
            fallo(panel, "Ya existe un producto con ese nombre.");
            return;
        }
        double precio = Campos.decimalDe(panel.getPrecio());
        String tipo = panel.getComboTipo().getTextoSeleccionado();
        if (tipo.startsWith("Art")) {
            String categoria = panel.getCampoCategoria().getText().trim();
            club.getGestionComercial().agregarProducto(new ArticuloTienda(nombre, precio, vacio(categoria) ? "General" : categoria));
        } else if (tipo.equals("Bebida")) {
            club.getGestionComercial().agregarProducto(new Bebida(nombre, precio, panel.getCaliente().isSelected()));
        } else {
            List<String> alergenos = new ArrayList<>();
            for (String alergeno : panel.getCampoAlergenos().getText().split(",")) {
                if (!vacio(alergeno)) {
                    alergenos.add(alergeno.trim());
                }
            }
            club.getGestionComercial().agregarProducto(new Snack(nombre, precio, alergenos));
        }
        panel.getCampoNombre().setText("");
        panel.getCampoCategoria().setText("");
        panel.getCampoAlergenos().setText("");
        exito(panel, "Producto " + nombre + " creado.");
        refrescarProductos();
        refrescarInventario();
    }

    // ------------------------------------------------------------------
    // Inventario
    // ------------------------------------------------------------------

    private void refrescarInventario() {
        PanelAdminInventario panel = ventana.getInventario();
        List<Opcion> articulos = new ArrayList<>();
        for (Producto producto : club.getGestionComercial().getProductos()) {
            if (producto.esArticuloTienda()) {
                articulos.add(new Opcion(producto.getNombre(), producto));
            }
        }
        List<Opcion> ubicaciones = new ArrayList<>();
        List<Object[]> filas = new ArrayList<>();
        for (UbicacionInventario ubicacion : club.getGestionComercial().getUbicaciones()) {
            ubicaciones.add(new Opcion(ubicacion.getNombre(), ubicacion));
            for (StockArticulo stock : ubicacion.getStocks()) {
                filas.add(new Object[] {ubicacion.getNombre(), stock.getArticulo().getNombre(), stock.getCantidad()});
            }
        }
        panel.getComboArticulo().cargar(articulos);
        panel.getComboOrigen().cargar(ubicaciones);
        panel.getComboDestino().cargar(ubicaciones);
        panel.getTablaInventario().setDatos(new String[] {"Ubicación", "Artículo", "Existencias"}, filas);
    }

    private void crearUbicacion() {
        PanelAdminInventario panel = ventana.getInventario();
        String nombre = panel.getCampoUbicacion().getText().trim();
        if (vacio(nombre)) {
            fallo(panel, "Escribe el nombre de la ubicación.");
            return;
        }
        club.getGestionComercial().agregarUbicacion(new UbicacionInventario(nombre));
        panel.getCampoUbicacion().setText("");
        exito(panel, "Ubicación agregada.");
        refrescarInventario();
    }

    private void reabastecer() {
        PanelAdminInventario panel = ventana.getInventario();
        ArticuloTienda articulo = (ArticuloTienda) panel.getComboArticulo().getValor();
        UbicacionInventario ubicacion = (UbicacionInventario) panel.getComboOrigen().getValor();
        if (articulo == null || ubicacion == null) {
            fallo(panel, "Elige un artículo y una ubicación.");
            return;
        }
        if (!club.getGestionComercial().reabastecerArticulo(articulo, ubicacion, Campos.enteroDe(panel.getUnidades()))) {
            fallo(panel, "No se pudo reabastecer.");
            return;
        }
        exito(panel, "Inventario actualizado.");
        refrescarInventario();
    }

    private void mover() {
        PanelAdminInventario panel = ventana.getInventario();
        ArticuloTienda articulo = (ArticuloTienda) panel.getComboArticulo().getValor();
        UbicacionInventario origen = (UbicacionInventario) panel.getComboOrigen().getValor();
        UbicacionInventario destino = (UbicacionInventario) panel.getComboDestino().getValor();
        if (articulo == null || origen == null || destino == null || origen == destino) {
            fallo(panel, "Elige un artículo y dos ubicaciones distintas.");
            return;
        }
        if (!club.getGestionComercial().moverArticulo(articulo, origen, destino, Campos.enteroDe(panel.getUnidades()))) {
            fallo(panel, "No se pudo mover: revisa las existencias en el origen.");
            return;
        }
        exito(panel, "Movimiento realizado.");
        refrescarInventario();
    }

    // ------------------------------------------------------------------
    // Sugerencias
    // ------------------------------------------------------------------

    private void refrescarSugerencias() {
        List<Object[]> filas = new ArrayList<>();
        List<SugerenciaProducto> objetos = new ArrayList<>();
        for (SugerenciaProducto sugerencia : club.getGestionComercial().getSugerencias()) {
            filas.add(new Object[] {Formato.fecha(sugerencia.getFecha()), sugerencia.getEmpleado().getLogin(), sugerencia.getTipo(),
                sugerencia.getNombrePropuesto(), sugerencia.getDescripcion(), sugerencia.getEstado()});
            objetos.add(sugerencia);
        }
        ventana.getSugerencias().getTablaSugerencias().setDatos(new String[] {"Fecha", "Empleado", "Tipo", "Producto", "Descripción", "Estado"}, filas, objetos);
    }

    private void resolverSugerencia(boolean aprobar) {
        PanelAdminSugerencias panel = ventana.getSugerencias();
        SugerenciaProducto sugerencia = (SugerenciaProducto) panel.getTablaSugerencias().getSeleccionado();
        if (sugerencia == null) {
            fallo(panel, "Selecciona una sugerencia en la tabla.");
            return;
        }
        if (!sugerencia.getEstado().equals("PENDIENTE")) {
            fallo(panel, "Esa sugerencia ya fue resuelta.");
            return;
        }
        if (aprobar) {
            club.getGestionComercial().aprobarSugerencia(sugerencia, administrador());
        } else {
            club.getGestionComercial().rechazarSugerencia(sugerencia, administrador());
        }
        exito(panel, "Sugerencia " + sugerencia.getEstado().toLowerCase() + ".");
        refrescarSugerencias();
    }

    // ------------------------------------------------------------------
    // Reportes
    // ------------------------------------------------------------------

    private void generarReporte() {
        PanelAdminReportes panel = ventana.getReportes();
        String reporte = panel.getComboReporte().getTextoSeleccionado();
        List<Object[]> filas = new ArrayList<>();
        String[] columnas;
        panel.getEtiquetaTotal().setText(" ");
        if (reporte.startsWith("Ventas")) {
            Date desde = Campos.fechaDe(panel.getDesde());
            Date hasta = Campos.fechaDe(panel.getHasta());
            if (hasta.before(desde)) {
                fallo(panel, "La fecha final no puede ser anterior a la inicial.");
                return;
            }
            String rubro = panel.getComboRubro().getTextoSeleccionado();
            double total = club.getGestionComercial().calcularVentasPorRubro(rubro, desde, hasta);
            filas.add(new Object[] {rubro, Formato.fecha(desde) + " a " + Formato.fecha(hasta), Formato.dinero(total)});
            columnas = new String[] {"Rubro", "Periodo", "Ventas (sin impuestos)"};
            panel.getEtiquetaTotal().setText("Total del rubro en el periodo: " + Formato.dinero(total));
        } else if (reporte.equals("Reservas")) {
            for (Reserva reserva : club.getGestionDeportiva().getReservas()) {
                filas.add(new Object[] {reserva.getSocio().getLogin(), reserva.getInstalacion().getNombre(), Formato.fecha(reserva.getFecha()),
                    reserva.getHoraInicio() + " - " + reserva.getHoraFin(), reserva.getCantidadJugadores()});
            }
            columnas = new String[] {"Socio", "Instalación", "Fecha", "Horario", "Jugadores"};
        } else if (reporte.equals("Partidos")) {
            for (Partido partido : club.getGestionDeportiva().getPartidos()) {
                filas.add(new Object[] {Formato.fecha(partido.getFecha()), partido.esInterno() ? "Interno" : "Competencia",
                    partido.getMarcadorEquipo1() + " - " + partido.getMarcadorEquipo2(), partido.getEstadisticas().size()});
            }
            columnas = new String[] {"Fecha", "Tipo", "Marcador", "Estadísticas registradas"};
        } else if (reporte.equals("Entrenamientos")) {
            for (SesionEntrenamiento sesion : club.getGestionDeportiva().getSesionesEntrenamiento()) {
                filas.add(new Object[] {Formato.fecha(sesion.getFecha()), sesion.getEntrenador().getLogin(),
                    sesion.esEntrenamientoEquipo() ? sesion.getEquipo().getNombre() : sesion.getDisciplina().getNombre(),
                    sesion.getConvocados().size(), sesion.getAsistencias().size()});
            }
            columnas = new String[] {"Fecha", "Entrenador", "Objetivo", "Convocados", "Asistencias"};
        } else {
            for (DisciplinaIndividual disciplina : club.getGestionDeportiva().getDisciplinas()) {
                for (InscripcionDisciplina inscripcion : disciplina.getInscripciones()) {
                    filas.add(new Object[] {disciplina.getNombre(), inscripcion.getTitular().getLogin(), inscripcion.getNivel(),
                        Formato.decimal(inscripcion.getRankingElo())});
                }
            }
            columnas = new String[] {"Disciplina", "Jugador", "Nivel", "ELO"};
        }
        panel.getTablaReporte().setDatos(columnas, filas);
        exito(panel, "Reporte generado: " + filas.size() + " fila(s).");
    }
}
