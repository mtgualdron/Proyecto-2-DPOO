package interfaz.entrenador;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Excepciones.ClubException;
import Usuarios.Entrenador;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.Formulario;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;

public class PanelAsistencia extends PanelSeccion {

    private final TablaObjetos<SesionesEntrenamiento> tablaSesiones;
    private final TablaObjetos<Socio> tablaConvocados;
    private final JLabel sesionElegida;
    private final JLabel jugadorElegido;
    private final JRadioButton opcionAsistio;
    private final JRadioButton opcionFalto;
    private final JSpinner nota;
    private final JTextField comentario;
    private SesionesEntrenamiento sesionActual;

    public PanelAsistencia(ContextoAplicacion ctx) {
        super(ctx, "Asistencia", "Registra quién asistió a tus sesiones y evalúa el desempeño de cada jugador");
        tablaSesiones = new TablaObjetos<>(new String[]{"Fecha", "Hora", "Convocados", "Registrados", "Estado"},
                s -> new Object[]{ApoyoEntrenador.fechaSesion(s), s.getHora().toString(),
                        s.getJugConvocados().size(), s.getAsistencias().size(), ApoyoEntrenador.momento(s)});
        tablaSesiones.setAnchoColumna(0, 100);
        tablaConvocados = new TablaObjetos<>(new String[]{"Jugador", "Asistencia", "Nota", "Comentario"},
                j -> {
                    Asistencia a = sesionActual == null ? null : sesionActual.getAsistencia(j);
                    return new Object[]{j.getLogin(), ApoyoEntrenador.estadoAsistencia(a),
                            a != null && a.tieneEvaluacion() ? (Object) a.getNota() : "",
                            a == null ? "" : a.getComentario()};
                });
        tablaConvocados.setAnchoColumna(3, 260);
        sesionElegida = Estilo.etiqueta("Selecciona una sesión.");
        sesionElegida.setFont(Estilo.NEGRITA);
        jugadorElegido = Estilo.etiqueta("Selecciona un jugador convocado.");
        opcionAsistio = new JRadioButton("Asistió", true);
        opcionFalto = new JRadioButton("Faltó");
        opcionAsistio.setOpaque(false);
        opcionFalto.setOpaque(false);
        opcionAsistio.setFont(Estilo.NORMAL);
        opcionFalto.setFont(Estilo.NORMAL);
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(opcionAsistio);
        grupo.add(opcionFalto);
        nota = new JSpinner(new SpinnerNumberModel(7, 0, 10, 1));
        nota.setFont(Estilo.NORMAL);
        comentario = Estilo.campoTexto(24);

        tablaSesiones.alSeleccionar(this::mostrarSesion);
        tablaConvocados.alSeleccionar(this::mostrarJugador);

        PanelTarjeta tarjetaSesiones = new PanelTarjeta("Mis sesiones", tablaSesiones);
        tarjetaSesiones.setPreferredSize(new Dimension(500, 0));

        JPanel opciones = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        opciones.setOpaque(false);
        opciones.add(opcionAsistio);
        opciones.add(javax.swing.Box.createHorizontalStrut(14));
        opciones.add(opcionFalto);

        Formulario formulario = new Formulario();
        formulario.agregarFila(jugadorElegido);
        formulario.agregar("Asistencia:", opciones);
        formulario.agregarBotones(Boton.primario("Registrar asistencia", e -> registrarAsistencia()),
                Boton.secundario("Todos asistieron", e -> registrarTodos()));
        formulario.agregar("Nota (0 a 10):", nota);
        formulario.agregar("Comentario:", comentario);
        formulario.agregarBotones(Boton.primario("Guardar evaluación", e -> registrarEvaluacion()));

        PanelTarjeta tarjetaConvocados = new PanelTarjeta("Jugadores convocados");
        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setOpaque(false);
        contenido.add(sesionElegida, BorderLayout.NORTH);
        contenido.add(tablaConvocados, BorderLayout.CENTER);
        contenido.add(formulario, BorderLayout.SOUTH);
        tarjetaConvocados.setContenido(contenido);

        JPanel cuerpo = new JPanel(new BorderLayout(16, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetaSesiones, BorderLayout.WEST);
        cuerpo.add(tarjetaConvocados, BorderLayout.CENTER);
        setContenido(cuerpo);
    }

    private Entrenador entrenador() {
        return (Entrenador) usuario();
    }

    private void mostrarSesion(SesionesEntrenamiento sesion) {
        sesionActual = sesion;
        if (sesion == null) {
            sesionElegida.setText("Selecciona una sesión.");
            tablaConvocados.setDatos(new ArrayList<>());
            return;
        }
        sesionElegida.setText("Sesión del " + Estilo.fechaHora(sesion.getInicio()) + " en " + sesion.getInstalacion().getNombre()
                + " · " + sesion.getJugConvocados().size() + " convocados");
        List<Socio> convocados = new ArrayList<>(sesion.getJugConvocados());
        convocados.sort((a, b) -> a.getLogin().compareTo(b.getLogin()));
        tablaConvocados.setDatos(convocados);
    }

    private void mostrarJugador(Socio jugador) {
        if (jugador == null || sesionActual == null) {
            jugadorElegido.setText("Selecciona un jugador convocado.");
            return;
        }
        jugadorElegido.setText("Jugador: " + jugador.getLogin());
        Asistencia a = sesionActual.getAsistencia(jugador);
        if (a != null) {
            opcionAsistio.setSelected(Asistencia.asistio.equals(a.getEstado()));
            opcionFalto.setSelected(!Asistencia.asistio.equals(a.getEstado()));
            if (a.tieneEvaluacion()) {
                nota.setValue(a.getNota());
            }
            comentario.setText(a.getComentario());
        } else {
            opcionAsistio.setSelected(true);
            comentario.setText("");
        }
    }

    private void validarSesionRealizada(SesionesEntrenamiento sesion) {
        Dialogos.requerido(sesion, "una sesión");
        if (sesion.getInicio().isAfter(LocalDateTime.now())) {
            throw new ClubException("Esa sesión aún no se ha realizado; podrás registrar la asistencia cuando ocurra.");
        }
    }

    private void registrarAsistencia() {
        SesionesEntrenamiento sesion = sesionActual;
        Socio jugador = tablaConvocados.getSeleccionado();
        String estado = opcionAsistio.isSelected() ? Asistencia.asistio : Asistencia.fallo;
        ejecutar(null, () -> {
            validarSesionRealizada(sesion);
            Dialogos.requerido(jugador, "un jugador convocado");
            entrenador().registrarAsistencia(sesion, jugador, estado);
        });
        restaurar(sesion, jugador);
    }

    private void registrarTodos() {
        SesionesEntrenamiento sesion = sesionActual;
        int[] registrados = new int[1];
        ejecutar(null, () -> {
            validarSesionRealizada(sesion);
            for (Socio s : sesion.getJugConvocados()) {
                if (sesion.getAsistencia(s) == null) {
                    entrenador().registrarAsistencia(sesion, s, Asistencia.asistio);
                    registrados[0]++;
                }
            }
            if (registrados[0] == 0) {
                throw new ClubException("Todos los convocados ya tienen la asistencia registrada.");
            }
        });
        restaurar(sesion, null);
    }

    private void registrarEvaluacion() {
        SesionesEntrenamiento sesion = sesionActual;
        Socio jugador = tablaConvocados.getSeleccionado();
        ejecutar("Evaluación guardada.", () -> {
            validarSesionRealizada(sesion);
            Dialogos.requerido(jugador, "un jugador convocado");
            entrenador().registrarEvaluacion(sesion, jugador, (Integer) nota.getValue(), comentario.getText());
        });
        restaurar(sesion, jugador);
    }

    private void restaurar(SesionesEntrenamiento sesion, Socio jugador) {
        ApoyoEntrenador.seleccionar(tablaSesiones, sesion);
        ApoyoEntrenador.seleccionar(tablaConvocados, jugador);
    }

    @Override
    public void refrescar() {
        SesionesEntrenamiento previa = sesionActual;
        List<SesionesEntrenamiento> sesiones = ApoyoEntrenador.sesionesRecientesPrimero(entrenador());
        tablaSesiones.setDatos(sesiones);
        mostrarSesion(null);
        if (previa == null) {
            for (SesionesEntrenamiento s : sesiones) {
                if (!s.getInicio().isAfter(LocalDateTime.now())) {
                    previa = s;
                    break;
                }
            }
        }
        ApoyoEntrenador.seleccionar(tablaSesiones, previa);
    }
}
