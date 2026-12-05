package interfaz.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JPanel;

import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Usuarios.Entrenador;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Estilo;
import interfaz.componentes.Opcion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;

public class PanelEntrenamientos extends PanelAdmin {

    private final JComboBox<Opcion<Entrenador>> entrenador;
    private final TablaObjetos<SesionesEntrenamiento> sesiones;
    private final TablaObjetos<Socio> convocados;
    private final PanelTarjeta tarjetaDetalle;

    public PanelEntrenamientos(ContextoAplicacion ctx) {
        super(ctx, "Entrenamientos", "Historial de sesiones, convocatorias, asistencia y evaluaciones");
        entrenador = Estilo.combo(new ArrayList<Opcion<Entrenador>>());
        entrenador.addActionListener(e -> cargarSesiones());
        sesiones = new TablaObjetos<>(new String[]{"Fecha", "Hora", "Duración (min)", "Entrenador", "Instalación", "Convocados", "Asistieron", "% asistencia"},
                s -> new Object[]{Estilo.fecha(s.getFecha()), s.getHora().toString(), s.getDuracion(), s.getEntrenador().getLogin(),
                        s.getInstalacion().getNombre(), s.getJugConvocados().size(), asistieron(s), porcentaje(s)});
        sesiones.alSeleccionar(s -> mostrarDetalle());
        convocados = new TablaObjetos<>(new String[]{"Jugador", "Asistencia", "Nota", "Comentario"}, this::filaConvocado);
        convocados.setAnchoColumna(3, 320);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(Estilo.etiqueta("Entrenador:"));
        filtros.add(entrenador);
        JPanel cuerpo = new JPanel(new BorderLayout(0, 8));
        cuerpo.setOpaque(false);
        cuerpo.add(filtros, BorderLayout.NORTH);
        cuerpo.add(sesiones, BorderLayout.CENTER);
        tarjetaDetalle = new PanelTarjeta("Convocados", convocados);

        JPanel contenido = new JPanel(new GridLayout(2, 1, 0, 16));
        contenido.setOpaque(false);
        contenido.add(new PanelTarjeta("Historial de sesiones de entrenamiento", cuerpo));
        contenido.add(tarjetaDetalle);
        setContenido(contenido);
    }

    private static int asistieron(SesionesEntrenamiento s) {
        int total = 0;
        for (Asistencia a : s.getAsistencias()) {
            if (Asistencia.asistio.equals(a.getEstado())) {
                total++;
            }
        }
        return total;
    }

    private static String porcentaje(SesionesEntrenamiento s) {
        if (s.getAsistencias().isEmpty() || s.getJugConvocados().isEmpty()) {
            return "Sin registrar";
        }
        return Estilo.numero(Math.round(1000.0 * asistieron(s) / s.getJugConvocados().size()) / 10.0) + " %";
    }

    private Object[] filaConvocado(Socio s) {
        SesionesEntrenamiento sesion = sesiones.getSeleccionado();
        Asistencia a = sesion == null ? null : sesion.getAsistencia(s);
        if (a == null) {
            return new Object[]{s.getLogin(), "Sin registrar", "", ""};
        }
        String estado = Asistencia.asistio.equals(a.getEstado()) ? "Asistió" : "Faltó";
        String nota = a.tieneEvaluacion() ? String.valueOf(a.getNota()) : "";
        return new Object[]{s.getLogin(), estado, nota, a.getComentario() == null ? "" : a.getComentario()};
    }

    @Override
    public void refrescar() {
        Estilo.recargarCombo(entrenador, Opcion.lista("Todos los entrenadores", club().getEntrenadores()));
        if (entrenador.getSelectedIndex() < 0) {
            entrenador.setSelectedIndex(0);
        }
        cargarSesiones();
    }

    private void cargarSesiones() {
        Entrenador elegido = Opcion.valorDe(entrenador);
        List<SesionesEntrenamiento> lista = new ArrayList<>();
        for (SesionesEntrenamiento s : admin().consultarHistorialEntrenamiento(club())) {
            if (elegido == null || s.getEntrenador() == elegido) {
                lista.add(s);
            }
        }
        lista.sort(Comparator.comparing(SesionesEntrenamiento::getInicio).reversed());
        sesiones.setDatos(lista);
        mostrarDetalle();
    }

    private void mostrarDetalle() {
        SesionesEntrenamiento s = sesiones.getSeleccionado();
        if (s == null) {
            tarjetaDetalle.setTitulo("Convocados (selecciona una sesión)");
            convocados.setDatos(new ArrayList<>());
            return;
        }
        tarjetaDetalle.setTitulo("Convocados a la sesión del " + Estilo.fecha(s.getFecha()) + " " + s.getHora() + " en " + s.getInstalacion().getNombre());
        convocados.setDatos(s.getJugConvocados());
    }
}
