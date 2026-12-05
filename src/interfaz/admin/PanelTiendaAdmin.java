package interfaz.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;

import TiendaCafeteria.Articulo;
import TiendaCafeteria.Venta;
import Usuarios.Administrador;
import interfaz.ContextoAplicacion;
import interfaz.comun.PanelTiendaCafeteria;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.Formulario;
import interfaz.componentes.Opcion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.SelectorFecha;
import interfaz.componentes.TablaObjetos;
import interfaz.componentes.TarjetaResumen;

public class PanelTiendaAdmin extends PanelTiendaCafeteria {

    private final TablaObjetos<Articulo> inventario;
    private final JTextField ubicacion;
    private final JTextField cantidad;
    private final SelectorFecha desde;
    private final SelectorFecha hasta;
    private final JComboBox<Opcion<String>> rubro;
    private final TablaObjetos<Venta> ventas;
    private final TarjetaResumen numeroVentas;
    private final TarjetaResumen bruto;
    private final TarjetaResumen impuestos;
    private final TarjetaResumen neto;

    public PanelTiendaAdmin(ContextoAplicacion ctx) {
        super(ctx, "Compras, inventario de la tienda deportiva y reporte de ventas", false);
        inventario = new TablaObjetos<>(new String[]{"Artículo", "Categoría", "Precio", "Disponibles", "Ubicación", "Estado"},
                a -> new Object[]{a.getNombre(), a.getCategoria(), Estilo.moneda(a.getPrecio()), a.getCantidadDisponible(), a.getUbicacion(),
                        a.estaAgotado() ? "Agotado" : "Disponible"});
        inventario.setAnchoColumna(0, 180);
        ubicacion = Estilo.campoTexto(14);
        inventario.alSeleccionar(a -> {
            if (a != null) {
                ubicacion.setText(a.getUbicacion());
            }
        });
        cantidad = Estilo.campoTexto(5);
        Formulario formRestablecer = new Formulario()
                .agregar("Ubicación", ubicacion)
                .agregar("Cantidad a añadir", cantidad)
                .agregarBotones(Boton.primario("Restablecer", e -> restablecer()));
        formRestablecer.agregarFila(Estilo.etiquetaSecundaria("Aplica al artículo seleccionado en el inventario."));
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setOpaque(false);
        lateral.add(new PanelTarjeta("Restablecer artículo", formRestablecer), BorderLayout.NORTH);
        JComponent pestanaInventario = PanelAdmin.conLateral(new PanelTarjeta("Inventario", inventario), lateral, 320);

        java.time.LocalDate hoy = ctx.hoy();
        desde = new SelectorFecha(hoy.withDayOfMonth(1));
        hasta = new SelectorFecha(hoy);
        List<Opcion<String>> rubros = new ArrayList<>();
        rubros.add(new Opcion<>("Todos los rubros", null));
        rubros.add(new Opcion<>("Tienda", Venta.TIENDA));
        rubros.add(new Opcion<>("Cafetería", Venta.CAFETERIA));
        rubros.add(new Opcion<>("Mensualidades", Venta.MENSUALIDAD));
        rubro = Estilo.combo(rubros);
        desde.addChangeListener(e -> cargarVentas());
        hasta.addChangeListener(e -> cargarVentas());
        rubro.addActionListener(e -> cargarVentas());
        ventas = new TablaObjetos<>(new String[]{"Fecha", "Rubro", "Comprador", "Valor", "Descuento", "Impuesto", "Propina", "Total pagado", "Ingreso neto"},
                v -> new Object[]{Estilo.fecha(v.getFecha()), nombreRubro(v.getRubro()), v.getComprador() == null ? "" : v.getComprador().getLogin(),
                        Estilo.moneda(v.getValor()), Estilo.moneda(v.getDescuento()), Estilo.moneda(v.getImpuesto()), Estilo.moneda(v.getPropina()),
                        Estilo.moneda(v.calcularTotal()), Estilo.moneda(v.calcularIngresoNeto())});
        numeroVentas = new TarjetaResumen("Ventas en el periodo", Estilo.PRIMARIO);
        bruto = new TarjetaResumen("Total pagado por clientes", Estilo.PRIMARIO_OSCURO);
        impuestos = new TarjetaResumen("Impuestos y propinas", Estilo.ALERTA);
        neto = new TarjetaResumen("Ingreso neto del club", Estilo.EXITO);
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(Estilo.etiqueta("Desde:"));
        filtros.add(desde);
        filtros.add(Estilo.etiqueta("Hasta:"));
        filtros.add(hasta);
        filtros.add(Estilo.etiqueta("Rubro:"));
        filtros.add(rubro);
        JPanel cuerpoVentas = new JPanel(new BorderLayout(0, 8));
        cuerpoVentas.setOpaque(false);
        cuerpoVentas.add(filtros, BorderLayout.NORTH);
        cuerpoVentas.add(ventas, BorderLayout.CENTER);
        JPanel pestanaVentas = new JPanel(new BorderLayout(0, 16));
        pestanaVentas.setOpaque(false);
        pestanaVentas.add(fila(4, 16, numeroVentas, bruto, impuestos, neto), BorderLayout.NORTH);
        pestanaVentas.add(new PanelTarjeta("Reporte de ventas", cuerpoVentas), BorderLayout.CENTER);

        agregarPestana("Inventario", pestanaInventario);
        agregarPestana("Ventas e ingresos", pestanaVentas);
    }

    private Administrador admin() {
        return (Administrador) usuario();
    }

    private static String nombreRubro(String rubro) {
        if (Venta.TIENDA.equalsIgnoreCase(rubro)) {
            return "Tienda";
        }
        if (Venta.CAFETERIA.equalsIgnoreCase(rubro)) {
            return "Cafetería";
        }
        return Venta.MENSUALIDAD.equalsIgnoreCase(rubro) ? "Mensualidad" : rubro;
    }

    @Override
    public void refrescar() {
        super.refrescar();
        List<Articulo> articulos = new ArrayList<>(admin().consultarInventario(club()));
        articulos.sort(Comparator.comparing(Articulo::estaAgotado).reversed().thenComparing(Articulo::getNombre));
        inventario.setDatos(articulos);
        cargarVentas();
    }

    private void cargarVentas() {
        List<Venta> lista = new ArrayList<>(admin().consultarVentas(club(), desde.getFecha(), hasta.getFecha(), Opcion.valorDe(rubro)));
        lista.sort(Comparator.comparing(Venta::getFecha).reversed());
        ventas.setDatos(lista);
        double totalPagado = 0;
        double cargos = 0;
        double ingreso = 0;
        for (Venta v : lista) {
            totalPagado += v.calcularTotal();
            cargos += v.getImpuesto() + v.getPropina();
            ingreso += v.calcularIngresoNeto();
        }
        numeroVentas.setValor(lista.size());
        numeroVentas.setDetalle(Estilo.fecha(desde.getFecha()) + " a " + Estilo.fecha(hasta.getFecha()));
        bruto.setValor(Estilo.moneda(totalPagado));
        impuestos.setValor(Estilo.moneda(cargos));
        impuestos.setDetalle("No hacen parte del ingreso del club");
        neto.setValor(Estilo.moneda(ingreso));
        neto.setDetalle("Valor menos descuentos");
    }

    private void restablecer() {
        ejecutar("Artículo restablecido.", () -> {
            Articulo a = Dialogos.requerido(inventario.getSeleccionado(), "un artículo del inventario");
            int unidades = Dialogos.entero(cantidad.getText(), "Cantidad a añadir");
            admin().restablecerArticulo(a, ubicacion.getText(), unidades);
            cantidad.setText("");
        });
    }
}
