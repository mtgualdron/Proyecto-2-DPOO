package interfaz.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JPanel;

import DeporteIndividual.Instalacion;
import DeporteIndividual.Reserva;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Estilo;
import interfaz.componentes.Opcion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;

public class PanelReservas extends PanelAdmin {

    private static final String TODAS = "Todas";
    private static final String VIGENTES = "Vigentes y futuras";
    private static final String PASADAS = "Pasadas";

    private final JComboBox<Opcion<Instalacion>> instalacion;
    private final JComboBox<String> estado;
    private final TablaObjetos<Reserva> reservas;
    private final TablaObjetos<Instalacion> instalaciones;
    private final PanelTarjeta tarjetaReservas;

    public PanelReservas(ContextoAplicacion ctx) {
        super(ctx, "Reservas", "Historial de reservas de instalaciones de las disciplinas individuales");
        instalacion = Estilo.combo(new ArrayList<Opcion<Instalacion>>());
        estado = Estilo.combo(List.of(TODAS, VIGENTES, PASADAS));
        instalacion.addActionListener(e -> cargarReservas());
        estado.addActionListener(e -> cargarReservas());
        reservas = new TablaObjetos<>(new String[]{"Socio", "Instalación", "Inicio", "Fin", "Jugadores", "Modalidad", "Estado"},
                r -> new Object[]{r.getSocio().getLogin(), r.getInstalacion().getNombre(), Estilo.fechaHora(r.getInicio()),
                        Estilo.fechaHora(r.getFin()), r.getNumeroJugadores(), r.getModalidad(), estadoDe(r)});
        instalaciones = new TablaObjetos<>(new String[]{"Instalación", "Tipo", "Capacidad", "Techada", "Reservas"},
                i -> new Object[]{i.getNombre(), i.getTipo(), i.getCapacidad(), Estilo.siNo(i.isTechada()), i.getReservas().size()});

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(Estilo.etiqueta("Instalación:"));
        filtros.add(instalacion);
        filtros.add(Estilo.etiqueta("Mostrar:"));
        filtros.add(estado);
        JPanel cuerpo = new JPanel(new BorderLayout(0, 8));
        cuerpo.setOpaque(false);
        cuerpo.add(filtros, BorderLayout.NORTH);
        cuerpo.add(reservas, BorderLayout.CENTER);
        tarjetaReservas = new PanelTarjeta("Historial de reservas", cuerpo);
        setContenido(conLateral(tarjetaReservas, new PanelTarjeta("Instalaciones", instalaciones), 420));
    }

    private String estadoDe(Reserva r) {
        LocalDateTime ahora = LocalDateTime.now();
        if (r.getFin().isBefore(ahora)) {
            return "Finalizada";
        }
        return r.getInicio().isAfter(ahora) ? "Programada" : "En curso";
    }

    @Override
    public void refrescar() {
        Estilo.recargarCombo(instalacion, Opcion.lista("Todas las instalaciones", club().getInstalaciones()));
        if (instalacion.getSelectedIndex() < 0) {
            instalacion.setSelectedIndex(0);
        }
        instalaciones.setDatos(club().getInstalaciones());
        cargarReservas();
    }

    private void cargarReservas() {
        Instalacion elegida = Opcion.valorDe(instalacion);
        String filtro = (String) estado.getSelectedItem();
        LocalDateTime ahora = LocalDateTime.now();
        List<Reserva> lista = new ArrayList<>();
        for (Reserva r : admin().consultarHistorialReservas(club())) {
            boolean porInstalacion = elegida == null || r.getInstalacion() == elegida;
            boolean pasada = r.getFin().isBefore(ahora);
            boolean porEstado = TODAS.equals(filtro) || (PASADAS.equals(filtro) == pasada);
            if (porInstalacion && porEstado) {
                lista.add(r);
            }
        }
        lista.sort(Comparator.comparing(Reserva::getInicio).reversed());
        reservas.setDatos(lista);
        tarjetaReservas.setTitulo("Historial de reservas (" + lista.size() + ")");
    }
}
