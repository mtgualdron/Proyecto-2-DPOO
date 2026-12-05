package interfaz.admin;

import java.awt.BorderLayout;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

import DeporteConjunto.Categoria;
import DeporteConjunto.ComposicionEquipo;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.Formulario;
import interfaz.componentes.FormularioEnLinea;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;

public class PanelEquipos extends PanelAdmin {

    private final TablaObjetos<Equipo> equipos;
    private final TablaObjetos<ComposicionEquipo> composicion;
    private final PanelTarjeta tarjetaComposicion;
    private final JCheckBox verInactivos;
    private final JTextField nombre;
    private final JComboBox<DeporteConjunto> deporte;
    private final JComboBox<Categoria> categoria;
    private final JTextField cupo;

    public PanelEquipos(ContextoAplicacion ctx) {
        super(ctx, "Gestión de equipos", "Crea equipos, administra su composición y consulta la habilitación de cada jugador");
        nombre = Estilo.campoTexto(14);
        deporte = Estilo.combo(new ArrayList<DeporteConjunto>());
        categoria = Estilo.combo(new ArrayList<Categoria>());
        cupo = Estilo.campoTexto(5);
        FormularioEnLinea formulario = new FormularioEnLinea()
                .agregar("Nombre", nombre, 1.4)
                .agregar("Deporte", deporte)
                .agregar("Categoría", categoria)
                .agregar("Cupo máx.", cupo, 0.4)
                .agregarBotones(Boton.primario("Crear equipo", e -> crearEquipo()));

        equipos = new TablaObjetos<>(new String[]{"Equipo", "Deporte", "Categoría", "Jugadores", "Estado"},
                e -> new Object[]{e.getNombre(), e.getDeporte().getNombre(), e.getCategoria().getNombre(),
                        e.getJugadores().size() + " / " + e.getCupoMaximo(), estado(e)});
        equipos.setAnchoColumna(0, 100);
        equipos.setAnchoColumna(1, 90);
        equipos.setAnchoColumna(2, 80);
        equipos.setAnchoColumna(3, 70);
        equipos.setAnchoColumna(4, 100);
        equipos.alSeleccionar(e -> mostrarComposicion());
        verInactivos = new JCheckBox("Mostrar equipos dados de baja");
        verInactivos.setOpaque(false);
        verInactivos.setFont(Estilo.NORMAL);
        verInactivos.addActionListener(e -> refrescar());
        JPanel cuerpoEquipos = new JPanel(new BorderLayout(0, 8));
        cuerpoEquipos.setOpaque(false);
        cuerpoEquipos.add(verInactivos, BorderLayout.NORTH);
        cuerpoEquipos.add(equipos, BorderLayout.CENTER);
        PanelTarjeta tarjetaEquipos = new PanelTarjeta("Equipos", cuerpoEquipos);
        tarjetaEquipos.agregarBotonPie(Boton.peligro("Dar de baja equipo", e -> darDeBaja()));

        composicion = new TablaObjetos<>(new String[]{"Login", "Posición", "Camiseta", "Edad", "Apto", "Estado"},
                c -> new Object[]{c.getJugador().getLogin(), c.getPosicion(), c.getNumeroCamiseta(), c.getJugador().getEdad(),
                        Estilo.siNo(c.getJugador().isFisicoApto()), estado(c)});
        composicion.setAnchoColumna(0, 110);
        composicion.setAnchoColumna(5, 120);
        tarjetaComposicion = new PanelTarjeta("Composición del equipo seleccionado", composicion);
        tarjetaComposicion.agregarBotonPie(Boton.primario("Agregar jugador", e -> agregarJugador()));
        tarjetaComposicion.agregarBotonPie(Boton.peligro("Retirar jugador", e -> retirarJugador()));

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setOpaque(false);
        contenido.add(new PanelTarjeta("Nuevo equipo", formulario), BorderLayout.NORTH);
        contenido.add(proporcion(tarjetaEquipos, 0.46, tarjetaComposicion, 16), BorderLayout.CENTER);
        setContenido(contenido);
    }

    private static String estado(Equipo e) {
        if (!e.isActivo()) {
            return "Dado de baja";
        }
        return e.cumpleMinimoJugadores() ? "Puede jugar" : "Incompleto";
    }

    private static String estado(ComposicionEquipo c) {
        if (!c.getJugador().isFisicoApto()) {
            return "No habilitado";
        }
        return c.estaSuspendido() ? "Suspendido" : "Habilitado";
    }

    @Override
    public void refrescar() {
        Estilo.recargarCombo(deporte, club().getDeportes());
        Estilo.recargarCombo(categoria, club().getCategorias());
        Equipo seleccionado = equipos.getSeleccionado();
        List<Equipo> lista = new ArrayList<>(verInactivos.isSelected() ? club().getEquipos() : club().getEquiposActivos());
        Collator orden = Collator.getInstance(Locale.forLanguageTag("es"));
        lista.sort(Comparator.comparing((Equipo e) -> e.getDeporte().getNombre(), orden).thenComparing(Equipo::getNombre, orden));
        equipos.setDatos(lista);
        int indice = seleccionado == null ? (lista.isEmpty() ? -1 : 0) : lista.indexOf(seleccionado);
        if (indice >= 0) {
            int vista = equipos.getTabla().convertRowIndexToView(indice);
            equipos.getTabla().setRowSelectionInterval(vista, vista);
        }
        mostrarComposicion();
    }

    private void mostrarComposicion() {
        Equipo e = equipos.getSeleccionado();
        if (e == null) {
            composicion.setDatos(new ArrayList<>());
            tarjetaComposicion.setTitulo("Composición del equipo seleccionado");
            return;
        }
        composicion.setDatos(e.getComposicion());
        tarjetaComposicion.setTitulo("Composición de " + e.getNombre() + " · " + e.getDeporte().getNombre() + " "
                + e.getCategoria().getNombre());
    }

    private void crearEquipo() {
        ejecutar("Equipo creado correctamente.", () -> {
            int cupoMaximo = Dialogos.entero(cupo.getText(), "Cupo máx.");
            admin().crearEquipo(club(), nombre.getText().trim(), (DeporteConjunto) Dialogos.requerido(deporte.getSelectedItem(), "un deporte"),
                    (Categoria) Dialogos.requerido(categoria.getSelectedItem(), "una categoría"), cupoMaximo);
            nombre.setText("");
            cupo.setText("");
        });
    }

    private void darDeBaja() {
        Equipo e = equipos.getSeleccionado();
        if (e == null) {
            Dialogos.error(this, "Selecciona un equipo en la tabla.");
            return;
        }
        if (Dialogos.confirmar(this, "¿Dar de baja el equipo " + e.getNombre() + "? Conservará su historial pero no recibirá jugadores ni partidos.")) {
            ejecutar("El equipo " + e.getNombre() + " fue dado de baja.", () -> admin().darDeBajaEquipo(club(), e));
        }
    }

    private void agregarJugador() {
        Equipo e = equipos.getSeleccionado();
        if (e == null) {
            Dialogos.error(this, "Selecciona un equipo en la tabla.");
            return;
        }
        List<Socio> disponibles = new ArrayList<>();
        for (Socio s : club().getSociosActivos()) {
            if (!e.tieneJugador(s)) {
                disponibles.add(s);
            }
        }
        disponibles.sort(Comparator.comparing(Socio::getLogin));
        JComboBox<Socio> socio = Estilo.combo(disponibles);
        JTextField posicion = Estilo.campoTexto(14);
        JTextField camiseta = Estilo.campoTexto(5);
        Formulario formulario = new Formulario()
                .agregar("Socio", socio)
                .agregar("Posición", posicion)
                .agregar("Camiseta", camiseta);
        if (!Dialogos.formulario(this, "Agregar jugador a " + e.getNombre(), formulario)) {
            return;
        }
        ejecutar("Jugador agregado al equipo.", () -> {
            Socio s = (Socio) Dialogos.requerido(socio.getSelectedItem(), "un socio");
            int numero = Dialogos.entero(camiseta.getText(), "Camiseta");
            e.agregarJugador(s, posicion.getText().trim(), numero);
        });
    }

    private void retirarJugador() {
        Equipo e = equipos.getSeleccionado();
        ComposicionEquipo c = composicion.getSeleccionado();
        if (e == null || c == null) {
            Dialogos.error(this, "Selecciona un jugador de la composición.");
            return;
        }
        if (Dialogos.confirmar(this, "¿Retirar a " + c.getJugador().getLogin() + " de " + e.getNombre() + "?")) {
            ejecutar(c.getJugador().getLogin() + " fue retirado del equipo.", () -> e.retirarJugador(c.getJugador()));
        }
    }
}
