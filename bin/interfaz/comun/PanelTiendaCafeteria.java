package interfaz.comun;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import Excepciones.ClubException;
import TiendaCafeteria.Articulo;
import TiendaCafeteria.Bebida;
import TiendaCafeteria.Cafeteria;
import TiendaCafeteria.Snack;
import TiendaCafeteria.Venta;
import Usuarios.Empleado;
import Usuarios.Usuario;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.FormularioEnLinea;
import interfaz.componentes.PanelAjustable;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;
import interfaz.componentes.TarjetaResumen;

public class PanelTiendaCafeteria extends PanelSeccion {

    private static final int ALTO_MINIMO = 430;

    private final JTabbedPane pestanas;

    private final Map<Articulo, Integer> carrito;
    private final TablaObjetos<Articulo> tablaCatalogo;
    private final TablaObjetos<Articulo> tablaCarrito;
    private final JSpinner spinnerCantidad;
    private final JTextField campoCodigo;
    private final JSpinner spinnerPuntos;
    private final JLabel etiquetaPuntos;
    private final JLabel subtotalTienda;
    private final JLabel descuentoTienda;
    private final JLabel ivaTienda;
    private final JLabel totalTienda;

    private final Map<Object, Integer> pedido;
    private final TablaObjetos<Bebida> tablaBebidas;
    private final TablaObjetos<Snack> tablaSnacks;
    private final TablaObjetos<Object> tablaPedido;
    private final JTextField campoPropina;
    private final JLabel subtotalCafeteria;
    private final JLabel impuestoCafeteria;
    private final JLabel propinaCafeteria;
    private final JLabel totalCafeteria;
    private final JLabel alergenos;

    private final TarjetaResumen tarjetaPuntos;
    private final TarjetaResumen tarjetaCompras;
    private final TarjetaResumen tarjetaGastado;
    private final TablaObjetos<Venta> tablaHistorial;

    private boolean actualizando;

    public PanelTiendaCafeteria(ContextoAplicacion ctx) {
        this(ctx, "Compra artículos deportivos y productos de la cafetería del club", true);
    }

    protected PanelTiendaCafeteria(ContextoAplicacion ctx, String subtitulo, boolean conHistorial) {
        super(ctx, "Tienda y cafetería", subtitulo);
        carrito = new LinkedHashMap<>();
        pedido = new LinkedHashMap<>();

        tablaCatalogo = new TablaObjetos<>(new String[]{"Artículo", "Precio", "Disponible"},
                a -> new Object[]{a.getNombre(), Estilo.moneda(a.getPrecio()), a.getCantidadDisponible()});
        tablaCatalogo.setAnchoColumna(0, 200);
        spinnerCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        spinnerCantidad.setFont(Estilo.NORMAL);
        PanelTarjeta tarjetaArticulos = new PanelTarjeta("Artículos", tablaCatalogo);
        tarjetaArticulos.setPie(new FormularioEnLinea()
                .agregar("Cantidad", ancho(spinnerCantidad, 90), 0)
                .agregarComponente(Boton.secundario("Agregar", e -> agregarAlCarrito()))
                .agregarEspacio());

        tablaCarrito = new TablaObjetos<>(new String[]{"Artículo", "Cant.", "Subtotal"},
                a -> new Object[]{a.getNombre(), carrito.get(a), Estilo.moneda(a.getPrecio() * carrito.get(a))});
        tablaCarrito.setAnchoColumna(0, 180);
        campoCodigo = Estilo.campoTexto(10);
        spinnerPuntos = new JSpinner(new SpinnerNumberModel(0, 0, 0, 1));
        spinnerPuntos.setFont(Estilo.NORMAL);
        etiquetaPuntos = Estilo.etiquetaSecundaria(" ");
        subtotalTienda = valor();
        descuentoTienda = valor();
        ivaTienda = valor();
        totalTienda = total();
        FormularioEnLinea descuentos = new FormularioEnLinea()
                .agregar("Código de empleado", campoCodigo, 1)
                .agregar("Puntos a canjear", spinnerPuntos, 1);
        PanelTarjeta tarjetaCarrito = new PanelTarjeta("Carrito", tablaCarrito);
        tarjetaCarrito.setPie(columna(8, descuentos, etiquetaPuntos,
                resumen(new String[]{"Subtotal", "Descuento", "IVA 19 %", "Total"}, subtotalTienda, descuentoTienda, ivaTienda, totalTienda),
                acciones(Boton.primario("Pagar", e -> comprarEnTienda()),
                        Boton.secundario("Quitar", e -> quitarDelCarrito()),
                        Boton.secundario("Vaciar", e -> {
                            carrito.clear();
                            actualizarCarrito();
                        }))));
        alCambiar(campoCodigo, this::actualizarTotalesTienda);
        spinnerPuntos.addChangeListener(e -> actualizarTotalesTienda());
        JPanel pestanaTienda = proporcion(tarjetaArticulos, 0.5, tarjetaCarrito, 16);

        tablaBebidas = new TablaObjetos<>(new String[]{"Bebida", "Precio", "Tipo"},
                b -> new Object[]{b.getNombre(), Estilo.moneda(b.getPrecio()), b.isCaliente() ? "Caliente" : "Fría"});
        tablaSnacks = new TablaObjetos<>(new String[]{"Snack", "Precio", "Alérgenos"},
                s -> new Object[]{s.getNombre(), Estilo.moneda(s.getPrecio()), s.tieneAlergenos() ? String.join(", ", s.getAlergenos()) : "Ninguno"});
        PanelTarjeta tarjetaBebidas = new PanelTarjeta("Bebidas", tablaBebidas);
        tarjetaBebidas.agregarBotonPie(Boton.secundario("Agregar bebida", e -> agregarAlPedido(tablaBebidas.getSeleccionado())));
        PanelTarjeta tarjetaSnacks = new PanelTarjeta("Snacks", tablaSnacks);
        tarjetaSnacks.agregarBotonPie(Boton.secundario("Agregar snack", e -> agregarAlPedido(tablaSnacks.getSeleccionado())));
        JPanel menu = proporcionVertical(tarjetaBebidas, 0.5, tarjetaSnacks, 16);

        tablaPedido = new TablaObjetos<>(new String[]{"Producto", "Cant.", "Valor"},
                o -> new Object[]{nombre(o), pedido.get(o), Estilo.moneda(precio(o) * pedido.get(o))});
        tablaPedido.setAnchoColumna(0, 180);
        campoPropina = Estilo.campoTexto(10);
        alCambiar(campoPropina, () -> actualizarTotalesCafeteria(false));
        subtotalCafeteria = valor();
        impuestoCafeteria = valor();
        propinaCafeteria = valor();
        totalCafeteria = total();
        alergenos = Estilo.etiquetaSecundaria(" ");
        alergenos.setForeground(Estilo.ALERTA);
        FormularioEnLinea propina = new FormularioEnLinea()
                .agregar("Propina (sugerida 10 %)", campoPropina, 0.6)
                .agregarEspacio();
        PanelTarjeta tarjetaPedido = new PanelTarjeta("Pedido", tablaPedido);
        tarjetaPedido.setPie(columna(8, propina, alergenos,
                resumen(new String[]{"Subtotal", "Impuesto 8 %", "Propina", "Total"}, subtotalCafeteria, impuestoCafeteria, propinaCafeteria,
                        totalCafeteria),
                acciones(Boton.primario("Pagar", e -> pagarCafeteria()),
                        Boton.secundario("Quitar", e -> quitarDelPedido()),
                        Boton.secundario("Vaciar", e -> {
                            pedido.clear();
                            actualizarPedido();
                        }))));
        JPanel pestanaCafeteria = proporcion(menu, 0.5, tarjetaPedido, 16);

        tarjetaPuntos = new TarjetaResumen("Puntos de fidelidad", Estilo.PRIMARIO);
        tarjetaCompras = new TarjetaResumen("Compras realizadas", Estilo.EXITO);
        tarjetaGastado = new TarjetaResumen("Total pagado", Estilo.ALERTA);
        tablaHistorial = new TablaObjetos<>(new String[]{"Fecha", "Rubro", "Valor", "Descuento", "Impuesto", "Propina", "Total"},
                v -> new Object[]{Estilo.fecha(v.getFecha()), rubro(v.getRubro()), Estilo.moneda(v.getValor()), Estilo.moneda(v.getDescuento()),
                        Estilo.moneda(v.getImpuesto()), Estilo.moneda(v.getPropina()), Estilo.moneda(v.calcularTotal())});
        JPanel pestanaHistorial = new JPanel(new BorderLayout(0, 16));
        pestanaHistorial.setOpaque(false);
        pestanaHistorial.add(fila(3, 14, tarjetaPuntos, tarjetaCompras, tarjetaGastado), BorderLayout.NORTH);
        pestanaHistorial.add(new PanelTarjeta("Historial de compras", tablaHistorial), BorderLayout.CENTER);

        pestanas = new JTabbedPane();
        pestanas.setFont(Estilo.NEGRITA);
        agregarPestana("Tienda", pestanaTienda);
        agregarPestana("Cafetería", pestanaCafeteria);
        if (conHistorial) {
            agregarPestana("Mis compras", pestanaHistorial);
        }
        setContenido(pestanas);
    }

    protected void agregarPestana(String titulo, JComponent contenido) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Estilo.FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        panel.add(contenido);
        JScrollPane scroll = new JScrollPane(new PanelAjustable(panel, ALTO_MINIMO));
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Estilo.FONDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        pestanas.addTab(titulo, scroll);
    }

    private static <T extends JComponent> T ancho(T componente, int ancho) {
        componente.setPreferredSize(new Dimension(ancho, componente.getPreferredSize().height));
        return componente;
    }

    private static void alCambiar(JTextField campo, Runnable accion) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                accion.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                accion.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                accion.run();
            }
        });
    }

    private static JLabel valor() {
        return Estilo.etiqueta(Estilo.moneda(0));
    }

    private static JLabel total() {
        JLabel l = valor();
        l.setFont(Estilo.fuente(java.awt.Font.BOLD, 16));
        return l;
    }

    private static JPanel resumen(String[] etiquetas, JLabel... valores) {
        JPanel caja = new JPanel(new GridLayout(2, etiquetas.length, 12, 2));
        caja.setBackground(Estilo.FONDO);
        caja.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Estilo.BORDE),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        for (String etiqueta : etiquetas) {
            caja.add(Estilo.etiquetaSecundaria(etiqueta));
        }
        for (JLabel valor : valores) {
            caja.add(valor);
        }
        return caja;
    }

    private static JPanel acciones(JComponent principal, JComponent... secundarias) {
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);
        for (int i = 0; i < secundarias.length; i++) {
            if (i > 0) {
                izquierda.add(Box.createHorizontalStrut(8));
            }
            izquierda.add(secundarias[i]);
        }
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        panel.add(izquierda, BorderLayout.CENTER);
        panel.add(principal, BorderLayout.EAST);
        return panel;
    }

    private static String rubro(String rubro) {
        if (Venta.TIENDA.equalsIgnoreCase(rubro)) {
            return "Tienda";
        }
        if (Venta.CAFETERIA.equalsIgnoreCase(rubro)) {
            return "Cafetería";
        }
        if (Venta.MENSUALIDAD.equalsIgnoreCase(rubro)) {
            return "Mensualidad";
        }
        return rubro;
    }

    private static String nombre(Object producto) {
        if (producto instanceof Bebida) {
            return ((Bebida) producto).getNombre() + (((Bebida) producto).isCaliente() ? " (caliente)" : "");
        }
        return ((Snack) producto).getNombre();
    }

    private static double precio(Object producto) {
        return producto instanceof Bebida ? ((Bebida) producto).getPrecio() : ((Snack) producto).getPrecio();
    }

    private Usuario comprador() {
        return usuario();
    }

    private void agregarAlCarrito() {
        Articulo articulo = tablaCatalogo.getSeleccionado();
        if (articulo == null) {
            Dialogos.error(this, "Selecciona un artículo de la tabla.");
            return;
        }
        int cantidad = (Integer) spinnerCantidad.getValue();
        int total = carrito.getOrDefault(articulo, 0) + cantidad;
        if (total > articulo.getCantidadDisponible()) {
            Dialogos.error(this, "Solo hay " + articulo.getCantidadDisponible() + " unidades disponibles de " + articulo.getNombre() + ".");
            return;
        }
        carrito.put(articulo, total);
        actualizarCarrito();
    }

    private void quitarDelCarrito() {
        Articulo articulo = tablaCarrito.getSeleccionado();
        if (articulo == null) {
            Dialogos.error(this, "Selecciona el artículo que quieres quitar del carrito.");
            return;
        }
        carrito.remove(articulo);
        actualizarCarrito();
    }

    private void actualizarCarrito() {
        tablaCarrito.setDatos(new ArrayList<>(carrito.keySet()));
        actualizarTotalesTienda();
    }

    private void actualizarTotalesTienda() {
        double subtotal = 0;
        for (Map.Entry<Articulo, Integer> e : carrito.entrySet()) {
            subtotal += e.getKey().getPrecio() * e.getValue();
        }
        String codigo = campoCodigo.getText().trim();
        int puntos = (Integer) spinnerPuntos.getValue();
        double descuento = 0;
        String detalle = "Tienes " + comprador().getPuntosFidelidad() + " puntos; cada punto vale " + Estilo.moneda(Usuario.valor_punto) + ".";
        if (!codigo.isEmpty()) {
            Empleado dueno = club().buscarEmpleadoPorCodigo(codigo);
            if (dueno == null) {
                detalle = "El código ingresado no corresponde a ningún empleado.";
            } else {
                double porcentaje = dueno.getPorcentajeDescuento(comprador());
                descuento = subtotal * porcentaje;
                detalle = "Código válido: " + Estilo.numero(porcentaje * 100) + " % de descuento (no se acumula con puntos).";
            }
        } else if (puntos > 0) {
            descuento = Math.min(puntos * Usuario.valor_punto, subtotal);
        }
        double iva = club().getTienda().calcularIva(subtotal - descuento);
        subtotalTienda.setText(Estilo.moneda(subtotal));
        descuentoTienda.setText("- " + Estilo.moneda(descuento));
        ivaTienda.setText(Estilo.moneda(iva));
        totalTienda.setText(Estilo.moneda(subtotal - descuento + iva));
        etiquetaPuntos.setText(detalle);
    }

    private void comprarEnTienda() {
        if (carrito.isEmpty()) {
            Dialogos.error(this, "Agrega al menos un artículo al carrito.");
            return;
        }
        int puntosAntes = comprador().getPuntosFidelidad();
        int canjeados = (Integer) spinnerPuntos.getValue();
        int usados = campoCodigo.getText().isBlank() ? canjeados : 0;
        Venta[] venta = new Venta[1];
        boolean ok = ejecutar(null, () -> {
            String codigo = campoCodigo.getText().trim();
            venta[0] = club().venderEnTienda(comprador(), new LinkedHashMap<>(carrito), codigo.isEmpty() ? null : codigo, canjeados);
            carrito.clear();
            campoCodigo.setText("");
            spinnerPuntos.setValue(0);
        });
        if (ok && venta[0] != null) {
            int ganados = comprador().getPuntosFidelidad() - puntosAntes + usados;
            Dialogos.info(this, "¡Compra realizada!\nTotal pagado: " + Estilo.moneda(venta[0].calcularTotal())
                    + "\nPuntos de fidelidad ganados: " + Math.max(0, ganados));
        }
    }

    private void agregarAlPedido(Object producto) {
        if (producto == null) {
            Dialogos.error(this, "Selecciona un producto de la tabla.");
            return;
        }
        pedido.merge(producto, 1, Integer::sum);
        actualizarPedido();
    }

    private void quitarDelPedido() {
        Object producto = tablaPedido.getSeleccionado();
        if (producto == null) {
            Dialogos.error(this, "Selecciona el producto que quieres quitar del pedido.");
            return;
        }
        int restante = pedido.get(producto) - 1;
        if (restante <= 0) {
            pedido.remove(producto);
        } else {
            pedido.put(producto, restante);
        }
        actualizarPedido();
    }

    private void actualizarPedido() {
        tablaPedido.setDatos(new ArrayList<>(pedido.keySet()));
        actualizarTotalesCafeteria(true);
    }

    private double subtotalPedido() {
        double subtotal = 0;
        for (Map.Entry<Object, Integer> e : pedido.entrySet()) {
            subtotal += precio(e.getKey()) * e.getValue();
        }
        return subtotal;
    }

    private void actualizarTotalesCafeteria(boolean sugerirPropina) {
        if (actualizando) {
            return;
        }
        actualizando = true;
        Cafeteria cafeteria = club().getCafeteria();
        double subtotal = subtotalPedido();
        if (sugerirPropina) {
            campoPropina.setText(String.valueOf(Math.round(cafeteria.calcularPropinaSugerida(subtotal))));
        }
        double propina = 0;
        try {
            propina = campoPropina.getText().isBlank() ? 0 : Double.parseDouble(campoPropina.getText().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            propina = 0;
        }
        double impuesto = cafeteria.calcularImpuestoConsumo(subtotal);
        subtotalCafeteria.setText(Estilo.moneda(subtotal));
        impuestoCafeteria.setText(Estilo.moneda(impuesto));
        propinaCafeteria.setText(Estilo.moneda(propina));
        totalCafeteria.setText(Estilo.moneda(subtotal + impuesto + propina));
        List<String> avisos = cafeteria.informarAlergenos(snacksDelPedido());
        alergenos.setText(avisos.isEmpty() ? " " : "<html>Atención: " + String.join("<br>", avisos) + "</html>");
        actualizando = false;
    }

    private List<Bebida> bebidasDelPedido() {
        List<Bebida> bebidas = new ArrayList<>();
        for (Map.Entry<Object, Integer> e : pedido.entrySet()) {
            if (e.getKey() instanceof Bebida) {
                for (int i = 0; i < e.getValue(); i++) {
                    bebidas.add((Bebida) e.getKey());
                }
            }
        }
        return bebidas;
    }

    private List<Snack> snacksDelPedido() {
        List<Snack> snacks = new ArrayList<>();
        for (Map.Entry<Object, Integer> e : pedido.entrySet()) {
            if (e.getKey() instanceof Snack) {
                for (int i = 0; i < e.getValue(); i++) {
                    snacks.add((Snack) e.getKey());
                }
            }
        }
        return snacks;
    }

    private void pagarCafeteria() {
        if (pedido.isEmpty()) {
            Dialogos.error(this, "Agrega al menos un producto al pedido.");
            return;
        }
        Cafeteria cafeteria = club().getCafeteria();
        List<Snack> snacks = snacksDelPedido();
        List<String> avisos = cafeteria.informarAlergenos(new ArrayList<>(new LinkedHashSet<>(snacks)));
        if (!avisos.isEmpty() && !Dialogos.confirmar(this, String.join("\n", avisos) + "\n\n¿Deseas continuar con el pedido?")) {
            return;
        }
        Venta[] venta = new Venta[1];
        boolean ok = ejecutar(null, () -> {
            double propina = campoPropina.getText().isBlank() ? 0 : Dialogos.decimal(campoPropina.getText(), "Propina");
            if (propina < 0) {
                throw new ClubException("La propina no puede ser negativa.");
            }
            for (Bebida b : bebidasDelPedido()) {
                if (!cafeteria.puedeDespachar(b, comprador())) {
                    throw new ClubException("No podemos despacharte " + b.getNombre()
                            + ": no se sirven bebidas calientes dentro de la instalación en la que estás.");
                }
            }
            venta[0] = club().venderEnCafeteria(comprador(), bebidasDelPedido(), snacks, propina);
            pedido.clear();
        });
        if (ok && venta[0] != null) {
            Dialogos.info(this, "¡Pedido pagado!\nTotal: " + Estilo.moneda(venta[0].calcularTotal()));
        }
    }

    @Override
    public void refrescar() {
        Usuario u = comprador();
        List<Articulo> articulos = new ArrayList<>(club().getTienda().getArticulosDisponibles());
        articulos.sort(Comparator.comparing(Articulo::estaAgotado).thenComparing(Articulo::getNombre));
        tablaCatalogo.setDatos(articulos);
        carrito.keySet().removeIf(a -> !articulos.contains(a));
        tablaCarrito.setDatos(new ArrayList<>(carrito.keySet()));
        int puntos = u.getPuntosFidelidad();
        SpinnerNumberModel modelo = (SpinnerNumberModel) spinnerPuntos.getModel();
        modelo.setMaximum(puntos);
        if ((Integer) modelo.getValue() > puntos) {
            modelo.setValue(puntos);
        }
        actualizarTotalesTienda();

        tablaBebidas.setDatos(club().getCafeteria().getBebidas());
        tablaSnacks.setDatos(club().getCafeteria().getSnacks());
        tablaPedido.setDatos(new ArrayList<>(pedido.keySet()));
        actualizarTotalesCafeteria(true);

        List<Venta> historial = new ArrayList<>(u.getHistorialCompras());
        historial.sort(Comparator.comparing(Venta::getFecha).reversed());
        tablaHistorial.setDatos(historial);
        double gastado = 0;
        for (Venta v : historial) {
            gastado += v.calcularTotal();
        }
        tarjetaPuntos.setValor(puntos);
        tarjetaPuntos.setDetalle("Equivalen a " + Estilo.moneda(puntos * Usuario.valor_punto) + " en la tienda");
        tarjetaCompras.setValor(historial.size());
        tarjetaCompras.setDetalle(historial.isEmpty() ? "Aún no has comprado nada" : "Última: " + Estilo.fecha(historial.get(0).getFecha()));
        tarjetaGastado.setValor(Estilo.moneda(gastado));
        tarjetaGastado.setDetalle("Incluye impuestos y propinas");
        setSubtitulo("Comprando como " + u.getLogin() + " (" + u.getRol() + ") · " + puntos + " puntos de fidelidad");
    }
}
