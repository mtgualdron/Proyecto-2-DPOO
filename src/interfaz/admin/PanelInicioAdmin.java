package interfaz.admin;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JPanel;

import TiendaCafeteria.Articulo;
import Usuarios.Turno;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Estilo;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;
import interfaz.componentes.TarjetaResumen;

public class PanelInicioAdmin extends PanelAdmin {

    private final TarjetaResumen socios;
    private final TarjetaResumen equipos;
    private final TarjetaResumen partidos;
    private final TarjetaResumen agotados;
    private final TablaObjetos<Turno> solicitudes;
    private final TablaObjetos<Articulo> articulosAgotados;

    public PanelInicioAdmin(ContextoAplicacion ctx) {
        super(ctx, "Bienvenido", "Resumen general del club");
        socios = new TarjetaResumen("Socios activos", Estilo.PRIMARIO);
        equipos = new TarjetaResumen("Equipos activos", Estilo.EXITO);
        partidos = new TarjetaResumen("Partidos registrados", Estilo.PRIMARIO_OSCURO);
        agotados = new TarjetaResumen("Artículos agotados", Estilo.ERROR);

        solicitudes = new TablaObjetos<>(new String[]{"Empleado", "Turno actual", "Turno solicitado", "Estado"},
                t -> new Object[]{t.getEmpleado().getLogin(), t.toString(),
                        t.getTurnoNuevo() == null ? "" : t.getTurnoNuevo().toString(), "Pendiente"});
        articulosAgotados = new TablaObjetos<>(new String[]{"Artículo", "Categoría", "Ubicación", "Cantidad"},
                a -> new Object[]{a.getNombre(), a.getCategoria(), a.getUbicacion(), a.getCantidadDisponible()});

        JPanel tablas = new JPanel(new GridLayout(1, 2, 16, 16));
        tablas.setOpaque(false);
        tablas.add(new PanelTarjeta("Solicitudes de cambio de turno pendientes", solicitudes));
        tablas.add(new PanelTarjeta("Artículos agotados", articulosAgotados));

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setOpaque(false);
        contenido.add(fila(4, 16, socios, equipos, partidos, agotados), BorderLayout.NORTH);
        contenido.add(tablas, BorderLayout.CENTER);
        setContenido(contenido);
    }

    @Override
    public void refrescar() {
        socios.setValor(club().getSociosActivos().size());
        socios.setDetalle(club().getSocios().size() + " socios registrados");
        equipos.setValor(club().getEquiposActivos().size());
        equipos.setDetalle(club().getEquipos().size() + " equipos en total");
        partidos.setValor(club().getPartidos().size());
        partidos.setDetalle(club().getCompetencias().size() + " competencias oficiales");
        java.util.List<Articulo> lista = admin().consultarArticulosAgotados(club());
        int cantidadAgotados = lista.size();
        agotados.setValor(cantidadAgotados);
        agotados.setDetalle(cantidadAgotados == 0 ? "Inventario completo" : "Requieren reabastecimiento");
        solicitudes.setDatos(club().getSolicitudesTurnoPendientes());
        articulosAgotados.setDatos(lista);
    }
}
