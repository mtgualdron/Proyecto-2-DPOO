package interfaz.socio;

import java.awt.BorderLayout;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import DeporteIndividual.InscripcionIndividual;
import DeporteIndividual.Instalacion;
import DeporteIndividual.Reserva;
import Excepciones.ClubException;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.FormularioEnLinea;
import interfaz.componentes.Opcion;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.SelectorFecha;
import interfaz.componentes.TablaObjetos;

public class PanelReservasSocio extends PanelSeccion {

    private static final String[] MODALIDADES = {"SENCILLOS", "DOBLES"};
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final TablaObjetos<Instalacion> tablaInstalaciones;
    private final TablaObjetos<Reserva> tablaMisReservas;
    private final SelectorFecha selectorInicio;
    private final JSpinner selectorFin;
    private final JSpinner spinnerJugadores;
    private final JComboBox<Opcion<String>> comboModalidad;
    private final JLabel mensaje;
    private LocalDateTime inicioAnterior;
    private boolean moviendoFin;

    public PanelReservasSocio(ContextoAplicacion ctx) {
        super(ctx, "Reserva de instalaciones", "Reserva las instalaciones de las disciplinas en las que estás inscrito");
        tablaInstalaciones = new TablaObjetos<>(new String[]{"Instalación", "Tipo", "Capacidad", "Techada"},
                i -> new Object[]{i.getNombre(), i.getTipo(), i.getCapacidad(), i.isTechada()});
        tablaInstalaciones.setAnchoColumna(0, 200);
        tablaInstalaciones.setAnchoColumna(1, 200);
        tablaInstalaciones.setAnchoColumna(2, 90);
        tablaInstalaciones.setAnchoColumna(3, 90);
        tablaInstalaciones.alSeleccionar(i -> validar());
        tablaMisReservas = new TablaObjetos<>(new String[]{"Instalación", "Inicio", "Fin", "Modalidad"},
                r -> new Object[]{r.getInstalacion().getNombre(), Estilo.fechaHora(r.getInicio()), Estilo.fechaHora(r.getFin()),
                        nombreModalidad(r.getModalidad())});

        LocalDateTime inicio = LocalDateTime.now().plusDays(1).withHour(8).withMinute(0).withSecond(0).withNano(0);
        inicioAnterior = inicio;
        selectorInicio = SelectorFecha.conHora(inicio);
        selectorFin = SelectorFecha.selectorHora(inicio.toLocalTime().plusHours(1));
        spinnerJugadores = new JSpinner(new SpinnerNumberModel(2, 1, 4, 1));
        spinnerJugadores.setFont(Estilo.NORMAL);
        List<Opcion<String>> modalidades = new ArrayList<>();
        for (String m : MODALIDADES) {
            modalidades.add(new Opcion<>(nombreModalidad(m), m));
        }
        comboModalidad = Estilo.combo(modalidades);
        mensaje = Estilo.etiqueta(" ");

        selectorInicio.addChangeListener(e -> moverFin());
        selectorFin.addChangeListener(e -> {
            if (!moviendoFin) {
                validar();
            }
        });
        spinnerJugadores.addChangeListener(e -> validar());
        comboModalidad.addActionListener(e -> validar());

        FormularioEnLinea formulario = new FormularioEnLinea()
                .agregar("Inicio", selectorInicio, 1.3)
                .agregar("Fin", selectorFin, 0.6)
                .agregar("No. de jugadores", spinnerJugadores, 0.6)
                .agregar("Modalidad", comboModalidad, 1)
                .agregarBotones(Boton.primario("Reservar", e -> reservar()));
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(formulario, BorderLayout.CENTER);
        pie.add(mensaje, BorderLayout.SOUTH);
        PanelTarjeta tarjetaInstalaciones = new PanelTarjeta("Instalaciones de tus disciplinas", tablaInstalaciones);
        tarjetaInstalaciones.setPie(pie);

        JPanel cuerpo = proporcionVertical(tarjetaInstalaciones, 0.56, new PanelTarjeta("Mis reservas", tablaMisReservas), 16);
        setContenidoAjustable(cuerpo, 540);
    }

    private Socio socio() {
        return (Socio) usuario();
    }

    private static String nombreModalidad(String modalidad) {
        if (modalidad == null || modalidad.isEmpty()) {
            return "";
        }
        String texto = modalidad.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    private LocalDateTime fin() {
        return selectorInicio.getFechaHora().toLocalDate().atTime(SelectorFecha.horaDe(selectorFin));
    }

    private void moverFin() {
        LocalDateTime nuevoInicio = selectorInicio.getFechaHora();
        long minutos = Duration.between(inicioAnterior.toLocalTime(), SelectorFecha.horaDe(selectorFin)).toMinutes();
        if (minutos <= 0) {
            minutos = 60;
        }
        inicioAnterior = nuevoInicio;
        LocalTime nuevoFin = nuevoInicio.toLocalTime().plusMinutes(minutos);
        moviendoFin = true;
        SelectorFecha.fijarHora(selectorFin, nuevoFin.isBefore(nuevoInicio.toLocalTime()) ? LocalTime.of(23, 59) : nuevoFin);
        moviendoFin = false;
        validar();
    }

    private void mostrar(String texto, boolean error) {
        mensaje.setForeground(error ? Estilo.ERROR : Estilo.EXITO);
        mensaje.setText(texto);
    }

    private void validar() {
        String problema = problema();
        if (problema == null) {
            mostrar("Horario disponible: puedes confirmar la reserva.", false);
        } else {
            mostrar(problema, true);
        }
    }

    private String problema() {
        Instalacion instalacion = tablaInstalaciones.getSeleccionado();
        if (instalacion == null) {
            return tablaInstalaciones.getCantidad() == 0 ? "Inscríbete en una disciplina para poder reservar."
                    : "Selecciona una instalación en la tabla.";
        }
        LocalDateTime inicio = selectorInicio.getFechaHora();
        LocalDateTime fin = fin();
        if (!inicio.isAfter(LocalDateTime.now())) {
            return "La reserva debe ser para una fecha y hora futuras.";
        }
        if (!fin.isAfter(inicio)) {
            return "La hora de fin debe ser posterior a la de inicio.";
        }
        int jugadores = (Integer) spinnerJugadores.getValue();
        String modalidad = Opcion.valorDe(comboModalidad);
        if (!instalacion.aceptaModalidad(modalidad, jugadores)) {
            return "Modalidad no permitida: " + instalacion.getNombre() + " admite hasta " + instalacion.getCapacidad()
                    + " jugadores, y en sencillos juegan máximo 2 y en dobles máximo 4.";
        }
        if (instalacion.estaOcupada(inicio, fin)) {
            return "Horario ocupado: " + ocupacion(instalacion, inicio, fin) + ".";
        }
        for (Reserva r : socio().getReservas()) {
            if (r.coincideCon(inicio, fin)) {
                return "Ya tienes otra reserva que se cruza con ese horario (" + r.getInstalacion().getNombre() + ").";
            }
        }
        return null;
    }

    private static String ocupacion(Instalacion instalacion, LocalDateTime inicio, LocalDateTime fin) {
        for (Reserva r : instalacion.getReservas()) {
            if (r.coincideCon(inicio, fin)) {
                return instalacion.getNombre() + " está reservada de " + Estilo.fechaHora(r.getInicio()) + " a " + r.getFin().format(HORA);
            }
        }
        return instalacion.getNombre() + " tiene un entrenamiento programado en ese horario";
    }

    private void reservar() {
        Instalacion instalacion = tablaInstalaciones.getSeleccionado();
        LocalDateTime inicio = selectorInicio.getFechaHora();
        LocalDateTime fin = fin();
        int jugadores = (Integer) spinnerJugadores.getValue();
        String modalidad = Opcion.valorDe(comboModalidad);
        boolean ok = ejecutar("Reserva confirmada. ¡Que disfrutes el juego!", () -> {
            Dialogos.requerido(instalacion, "una instalación en la tabla");
            if (!inicio.isAfter(LocalDateTime.now())) {
                throw new ClubException("La reserva debe ser para una fecha y hora futuras.");
            }
            socio().reservarInstalacion(instalacion, inicio, fin, jugadores, modalidad);
        }, texto -> mostrar(texto, true));
        if (ok) {
            mostrar("Reservaste " + instalacion.getNombre() + " el " + Estilo.fechaHora(inicio) + " hasta las " + fin.format(HORA) + ".", false);
        }
    }

    @Override
    public void refrescar() {
        Socio s = socio();
        Instalacion elegida = tablaInstalaciones.getSeleccionado();
        Set<Instalacion> disponibles = new LinkedHashSet<>();
        for (InscripcionIndividual ins : s.getInscripciones()) {
            disponibles.addAll(ins.getDisciplina().getInstalaciones());
        }
        List<Instalacion> lista = new ArrayList<>(disponibles);
        tablaInstalaciones.setDatos(lista);
        int indice = elegida == null ? -1 : lista.indexOf(elegida);
        if (indice < 0 && !lista.isEmpty()) {
            indice = 0;
        }
        if (indice >= 0) {
            int vista = tablaInstalaciones.getTabla().convertRowIndexToView(indice);
            tablaInstalaciones.getTabla().setRowSelectionInterval(vista, vista);
        }
        List<Reserva> mias = new ArrayList<>(s.getReservas());
        mias.sort(Comparator.comparing(Reserva::getInicio).reversed());
        tablaMisReservas.setDatos(mias);
        long vigentes = mias.stream().filter(r -> r.getFin().isAfter(LocalDateTime.now())).count();
        setSubtitulo("Tienes " + vigentes + " reserva(s) vigente(s) de " + mias.size() + " en total");
        validar();
    }
}
