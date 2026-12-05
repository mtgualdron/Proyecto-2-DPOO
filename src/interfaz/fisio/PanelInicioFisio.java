package interfaz.fisio;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JPanel;

import Usuarios.Fisioterapeuta;
import Usuarios.RegistroMedico;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Estilo;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;
import interfaz.componentes.TarjetaResumen;

public class PanelInicioFisio extends PanelSeccion {

    private final TarjetaResumen tarjetaRegistros;
    private final TarjetaResumen tarjetaAptos;
    private final TarjetaResumen tarjetaNoAptos;
    private final TarjetaResumen tarjetaTurnos;
    private final TablaObjetos<RegistroMedico> tablaRegistros;
    private final TablaObjetos<Socio> tablaNoAptos;

    public PanelInicioFisio(ContextoAplicacion ctx) {
        super(ctx, "Bienvenido, " + ctx.getUsuarioActual().getLogin(), "Resumen del fisioterapeuta");
        tarjetaRegistros = new TarjetaResumen("Registros realizados");
        tarjetaAptos = new TarjetaResumen("Socios aptos", Estilo.EXITO);
        tarjetaNoAptos = new TarjetaResumen("Socios no aptos", Estilo.ERROR);
        tarjetaTurnos = new TarjetaResumen("Turnos asignados", Estilo.ALERTA);
        tablaRegistros = new TablaObjetos<>(new String[]{"Socio", "Fecha", "Descripción", "Apto"},
                r -> new Object[]{r.getSocio().getLogin(), Estilo.fecha(r.getFecha()), r.getDescripcion(), ApoyoFisio.apto(r.isApto())});
        tablaRegistros.setAnchoColumna(0, 70);
        tablaRegistros.setAnchoColumna(1, 100);
        tablaRegistros.setAnchoColumna(2, 380);
        tablaRegistros.setAnchoColumna(3, 70);
        tablaNoAptos = new TablaObjetos<>(new String[]{"Socio", "Edad", "Equipos", "Última valoración"},
                s -> {
                    RegistroMedico ultimo = ApoyoFisio.ultimoDe(club(), s);
                    return new Object[]{s.getLogin(), s.getEdad(), ApoyoFisio.equiposDe(s), ultimo == null ? "Sin registro" : Estilo.fecha(ultimo.getFecha())};
                });

        JPanel tablas = new JPanel(new BorderLayout(16, 0));
        tablas.setOpaque(false);
        tablas.add(new PanelTarjeta("Últimos registros", tablaRegistros), BorderLayout.CENTER);
        PanelTarjeta tarjetaPendientes = new PanelTarjeta("Socios no aptos para jugar", tablaNoAptos);
        tarjetaPendientes.setPreferredSize(new java.awt.Dimension(400, 0));
        tablas.add(tarjetaPendientes, BorderLayout.EAST);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(fila(4, 14, tarjetaRegistros, tarjetaAptos, tarjetaNoAptos, tarjetaTurnos), BorderLayout.NORTH);
        cuerpo.add(tablas, BorderLayout.CENTER);
        setContenido(cuerpo);
    }

    private Fisioterapeuta fisio() {
        return (Fisioterapeuta) usuario();
    }

    @Override
    public void refrescar() {
        Fisioterapeuta fisio = fisio();
        List<RegistroMedico> propios = new ArrayList<>(fisio.getRegistros());
        propios.sort(Comparator.comparing(RegistroMedico::getFecha).reversed());
        List<Socio> socios = ApoyoFisio.sociosOrdenados(club());
        List<Socio> noAptos = new ArrayList<>();
        for (Socio s : socios) {
            if (!s.isFisicoApto()) {
                noAptos.add(s);
            }
        }
        tarjetaRegistros.setValor(propios.size());
        tarjetaRegistros.setDetalle(propios.isEmpty() ? "aún no has registrado valoraciones" : "último: " + Estilo.fecha(propios.get(0).getFecha()));
        tarjetaAptos.setValor(socios.size() - noAptos.size());
        tarjetaAptos.setDetalle("de " + socios.size() + " socios activos");
        tarjetaNoAptos.setValor(noAptos.size());
        tarjetaNoAptos.setDetalle(noAptos.isEmpty() ? "todos pueden jugar" : "no habilitados para jugar partidos");
        int pendientes = fisio.getSolicitudesPendientes().size();
        tarjetaTurnos.setValor(fisio.getTurnos().size());
        tarjetaTurnos.setDetalle(pendientes == 0 ? "sin cambios pendientes" : pendientes + " cambio(s) pendiente(s)");
        tablaRegistros.setDatos(propios);
        tablaNoAptos.setDatos(noAptos);
    }
}
