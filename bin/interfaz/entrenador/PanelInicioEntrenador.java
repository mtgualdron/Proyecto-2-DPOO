package interfaz.entrenador;

import java.awt.BorderLayout;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.JPanel;

import Entrenamiento.SesionesEntrenamiento;
import Usuarios.Empleado;
import Usuarios.Entrenador;
import Usuarios.Socio;
import Usuarios.Turno;
import interfaz.ContextoAplicacion;
import interfaz.comun.PanelMisTurnos;
import interfaz.componentes.Estilo;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;
import interfaz.componentes.TarjetaResumen;

public class PanelInicioEntrenador extends PanelSeccion {

    private final TarjetaResumen tarjetaSesiones;
    private final TarjetaResumen tarjetaConvocados;
    private final TarjetaResumen tarjetaTurnos;
    private final TarjetaResumen tarjetaCodigo;
    private final TablaObjetos<SesionesEntrenamiento> tablaSesiones;
    private final TablaObjetos<Turno> tablaTurnos;

    public PanelInicioEntrenador(ContextoAplicacion ctx) {
        super(ctx, "Bienvenido, " + ctx.getUsuarioActual().getLogin(), "Resumen del entrenador");
        tarjetaSesiones = new TarjetaResumen("Sesiones programadas");
        tarjetaConvocados = new TarjetaResumen("Jugadores convocados", Estilo.EXITO);
        tarjetaTurnos = new TarjetaResumen("Turnos asignados", Estilo.ALERTA);
        tarjetaCodigo = new TarjetaResumen("Código de descuento", Estilo.PRIMARIO_OSCURO);

        tablaSesiones = new TablaObjetos<>(new String[]{"Fecha", "Hora", "Duración", "Instalación", "Convocados"},
                s -> new Object[]{ApoyoEntrenador.fechaSesion(s), s.getHora().toString(), ApoyoEntrenador.duracion(s.getDuracion()),
                        s.getInstalacion().getNombre(), s.getJugConvocados().size()});
        tablaTurnos = new TablaObjetos<>(new String[]{"Día", "Hora", "Estado"},
                t -> new Object[]{PanelMisTurnos.dia(t.getDia()), t.getHora().toString(), PanelMisTurnos.estado(t)});

        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(fila(4, 14, tarjetaSesiones, tarjetaConvocados, tarjetaTurnos, tarjetaCodigo), BorderLayout.NORTH);
        PanelTarjeta tarjetaProximas = new PanelTarjeta("Próximas sesiones", tablaSesiones);
        PanelTarjeta tarjetaMisTurnos = new PanelTarjeta("Mis turnos", tablaTurnos);
        JPanel tablas = new JPanel(new BorderLayout(16, 0));
        tablas.setOpaque(false);
        tablas.add(tarjetaProximas, BorderLayout.CENTER);
        tarjetaMisTurnos.setPreferredSize(new java.awt.Dimension(360, 0));
        tablas.add(tarjetaMisTurnos, BorderLayout.EAST);
        cuerpo.add(tablas, BorderLayout.CENTER);
        setContenido(cuerpo);
    }

    private Entrenador entrenador() {
        return (Entrenador) usuario();
    }

    @Override
    public void refrescar() {
        Entrenador entrenador = entrenador();
        List<SesionesEntrenamiento> proximas = ApoyoEntrenador.proximas(entrenador);
        Set<Socio> convocados = new HashSet<>();
        for (SesionesEntrenamiento s : proximas) {
            convocados.addAll(s.getJugConvocados());
        }
        tarjetaSesiones.setValor(proximas.size());
        tarjetaSesiones.setDetalle(proximas.isEmpty() ? "no tienes sesiones próximas"
                : "próxima: " + Estilo.fechaHora(proximas.get(0).getInicio()));
        tarjetaConvocados.setValor(convocados.size());
        tarjetaConvocados.setDetalle("en tus sesiones próximas");
        List<Turno> turnos = PanelMisTurnos.ordenados(entrenador);
        int pendientes = entrenador.getSolicitudesPendientes().size();
        tarjetaTurnos.setValor(turnos.size());
        tarjetaTurnos.setDetalle(pendientes == 0 ? "sin cambios pendientes" : pendientes + " cambio(s) pendiente(s)");
        tarjetaCodigo.setValor(entrenador.getCodigoDescuento());
        tarjetaCodigo.setDetalle(Estilo.numero(Empleado.descuento_empleado * 100) + " % empleados · "
                + Estilo.numero(Empleado.descuento_socio * 100) + " % socios");
        tablaSesiones.setDatos(proximas);
        tablaTurnos.setDatos(turnos);
    }
}
