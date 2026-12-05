package interfaz.entrenador;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import DeporteConjunto.Equipo;
import DeporteIndividual.Instalacion;
import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Excepciones.ClubException;
import Usuarios.Entrenador;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.FormularioEnLinea;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.SelectorFecha;
import interfaz.componentes.TablaObjetos;

public class PanelSesiones extends PanelSeccion {

    private static final String SIN_REGISTRAR = "Sin registrar";
    private static final String ASISTIO = "Asistió";
    private static final String FALTO = "Faltó";

    private static final class Convocado {
        private final Socio socio;
        private String estado;
        private String nota;
        private String comentario;
        private boolean modificado;

        private Convocado(Socio socio, Asistencia a) {
            this.socio = socio;
            this.estado = ApoyoEntrenador.estadoAsistencia(a);
            this.nota = a != null && a.tieneEvaluacion() ? String.valueOf(a.getNota()) : "";
            this.comentario = a == null || a.getComentario() == null ? "" : a.getComentario();
        }
    }

    private final TablaObjetos<SesionesEntrenamiento> tablaSesiones;
    private final TablaObjetos<Convocado> tablaConvocados;
    private final PanelTarjeta tarjetaConvocados;
    private final JLabel ayuda;
    private final SelectorFecha fecha;
    private final JSpinner hora;
    private final JSpinner duracion;
    private final JComboBox<Instalacion> instalacion;
    private SesionesEntrenamiento sesionActual;
    private boolean cargando;

    public PanelSesiones(ContextoAplicacion ctx) {
        super(ctx, "Entrenamientos", "Programa sesiones, convoca jugadores y registra su asistencia y desempeño");
        fecha = new SelectorFecha(LocalDate.now().plusDays(1));
        hora = SelectorFecha.selectorHora(LocalTime.of(16, 0));
        duracion = new JSpinner(new SpinnerNumberModel(90, 15, 240, 15));
        duracion.setFont(Estilo.NORMAL);
        instalacion = Estilo.combo(new ArrayList<Instalacion>());
        FormularioEnLinea programar = new FormularioEnLinea()
                .agregar("Fecha", fecha, 0.8)
                .agregar("Hora", hora, 0.5)
                .agregar("Duración (min)", duracion, 0.5)
                .agregar("Instalación", instalacion, 1.4)
                .agregarBotones(Boton.primario("Programar", e -> programar()));

        tablaSesiones = new TablaObjetos<>(new String[]{"Fecha", "Hora", "Instalación", "Convocados", "Estado"},
                s -> new Object[]{ApoyoEntrenador.fechaSesion(s), s.getHora().toString(), s.getInstalacion().getNombre(),
                        s.getJugConvocados().size(), ApoyoEntrenador.momento(s)});
        tablaSesiones.setAnchoColumna(0, 90);
        tablaSesiones.setAnchoColumna(1, 55);
        tablaSesiones.setAnchoColumna(2, 140);
        tablaSesiones.setAnchoColumna(3, 85);
        tablaSesiones.setAnchoColumna(4, 80);
        tablaSesiones.alSeleccionar(s -> {
            if (!cargando) {
                mostrarSesion(s);
            }
        });

        tablaConvocados = new TablaObjetos<>(new String[]{"Jugador", "Estado", "Nota", "Comentario"},
                c -> new Object[]{c.socio.getLogin(), c.estado, c.nota, c.comentario});
        tablaConvocados.setOpcionesColumna(1, new Object[]{SIN_REGISTRAR, ASISTIO, FALTO});
        tablaConvocados.setColumnaEditable(2, Object.class);
        tablaConvocados.setColumnaEditable(3, Object.class);
        tablaConvocados.setAnchoColumna(0, 110);
        tablaConvocados.setAnchoColumna(1, 100);
        tablaConvocados.setAnchoColumna(2, 50);
        tablaConvocados.setAnchoColumna(3, 260);
        tablaConvocados.alEditar((c, columna, valor) -> {
            String texto = valor == null ? "" : valor.toString().trim();
            if (columna == 1) {
                c.estado = texto;
            } else if (columna == 2) {
                c.nota = texto;
            } else if (columna == 3) {
                c.comentario = texto;
            }
            c.modificado = true;
        });
        ayuda = Estilo.etiquetaSecundaria(" ");
        JPanel cuerpoConvocados = new JPanel(new BorderLayout(0, 8));
        cuerpoConvocados.setOpaque(false);
        cuerpoConvocados.add(ayuda, BorderLayout.NORTH);
        cuerpoConvocados.add(tablaConvocados, BorderLayout.CENTER);
        tarjetaConvocados = new PanelTarjeta("Convocados", cuerpoConvocados);
        tarjetaConvocados.agregarBotonPie(Boton.secundario("Convocar jugador", e -> convocar()));
        tarjetaConvocados.agregarBotonPie(Boton.primario("Guardar entrenamiento", e -> guardar()));

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setOpaque(false);
        contenido.add(new PanelTarjeta("Programar sesión", programar), BorderLayout.NORTH);
        contenido.add(proporcion(new PanelTarjeta("Sesiones", tablaSesiones), 0.46, tarjetaConvocados, 16), BorderLayout.CENTER);
        setContenido(contenido);
    }

    private Entrenador entrenador() {
        return (Entrenador) usuario();
    }

    private static boolean yaOcurrio(SesionesEntrenamiento s) {
        return s != null && !s.getInicio().isAfter(LocalDateTime.now());
    }

    private void mostrarSesion(SesionesEntrenamiento sesion) {
        sesionActual = sesion;
        List<Convocado> filas = new ArrayList<>();
        if (sesion == null) {
            tarjetaConvocados.setTitulo("Convocados");
            ayuda.setText("Selecciona una sesión en la tabla.");
        } else {
            List<Socio> convocados = new ArrayList<>(sesion.getJugConvocados());
            convocados.sort(Comparator.comparing(Socio::getLogin));
            for (Socio s : convocados) {
                filas.add(new Convocado(s, sesion.getAsistencia(s)));
            }
            tarjetaConvocados.setTitulo("Convocados · " + Estilo.fechaHora(sesion.getInicio()) + " · " + sesion.getInstalacion().getNombre());
            ayuda.setText(yaOcurrio(sesion)
                    ? "Edita Estado, Nota (0 a 10) y Comentario de cada jugador y pulsa Guardar entrenamiento."
                    : "Sesión próxima: la asistencia y las notas se registran cuando la sesión ya se haya realizado.");
        }
        tablaConvocados.setDatos(filas);
        tablaConvocados.setEdicionHabilitada(yaOcurrio(sesion));
    }

    private void programar() {
        SesionesEntrenamiento[] creada = new SesionesEntrenamiento[1];
        ejecutar("Sesión programada. Ahora puedes convocar a los jugadores.", () -> {
            Instalacion lugar = Dialogos.requerido((Instalacion) instalacion.getSelectedItem(), "la instalación");
            LocalDate dia = fecha.getFecha();
            if (dia.isBefore(LocalDate.now())) {
                throw new ClubException("La fecha de la sesión no puede estar en el pasado.");
            }
            creada[0] = entrenador().programarSesion(dia, SelectorFecha.horaDe(hora), (Integer) duracion.getValue(), lugar);
            club().agregarSesion(creada[0]);
        });
        ApoyoEntrenador.seleccionar(tablaSesiones, creada[0]);
    }

    private void convocar() {
        SesionesEntrenamiento sesion = sesionActual;
        if (sesion == null) {
            Dialogos.error(this, "Selecciona una sesión en la tabla.");
            return;
        }
        List<Socio> disponibles = new ArrayList<>();
        for (Socio s : club().getSociosActivos()) {
            if (!s.getComposicion().isEmpty() && !sesion.fueConvocado(s)) {
                disponibles.add(s);
            }
        }
        disponibles.sort(Comparator.comparing(Socio::getLogin));
        JRadioButton porJugador = new JRadioButton("Un jugador", true);
        JRadioButton porEquipo = new JRadioButton("Equipo completo");
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(porJugador);
        grupo.add(porEquipo);
        JComboBox<Socio> jugador = Estilo.combo(disponibles);
        JComboBox<Equipo> equipo = Estilo.combo(club().getEquiposActivos());
        equipo.setEnabled(false);
        porJugador.addActionListener(e -> {
            jugador.setEnabled(true);
            equipo.setEnabled(false);
        });
        porEquipo.addActionListener(e -> {
            jugador.setEnabled(false);
            equipo.setEnabled(true);
        });
        JPanel opciones = new JPanel(new GridLayout(2, 2, 12, 8));
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{porJugador, jugador, porEquipo, equipo}) {
            c.setFont(Estilo.NORMAL);
            opciones.add(c);
        }
        if (!Dialogos.formulario(this, "Convocar a la sesión del " + Estilo.fechaHora(sesion.getInicio()), opciones)) {
            return;
        }
        if (porJugador.isSelected()) {
            Socio elegido = (Socio) jugador.getSelectedItem();
            ejecutar(null, () -> entrenador().convocarJugador(sesion, Dialogos.requerido(elegido, "un jugador")));
        } else {
            convocarEquipo(sesion, (Equipo) equipo.getSelectedItem());
        }
        ApoyoEntrenador.seleccionar(tablaSesiones, sesion);
    }

    private void convocarEquipo(SesionesEntrenamiento sesion, Equipo elegido) {
        List<String> problemas = new ArrayList<>();
        int[] convocados = new int[1];
        boolean exito = ejecutar(null, () -> {
            Dialogos.requerido(elegido, "un equipo");
            for (Socio s : elegido.getJugadores()) {
                if (sesion.fueConvocado(s)) {
                    continue;
                }
                try {
                    entrenador().convocarJugador(sesion, s);
                    convocados[0]++;
                } catch (ClubException e) {
                    problemas.add(e.getMessage());
                }
            }
        });
        if (exito) {
            StringBuilder mensaje = new StringBuilder("Se convocaron " + convocados[0] + " jugador(es) de " + elegido.getNombre() + ".");
            if (!problemas.isEmpty()) {
                mensaje.append("\n\nNo se pudo convocar a algunos jugadores:");
                for (String p : problemas) {
                    mensaje.append("\n• ").append(p);
                }
            }
            Dialogos.info(this, mensaje.toString());
        }
    }

    private void guardar() {
        SesionesEntrenamiento sesion = sesionActual;
        tablaConvocados.terminarEdicion();
        if (sesion == null) {
            Dialogos.error(this, "Selecciona una sesión en la tabla.");
            return;
        }
        if (!yaOcurrio(sesion)) {
            Dialogos.error(this, "La sesión aún no se ha realizado; podrás registrar la asistencia cuando termine.");
            return;
        }
        List<Convocado> cambios = new ArrayList<>();
        for (Convocado c : tablaConvocados.getDatos()) {
            if (c.modificado) {
                cambios.add(c);
            }
        }
        if (cambios.isEmpty()) {
            Dialogos.info(this, "No hay cambios por guardar.");
            return;
        }
        ejecutar("Entrenamiento guardado: " + cambios.size() + " jugador(es) actualizados.", () -> {
            List<Integer> notas = new ArrayList<>();
            for (Convocado c : cambios) {
                notas.add(validar(c));
            }
            for (int i = 0; i < cambios.size(); i++) {
                Convocado c = cambios.get(i);
                if (SIN_REGISTRAR.equals(c.estado)) {
                    continue;
                }
                entrenador().registrarAsistencia(sesion, c.socio, ASISTIO.equals(c.estado) ? Asistencia.asistio : Asistencia.fallo);
                if (notas.get(i) != null) {
                    entrenador().registrarEvaluacion(sesion, c.socio, notas.get(i), c.comentario);
                }
            }
        });
    }

    private Integer validar(Convocado c) {
        String login = c.socio.getLogin();
        boolean conEvaluacion = !c.nota.isEmpty() || !c.comentario.isEmpty();
        if (SIN_REGISTRAR.equals(c.estado)) {
            if (sesionActual.getAsistencia(c.socio) != null) {
                throw new ClubException("La asistencia de " + login + " ya fue registrada; elige Asistió o Faltó.");
            }
            if (conEvaluacion) {
                throw new ClubException("Registra primero si " + login + " asistió para poder evaluarlo.");
            }
            return null;
        }
        if (!ASISTIO.equals(c.estado) || !conEvaluacion) {
            return null;
        }
        int nota = Dialogos.entero(c.nota, "Nota de " + login);
        if (nota < 0 || nota > 10) {
            throw new ClubException("La nota de " + login + " debe estar entre 0 y 10.");
        }
        if (c.comentario.isEmpty()) {
            throw new ClubException("Escribe un comentario para " + login + " junto con su nota.");
        }
        return nota;
    }

    @Override
    public void refrescar() {
        cargando = true;
        SesionesEntrenamiento previa = sesionActual;
        tablaSesiones.setDatos(ApoyoEntrenador.sesionesRecientesPrimero(entrenador()));
        List<Instalacion> instalaciones = new ArrayList<>(club().getInstalaciones());
        instalaciones.sort(Comparator.comparing(Instalacion::getNombre));
        Estilo.recargarCombo(instalacion, instalaciones);
        cargando = false;
        mostrarSesion(null);
        if (previa == null) {
            List<SesionesEntrenamiento> proximas = ApoyoEntrenador.proximas(entrenador());
            previa = proximas.isEmpty() ? null : proximas.get(0);
        }
        ApoyoEntrenador.seleccionar(tablaSesiones, previa);
    }
}
