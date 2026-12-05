package interfaz.socio;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import DeporteConjunto.ComposicionEquipo;
import DeporteConjunto.Equipo;
import Excepciones.ClubException;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.Formulario;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;

public class PanelMisEquipos extends PanelSeccion {

    private final TablaObjetos<ComposicionEquipo> tablaMisEquipos;
    private final TablaObjetos<Equipo> tablaDisponibles;
    private final JLabel detalleEstado;
    private final JLabel equipoElegido;
    private final JTextField campoPosicion;
    private final JTextField campoCamiseta;

    public PanelMisEquipos(ContextoAplicacion ctx) {
        super(ctx, "Mis equipos", "Consulta tu estado de habilitación e inscríbete en los equipos del club");
        tablaMisEquipos = new TablaObjetos<>(
                new String[]{"Equipo", "Deporte", "Categoría", "Posición", "Camiseta", "Estado", "Amarillas", "Rojas"},
                c -> new Object[]{c.getEquipo().getNombre(), c.getEquipo().getDeporte().getNombre(), c.getEquipo().getCategoria().getNombre(),
                        c.getPosicion(), c.getNumeroCamiseta(), UtilSocio.estado(c), c.contarAmarillas(), c.contarRojas()});
        detalleEstado = Estilo.etiquetaSecundaria("Selecciona un equipo para ver el detalle de tu estado.");
        tablaMisEquipos.alSeleccionar(c -> detalleEstado.setText(c == null ? "Selecciona un equipo para ver el detalle de tu estado." : c.consultarEstado()));

        PanelTarjeta tarjetaMisEquipos = new PanelTarjeta("Equipos a los que perteneces", tablaMisEquipos);
        tarjetaMisEquipos.agregarAccion(Boton.peligro("Retirarme del equipo", e -> retirarme()));
        tarjetaMisEquipos.setPie(detalleEstado);

        tablaDisponibles = new TablaObjetos<>(new String[]{"Equipo", "Deporte", "Categoría", "Edades", "Jugadores", "Cupos libres"},
                eq -> new Object[]{eq.getNombre(), eq.getDeporte().getNombre(), eq.getCategoria().getNombre(),
                        eq.getCategoria().getEdadMinima() + " a " + eq.getCategoria().getEdadMaxima() + " años",
                        eq.getJugadores().size(), Math.max(0, eq.getCupoMaximo() - eq.getJugadores().size())});
        equipoElegido = Estilo.etiqueta("Ninguno");
        equipoElegido.setFont(Estilo.NEGRITA);
        tablaDisponibles.alSeleccionar(eq -> equipoElegido.setText(eq == null ? "Ninguno" : eq.getNombre() + " (" + eq.getDeporte().getNombre() + ")"));
        PanelTarjeta tarjetaDisponibles = new PanelTarjeta("Equipos disponibles", tablaDisponibles);

        campoPosicion = Estilo.campoTexto(14);
        campoCamiseta = Estilo.campoTexto(6);
        Formulario formulario = new Formulario()
                .agregar("Equipo:", equipoElegido)
                .agregar("Posición:", campoPosicion)
                .agregar("Camiseta:", campoCamiseta)
                .agregarBotones(Boton.primario("Inscribirme", e -> inscribirme()))
                .agregarEspacioFinal();
        PanelTarjeta tarjetaInscripcion = new PanelTarjeta("Inscribirme en un equipo", formulario);
        tarjetaInscripcion.setPreferredSize(new Dimension(340, 0));
        JLabel nota = UtilSocio.nota("La categoría debe corresponder a tu edad, el equipo debe tener cupo "
                + "y la camiseta debe estar libre. Solo puedes estar en un equipo por deporte.", 240);
        tarjetaInscripcion.setPie(nota);

        JPanel abajo = new JPanel(new BorderLayout(16, 0));
        abajo.setOpaque(false);
        abajo.add(tarjetaDisponibles, BorderLayout.CENTER);
        abajo.add(tarjetaInscripcion, BorderLayout.EAST);

        JPanel cuerpo = new JPanel(new GridLayout(2, 1, 0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetaMisEquipos);
        cuerpo.add(abajo);
        setContenido(cuerpo);
    }

    private Socio socio() {
        return (Socio) usuario();
    }

    private void inscribirme() {
        ejecutar("¡Listo! Quedaste inscrito en el equipo.", () -> {
            Equipo equipo = Dialogos.requerido(tablaDisponibles.getSeleccionado(), "un equipo de la lista de disponibles");
            String posicion = campoPosicion.getText().trim();
            if (posicion.isEmpty()) {
                throw new ClubException("Indica la posición en la que juegas.");
            }
            int camiseta = Dialogos.entero(campoCamiseta.getText(), "Número de camiseta");
            socio().inscribirseEnEquipo(equipo, posicion, camiseta);
            campoPosicion.setText("");
            campoCamiseta.setText("");
        });
    }

    private void retirarme() {
        ComposicionEquipo c = tablaMisEquipos.getSeleccionado();
        if (c == null) {
            Dialogos.error(this, "Selecciona el equipo del que te quieres retirar.");
            return;
        }
        if (!Dialogos.confirmar(this, "¿Seguro que quieres retirarte de " + c.getEquipo().getNombre() + "?")) {
            return;
        }
        ejecutar("Te retiraste de " + c.getEquipo().getNombre() + ".", () -> c.getEquipo().retirarJugador(socio()));
    }

    @Override
    public void refrescar() {
        Socio s = socio();
        tablaMisEquipos.setDatos(s.getComposicion());
        List<Equipo> disponibles = new ArrayList<>();
        for (Equipo e : club().getEquiposActivos()) {
            if (!e.tieneJugador(s)) {
                disponibles.add(e);
            }
        }
        tablaDisponibles.setDatos(disponibles);
        detalleEstado.setText("Selecciona un equipo para ver el detalle de tu estado.");
        equipoElegido.setText("Ninguno");
        setSubtitulo("Tienes " + s.getEdad() + " años · perteneces a " + s.getComposicion().size() + " equipo(s)");
    }
}
