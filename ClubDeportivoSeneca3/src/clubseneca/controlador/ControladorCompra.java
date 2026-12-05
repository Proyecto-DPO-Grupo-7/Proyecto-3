package clubseneca.controlador;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import clubseneca.comercial.ArticuloTienda;
import clubseneca.comercial.DetalleVenta;
import clubseneca.comercial.Producto;
import clubseneca.comercial.Snack;
import clubseneca.comercial.StockArticulo;
import clubseneca.comercial.UbicacionInventario;
import clubseneca.comercial.Venta;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.torneos.BonoDescuento;
import clubseneca.usuarios.Empleado;
import clubseneca.usuarios.InvitadoTorneo;
import clubseneca.usuarios.Socio;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.componentes.Campos;
import clubseneca.vista.componentes.Opcion;
import clubseneca.vista.paneles.PanelCompra;

/**
 * Controlador de la tienda y la cafeteria. Replica la logica de la consola
 * (descuento de empleado, bonos, puntos, propina, bebidas calientes) pero con
 * un carrito que permite varios productos en una misma venta.
 */
public class ControladorCompra extends ControladorBase {
    private PanelCompra panel;
    private List<Producto> productosCarrito = new ArrayList<>();
    private List<Integer> cantidadesCarrito = new ArrayList<>();

    public ControladorCompra(PanelCompra panel, ClubDeportivoSeneca club, Usuario usuario) {
        super(club, usuario);
        this.panel = panel;
        panel.getBotonAgregar().addActionListener(e -> agregar());
        panel.getBotonQuitar().addActionListener(e -> quitar());
        panel.getBotonVaciar().addActionListener(e -> vaciar());
        panel.getBotonCalcular().addActionListener(e -> calcular());
        panel.getBotonConfirmar().addActionListener(e -> confirmar());

        boolean socio = usuario.esSocio();
        panel.getPuntos().setEnabled(socio || usuario.esEmpleado());
        panel.getComboBono().setEnabled(socio || usuario.esInvitadoTorneo());
        panel.getInstalacionRestringida().setEnabled(socio);
        refrescar();
    }

    public void refrescar() {
        List<Producto> productos = club.getGestionComercial().getProductos();
        List<Object[]> filas = new ArrayList<>();
        List<Opcion> opciones = new ArrayList<>();
        for (Producto producto : productos) {
            String tipo = "Artículo";
            String extra = "";
            if (producto.esSnack()) {
                tipo = "Snack";
                extra = "Alérgenos: " + ((Snack) producto).getAlergenos();
            } else if (producto.esBebidaCaliente()) {
                tipo = "Bebida caliente";
            } else if (producto.esProductoCafeteria()) {
                tipo = "Bebida";
            } else if (producto.esArticuloTienda()) {
                extra = "Stock: " + stockTotal((ArticuloTienda) producto);
            }
            filas.add(new Object[] {producto.getNombre(), tipo, Formato.dinero(producto.getPrecio()),
                Math.round(producto.getTasaImpuesto() * 100) + " %", extra});
            opciones.add(new Opcion(producto.getNombre() + " - " + Formato.dinero(producto.getPrecio()), producto));
        }
        panel.getTablaCatalogo().setDatos(new String[] {"Producto", "Tipo", "Precio", "Impuesto", "Detalle"}, filas, productos);
        panel.getComboProducto().cargar(opciones);

        List<Opcion> bonos = new ArrayList<>();
        bonos.add(new Opcion("Sin bono", null));
        for (BonoDescuento bono : bonosDelUsuario()) {
            if (!bono.isUsado()) {
                bonos.add(new Opcion(bono.getNombreTorneo() + " - " + Formato.dinero(bono.getValor()), bono));
            }
        }
        panel.getComboBono().cargar(bonos);

        if (usuario.esSocio()) {
            panel.getEtiquetaPuntos().setText("Puntos de fidelidad disponibles: " + Formato.decimal(((Socio) usuario).getPuntosFidelidad()));
        } else if (usuario.esEmpleado()) {
            panel.getEtiquetaPuntos().setText("Puntos de fidelidad disponibles: " + Formato.decimal(((Empleado) usuario).getPuntosFidelidad())
                + "   |   Descuento de empleado: 15 %");
        } else {
            panel.getEtiquetaPuntos().setText("Puedes usar los bonos que ganaste en torneos.");
        }
        mostrarCarrito();
    }

    private int stockTotal(ArticuloTienda articulo) {
        int total = 0;
        for (UbicacionInventario ubicacion : club.getGestionComercial().getUbicaciones()) {
            StockArticulo stock = ubicacion.buscarStock(articulo);
            if (stock != null) {
                total += stock.getCantidad();
            }
        }
        return total;
    }

    private List<BonoDescuento> bonosDelUsuario() {
        if (usuario.esSocio()) {
            return ((Socio) usuario).getBonos();
        }
        if (usuario.esInvitadoTorneo()) {
            return ((InvitadoTorneo) usuario).getBonos();
        }
        return new ArrayList<>();
    }

    private void mostrarCarrito() {
        List<Object[]> filas = new ArrayList<>();
        for (int i = 0; i < productosCarrito.size(); i++) {
            Producto producto = productosCarrito.get(i);
            int cantidad = cantidadesCarrito.get(i);
            filas.add(new Object[] {producto.getNombre(), cantidad, Formato.dinero(producto.getPrecio() * cantidad)});
        }
        panel.getTablaCarrito().setDatos(new String[] {"Producto", "Cant.", "Subtotal"}, filas);
    }

    private void agregar() {
        Producto producto = (Producto) panel.getComboProducto().getValor();
        if (producto == null) {
            fallo(panel, "No hay productos disponibles.");
            return;
        }
        if (producto.esSnack()) {
            Snack snack = (Snack) producto;
            if (snack.getAlergenos().isEmpty()) {
                fallo(panel, "No se puede comprar: el snack no tiene alérgenos registrados.");
                return;
            }
            int respuesta = JOptionPane.showConfirmDialog(panel, "El snack contiene: " + snack.getAlergenos() + "\n¿Confirmas los alérgenos?",
                "Alérgenos", JOptionPane.YES_NO_OPTION);
            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
        }
        int cantidad = Campos.enteroDe(panel.getCantidad());
        int indice = productosCarrito.indexOf(producto);
        if (indice >= 0) {
            cantidadesCarrito.set(indice, cantidadesCarrito.get(indice) + cantidad);
        } else {
            productosCarrito.add(producto);
            cantidadesCarrito.add(cantidad);
        }
        mostrarCarrito();
        calcular();
    }

    private void quitar() {
        int fila = panel.getTablaCarrito().getFilaSeleccionada();
        if (fila < 0) {
            fallo(panel, "Selecciona una fila del carrito.");
            return;
        }
        productosCarrito.remove(fila);
        cantidadesCarrito.remove(fila);
        mostrarCarrito();
        calcular();
    }

    private void vaciar() {
        productosCarrito.clear();
        cantidadesCarrito.clear();
        mostrarCarrito();
        panel.getAreaResumen().setText("");
        panel.limpiarMensaje();
    }

    /** Arma una venta con el carrito y las opciones elegidas; devuelve null (y avisa) si algo no es valido. */
    private Venta construirVenta() {
        if (productosCarrito.isEmpty()) {
            fallo(panel, "El carrito está vacío.");
            return null;
        }
        Venta venta = new Venta(new Date(), usuario);
        for (int i = 0; i < productosCarrito.size(); i++) {
            venta.agregarDetalle(productosCarrito.get(i), cantidadesCarrito.get(i));
        }
        venta.configurarPropina(Campos.decimalDe(panel.getPropina()) / 100);
        if (usuario.esEmpleado()) {
            venta.aplicarDescuentoEmpleado();
        }
        BonoDescuento bono = (BonoDescuento) panel.getComboBono().getValor();
        if (bono != null && !venta.aplicarBono(bono)) {
            fallo(panel, "El bono no está disponible.");
            return null;
        }
        double puntos = Campos.decimalDe(panel.getPuntos());
        if (puntos > 0 && !venta.redimirPuntos(puntos)) {
            fallo(panel, "No se pudieron aplicar los puntos (no se combinan con descuentos o bonos, o superan lo disponible/el total).");
            return null;
        }
        return venta;
    }

    private void calcular() {
        Venta venta = construirVenta();
        if (venta == null) {
            return;
        }
        panel.getAreaResumen().setText(resumen(venta));
        panel.limpiarMensaje();
    }

    private String resumen(Venta venta) {
        StringBuilder texto = new StringBuilder();
        for (DetalleVenta detalle : venta.getDetalles()) {
            texto.append(String.format("%-24s x%-4d %12s%n", detalle.getProducto().getNombre(), detalle.getCantidad(),
                Formato.dinero(detalle.calcularSubtotal())));
        }
        texto.append("------------------------------------------------\n");
        texto.append(String.format("%-30s %12s%n", "Subtotal", Formato.dinero(venta.calcularSubtotal())));
        texto.append(String.format("%-30s %12s%n", "Impuestos", Formato.dinero(venta.calcularImpuestos())));
        texto.append(String.format("%-30s %12s%n", "Propina (cafetería)", Formato.dinero(venta.calcularPropina())));
        texto.append(String.format("%-30s %12s%n", "Descuento", "-" + Formato.dinero(venta.calcularDescuento())));
        texto.append(String.format("%-30s %12s%n", "Puntos redimidos", "-" + Formato.dinero(venta.getPuntosRedimidos())));
        texto.append(String.format("%-30s %12s%n", "TOTAL A PAGAR", Formato.dinero(venta.calcularTotal())));
        if (usuario.esSocio() || usuario.esEmpleado()) {
            texto.append("Puntos que ganarás con esta compra: ").append(Formato.decimal(venta.calcularPuntosGenerados())).append("\n");
        }
        return texto.toString();
    }

    private void confirmar() {
        Venta venta = construirVenta();
        if (venta == null) {
            return;
        }
        if (usuario.esSocio() && venta.contieneBebidaCaliente() && panel.getInstalacionRestringida().isSelected()) {
            fallo(panel, "Compra rechazada: no se permiten bebidas calientes en esa instalación.");
            return;
        }
        String detalle = resumen(venta);
        double total = venta.calcularTotal();
        if (!club.registrarCompra(usuario, venta, null)) {
            fallo(panel, "Compra rechazada: revisa el inventario y las reglas.");
            return;
        }
        productosCarrito.clear();
        cantidadesCarrito.clear();
        refrescar();
        panel.getAreaResumen().setText(detalle);
        exito(panel, "Compra registrada. Total: " + Formato.dinero(total));
    }
}
