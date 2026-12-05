package interfaz.socio;

import java.awt.BorderLayout;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import javax.swing.JPanel;

import DeporteConjunto.ComposicionEquipo;
import DeporteIndividual.Reserva;
import Usuarios.RegistroMedico;
import Usuarios.Socio;
import Usuarios.Usuario;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Estilo;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;
import interfaz.componentes.TarjetaResumen;

public class PanelInicioSocio extends PanelSeccion {

    private final TarjetaResumen puntos;
    private final TarjetaResumen estadoFisico;
    private final TarjetaResumen equipos;
    private final TarjetaResumen reservas;
    private final TablaObjetos<ComposicionEquipo> tablaEquipos;
    private final TablaObjetos<Reserva> tablaReservas;

    public PanelInicioSocio(ContextoAplicacion ctx) {
        super(ctx, "Bienvenido, " + ctx.getUsuarioActual().getLogin(), "Resumen del socio");
        puntos = new TarjetaResumen("Puntos de fidelidad", Estilo.PRIMARIO);
        estadoFisico = new TarjetaResumen("Estado físico", Estilo.EXITO);
        equipos = new TarjetaResumen("Equipos", Estilo.ALERTA);
        reservas = new TarjetaResumen("Reservas activas", Estilo.PRIMARIO_OSCURO);
        tablaEquipos = new TablaObjetos<>(new String[]{"Equipo", "Deporte", "Posición", "Estado"},
                c -> new Object[]{c.getEquipo().getNombre(), c.getEquipo().getDeporte().getNombre(), c.getPosicion(), UtilSocio.estado(c)});
        tablaReservas = new TablaObjetos<>(new String[]{"Instalación", "Inicio", "Fin", "Modalidad"},
                r -> new Object[]{r.getInstalacion().getNombre(), Estilo.fechaHora(r.getInicio()), Estilo.fechaHora(r.getFin()), r.getModalidad()});

        tablaReservas.setAnchoColumna(0, 120);
        tablaReservas.setAnchoColumna(1, 130);
        tablaReservas.setAnchoColumna(2, 130);
        tablaReservas.setAnchoColumna(3, 80);
        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(fila(4, 14, puntos, estadoFisico, equipos, reservas), BorderLayout.NORTH);
        cuerpo.add(fila(2, 16, new PanelTarjeta("Mis equipos", tablaEquipos), new PanelTarjeta("Próximas reservas", tablaReservas)),
                BorderLayout.CENTER);
        setContenido(cuerpo);
    }

    private Socio socio() {
        return (Socio) usuario();
    }

    @Override
    public void refrescar() {
        Socio s = socio();
        int p = s.getPuntosFidelidad();
        puntos.setValor(p);
        puntos.setDetalle("Equivalen a " + Estilo.moneda(p * Usuario.valor_punto) + " en la tienda");
        estadoFisico.setValor(s.isFisicoApto() ? "Apto" : "No apto");
        RegistroMedico ultimo = null;
        for (RegistroMedico r : club().getRegistrosMedicos()) {
            if (r.getSocio() == s) {
                ultimo = r;
                break;
            }
        }
        estadoFisico.setDetalle(ultimo == null ? "Sin valoraciones registradas" : "Última valoración: " + Estilo.fecha(ultimo.getFecha()));
        List<ComposicionEquipo> composicion = s.getComposicion();
        equipos.setValor(composicion.size());
        long habilitado = composicion.stream().filter(ComposicionEquipo::estaHabilitado).count();
        equipos.setDetalle(composicion.isEmpty() ? "Aún no perteneces a un equipo" : "Habilitado en " + habilitado + " de " + composicion.size());
        List<Reserva> vigentes = s.getReservasVigentes(LocalDateTime.now());
        vigentes.sort(Comparator.comparing(Reserva::getInicio));
        reservas.setValor(vigentes.size());
        reservas.setDetalle(vigentes.isEmpty() ? "No tienes reservas próximas" : "Próxima: " + Estilo.fechaHora(vigentes.get(0).getInicio()));
        tablaEquipos.setDatos(composicion);
        tablaReservas.setDatos(vigentes);
    }
}
