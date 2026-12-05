package interfaz.admin;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;

import Usuarios.Empleado;
import Usuarios.EstadoSolicitud;
import Usuarios.Turno;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.Formulario;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.SelectorFecha;
import interfaz.componentes.TablaObjetos;

public class PanelTurnosSugerencias extends PanelAdmin {

    private final TablaObjetos<Turno> turnos;
    private final TablaObjetos<Turno> pendientes;
    private final TablaObjetos<Sugerencia> sugerenciasPendientes;
    private final TablaObjetos<Sugerencia> sugerenciasAprobadas;
    private final JComboBox<Empleado> empleado;
    private final JComboBox<String> dia;
    private final JSpinner hora;

    public PanelTurnosSugerencias(ContextoAplicacion ctx) {
        super(ctx, "Turnos y sugerencias", "Asigna turnos, resuelve solicitudes de cambio y gestiona las sugerencias de productos");
        turnos = new TablaObjetos<>(new String[]{"Empleado", "Rol", "Día", "Hora", "Solicitud", "Cambio solicitado"},
                t -> new Object[]{t.getEmpleado().getLogin(), t.getEmpleado().getRol(), dia(t.getDia()), t.getHora().toString(),
                        estado(t.getEstado()), t.getTurnoNuevo() == null ? "" : dia(t.getTurnoNuevo().getDia()) + " " + t.getTurnoNuevo().getHora()});
        pendientes = new TablaObjetos<>(new String[]{"Empleado", "Turno actual", "Turno solicitado"},
                t -> new Object[]{t.getEmpleado().getLogin(), dia(t.getDia()) + " " + t.getHora(),
                        t.getTurnoNuevo() == null ? "" : dia(t.getTurnoNuevo().getDia()) + " " + t.getTurnoNuevo().getHora()});
        PanelTarjeta tarjetaPendientes = new PanelTarjeta("Solicitudes de cambio pendientes", pendientes);
        tarjetaPendientes.agregarAccion(Boton.primario("Aprobar", e -> resolverTurno(true)));
        tarjetaPendientes.agregarAccion(Boton.peligro("Rechazar", e -> resolverTurno(false)));

        empleado = Estilo.combo(new ArrayList<Empleado>());
        List<String> dias = new ArrayList<>();
        for (DayOfWeek d : DayOfWeek.values()) {
            dias.add(dia(d));
        }
        dia = Estilo.combo(dias);
        hora = SelectorFecha.selectorHora(LocalTime.of(8, 0));
        Formulario form = new Formulario()
                .agregar("Empleado", empleado)
                .agregar("Día", dia)
                .agregar("Hora", hora)
                .agregarBotones(Boton.primario("Asignar turno", e -> asignar()));
        form.agregarFila(Estilo.etiquetaSecundaria("<html>Al aprobar un cambio se verifica que queden<br>al menos " + Usuarios.Administrador.min_disponibles + " empleados en ese horario.</html>"));
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setOpaque(false);
        lateral.add(new PanelTarjeta("Asignar turno", form), BorderLayout.NORTH);

        JPanel tablasTurnos = new JPanel(new GridLayout(2, 1, 0, 16));
        tablasTurnos.setOpaque(false);
        tablasTurnos.add(tarjetaPendientes);
        tablasTurnos.add(new PanelTarjeta("Turnos asignados", turnos));

        sugerenciasPendientes = new TablaObjetos<>(new String[]{"Empleado", "Rol", "Sugerencia"},
                s -> new Object[]{s.empleado.getLogin(), s.empleado.getRol(), s.texto});
        sugerenciasPendientes.setAnchoColumna(2, 420);
        sugerenciasAprobadas = new TablaObjetos<>(new String[]{"Empleado", "Rol", "Sugerencia"},
                s -> new Object[]{s.empleado.getLogin(), s.empleado.getRol(), s.texto});
        sugerenciasAprobadas.setAnchoColumna(2, 420);
        PanelTarjeta tarjetaSugerencias = new PanelTarjeta("Sugerencias pendientes", sugerenciasPendientes);
        tarjetaSugerencias.agregarAccion(Boton.primario("Aprobar", e -> resolverSugerencia(true)));
        tarjetaSugerencias.agregarAccion(Boton.peligro("Rechazar", e -> resolverSugerencia(false)));
        JPanel tablasSugerencias = new JPanel(new GridLayout(2, 1, 0, 16));
        tablasSugerencias.setOpaque(false);
        tablasSugerencias.add(tarjetaSugerencias);
        tablasSugerencias.add(new PanelTarjeta("Sugerencias aprobadas", sugerenciasAprobadas));

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilo.NEGRITA);
        pestanas.addTab("Turnos", envolver(conLateral(tablasTurnos, lateral, 320)));
        pestanas.addTab("Sugerencias de productos", envolver(tablasSugerencias));
        setContenido(pestanas);
    }

    private static JComponent envolver(JComponent contenido) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Estilo.FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        panel.add(contenido);
        return panel;
    }

    static String dia(DayOfWeek d) {
        String texto = Turno.diaEnEspanol(d).toLowerCase();
        if (texto.equals("miercoles")) {
            texto = "miércoles";
        } else if (texto.equals("sabado")) {
            texto = "sábado";
        }
        return texto.isEmpty() ? texto : Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    private static String estado(EstadoSolicitud e) {
        if (e == EstadoSolicitud.PENDIENTE) {
            return "Pendiente";
        }
        if (e == EstadoSolicitud.APROBADO) {
            return "Cambio aprobado";
        }
        return e == EstadoSolicitud.RECHAZADO ? "Cambio rechazado" : "Sin solicitud";
    }

    @Override
    public void refrescar() {
        List<Empleado> empleados = new ArrayList<>(club().getEmpleados());
        empleados.sort(Comparator.comparing(Empleado::getLogin));
        Estilo.recargarCombo(empleado, empleados);
        List<Turno> todos = new ArrayList<>();
        List<Sugerencia> porAprobar = new ArrayList<>();
        List<Sugerencia> aprobadas = new ArrayList<>();
        for (Empleado e : empleados) {
            todos.addAll(e.getTurnos());
            for (String s : e.getSugerenciasPendientes()) {
                porAprobar.add(new Sugerencia(e, s));
            }
            for (String s : e.getSugerenciasAprobadas()) {
                aprobadas.add(new Sugerencia(e, s));
            }
        }
        todos.sort(Comparator.comparing(Turno::getDia).thenComparing(Turno::getHora));
        turnos.setDatos(todos);
        pendientes.setDatos(club().getSolicitudesTurnoPendientes());
        sugerenciasPendientes.setDatos(porAprobar);
        sugerenciasAprobadas.setDatos(aprobadas);
    }

    private void asignar() {
        ejecutar("Turno asignado.", () -> {
            Empleado e = (Empleado) Dialogos.requerido(empleado.getSelectedItem(), "un empleado");
            DayOfWeek d = DayOfWeek.of(dia.getSelectedIndex() + 1);
            admin().asignarTurno(e, new Turno(e, d, SelectorFecha.horaDe(hora)));
        });
    }

    private void resolverTurno(boolean aprobar) {
        ejecutar(aprobar ? "Cambio de turno aprobado." : "Cambio de turno rechazado.", () -> {
            Turno t = Dialogos.requerido(pendientes.getSeleccionado(), "una solicitud pendiente");
            admin().gestionarCambioTurno(t.getEmpleado(), t, aprobar, club().getEmpleados());
        });
    }

    private void resolverSugerencia(boolean aprobar) {
        ejecutar(aprobar ? "Sugerencia aprobada." : "Sugerencia rechazada.", () -> {
            Sugerencia s = Dialogos.requerido(sugerenciasPendientes.getSeleccionado(), "una sugerencia pendiente");
            admin().gestionarSugerencia(s.empleado, s.texto, aprobar);
        });
    }

    private static final class Sugerencia {
        private final Empleado empleado;
        private final String texto;

        private Sugerencia(Empleado empleado, String texto) {
            this.empleado = empleado;
            this.texto = texto;
        }
    }
}
