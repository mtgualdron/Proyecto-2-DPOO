package interfaz.comun;

import java.awt.BorderLayout;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;

import Usuarios.Empleado;
import Usuarios.EstadoSolicitud;
import Usuarios.Turno;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.Formulario;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.SelectorFecha;
import interfaz.componentes.TablaObjetos;
import interfaz.componentes.TarjetaResumen;

public class PanelMisTurnos extends PanelSeccion {

    private static final String[] DIAS_LEGIBLES = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};

    private final TablaObjetos<Turno> tablaTurnos;
    private final JLabel turnoSeleccionado;
    private final JComboBox<String> nuevoDia;
    private final JSpinner nuevaHora;
    private final TarjetaResumen tarjetaTurnos;
    private final TarjetaResumen tarjetaPendientes;
    private final TarjetaResumen tarjetaHoras;

    public PanelMisTurnos(ContextoAplicacion ctx) {
        super(ctx, "Mis turnos", "Consulta tus turnos semanales y solicita cambios al administrador");
        tablaTurnos = new TablaObjetos<>(new String[]{"Día", "Hora", "Estado", "Cambio solicitado"},
                t -> new Object[]{dia(t.getDia()), t.getHora().toString(), estado(t),
                        t.getTurnoNuevo() == null ? "" : dia(t.getTurnoNuevo().getDia()) + " " + t.getTurnoNuevo().getHora()});
        turnoSeleccionado = Estilo.etiqueta("Selecciona un turno en la tabla.");
        turnoSeleccionado.setFont(Estilo.NEGRITA);
        nuevoDia = new JComboBox<>(DIAS_LEGIBLES);
        nuevoDia.setFont(Estilo.NORMAL);
        nuevaHora = SelectorFecha.selectorHora(LocalTime.of(8, 0));
        tarjetaTurnos = new TarjetaResumen("Turnos asignados");
        tarjetaPendientes = new TarjetaResumen("Solicitudes pendientes", Estilo.ALERTA);
        tarjetaHoras = new TarjetaResumen("Días con turno", Estilo.EXITO);

        tablaTurnos.alSeleccionar(t -> {
            turnoSeleccionado.setText(t == null ? "Selecciona un turno en la tabla." : "Turno actual: " + dia(t.getDia()) + " " + t.getHora());
            if (t != null) {
                nuevoDia.setSelectedIndex(t.getDia().getValue() - 1);
                nuevaHora.setValue(java.util.Date.from(java.time.LocalDate.now().atTime(t.getHora())
                        .atZone(java.time.ZoneId.systemDefault()).toInstant()));
            }
        });

        PanelTarjeta tarjetaTabla = new PanelTarjeta("Mis turnos", tablaTurnos);

        Formulario formulario = new Formulario();
        formulario.agregarFila(turnoSeleccionado);
        formulario.agregar("Nuevo día:", nuevoDia);
        formulario.agregar("Nueva hora:", nuevaHora);
        formulario.agregarBotones(Boton.primario("Enviar solicitud", e -> solicitarCambio()));
        formulario.agregarFila(Estilo.etiquetaSecundaria("<html>El administrador aprueba el cambio solo si en tu horario actual<br>quedan al menos 2 empleados disponibles.</html>"));
        formulario.agregarEspacioFinal();
        PanelTarjeta tarjetaFormulario = new PanelTarjeta("Solicitar cambio de turno", formulario);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(fila(3, 14, tarjetaTurnos, tarjetaPendientes, tarjetaHoras), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(16, 0));
        centro.setOpaque(false);
        centro.add(tarjetaTabla, BorderLayout.CENTER);
        tarjetaFormulario.setPreferredSize(new java.awt.Dimension(380, 0));
        centro.add(tarjetaFormulario, BorderLayout.EAST);
        cuerpo.add(centro, BorderLayout.CENTER);
        setContenido(cuerpo);
    }

    public static String dia(DayOfWeek dia) {
        return dia == null ? "" : DIAS_LEGIBLES[dia.getValue() - 1];
    }

    public static String estado(Turno t) {
        EstadoSolicitud e = t.getEstado();
        if (e == null || e == EstadoSolicitud.NINGUNA) {
            return "Asignado";
        }
        switch (e) {
            case PENDIENTE:
                return "Cambio pendiente";
            case APROBADO:
                return "Cambio aprobado";
            case RECHAZADO:
                return "Cambio rechazado";
            default:
                return "Asignado";
        }
    }

    public static List<Turno> ordenados(Empleado empleado) {
        List<Turno> turnos = new ArrayList<>(empleado.getTurnos());
        turnos.sort(Comparator.comparing(Turno::getDia).thenComparing(Turno::getHora));
        return turnos;
    }

    private Empleado empleado() {
        return (Empleado) usuario();
    }

    private void solicitarCambio() {
        Turno actual = tablaTurnos.getSeleccionado();
        ejecutar("Tu solicitud de cambio quedó registrada. El administrador la revisará pronto.", () -> {
            Dialogos.requerido(actual, "el turno que quieres cambiar");
            DayOfWeek dia = DayOfWeek.of(nuevoDia.getSelectedIndex() + 1);
            LocalTime hora = SelectorFecha.horaDe(nuevaHora);
            empleado().solicitarCambioTurno(actual, new Turno(empleado(), dia, hora));
        });
    }

    @Override
    public void refrescar() {
        List<Turno> turnos = ordenados(empleado());
        tablaTurnos.setDatos(turnos);
        int pendientes = 0;
        List<DayOfWeek> dias = new ArrayList<>();
        for (Turno t : turnos) {
            if (t.estaPendiente()) {
                pendientes++;
            }
            if (!dias.contains(t.getDia())) {
                dias.add(t.getDia());
            }
        }
        tarjetaTurnos.setValor(turnos.size());
        tarjetaTurnos.setDetalle("turnos semanales");
        tarjetaPendientes.setValor(pendientes);
        tarjetaPendientes.setDetalle(pendientes == 0 ? "sin solicitudes en espera" : "esperando respuesta del administrador");
        tarjetaHoras.setValor(dias.size());
        StringBuilder detalle = new StringBuilder();
        for (DayOfWeek d : dias) {
            if (detalle.length() > 0) {
                detalle.append(", ");
            }
            detalle.append(dia(d));
        }
        tarjetaHoras.setDetalle(detalle.toString());
        turnoSeleccionado.setText("Selecciona un turno en la tabla.");
    }
}
