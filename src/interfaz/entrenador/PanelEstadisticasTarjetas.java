package interfaz.entrenador;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import DeporteConjunto.DeporteConjunto;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaPartido;
import Partidos.Partido;
import Partidos.PartidoCompetencia;
import Usuarios.Entrenador;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.FormularioEnLinea;
import interfaz.componentes.Opcion;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;

public class PanelEstadisticasTarjetas extends PanelSeccion {

    private final JComboBox<Opcion<Partido>> partido;
    private final JComboBox<Socio> jugador;
    private final JComboBox<Integer> amarillas;
    private final JCheckBox roja;
    private final Boton botonRegistrar;
    private final Map<String, JSpinner> campos;
    private final PanelTarjeta tarjetaCampos;
    private final PanelTarjeta tarjetaTabla;
    private final JPanel contenedorCampos;
    private final JPanel contenedorTabla;
    private final JLabel aviso;
    private TablaObjetos<Socio> tablaEstadisticas;
    private Partido partidoActual;
    private boolean cargando;

    public PanelEstadisticasTarjetas(ContextoAplicacion ctx) {
        super(ctx, "Registro de estadísticas", "Registra el desempeño y las tarjetas de cada jugador en los partidos del club");
        partido = new JComboBox<>();
        partido.setFont(Estilo.NORMAL);
        jugador = Estilo.combo(new ArrayList<Socio>());
        amarillas = Estilo.combo(List.of(0, 1, 2));
        roja = new JCheckBox("Roja");
        roja.setOpaque(false);
        roja.setFont(Estilo.NORMAL);
        botonRegistrar = Boton.primario("Registrar", e -> registrar());
        campos = new LinkedHashMap<>();
        contenedorCampos = new JPanel(new BorderLayout(0, 6));
        contenedorCampos.setOpaque(false);
        contenedorTabla = new JPanel(new BorderLayout());
        contenedorTabla.setOpaque(false);
        aviso = Estilo.etiquetaSecundaria(" ");

        partido.addActionListener(e -> {
            if (!cargando) {
                mostrarPartido();
            }
        });
        jugador.addActionListener(e -> {
            if (!cargando) {
                cargarValores();
            }
        });

        FormularioEnLinea seleccion = new FormularioEnLinea()
                .agregar("Partido", partido, 2.6)
                .agregar("Jugador", jugador, 1);
        tarjetaCampos = new PanelTarjeta("Campos según el deporte", contenedorCampos);
        tarjetaTabla = new PanelTarjeta("Estadísticas del partido", contenedorTabla);

        JPanel superior = new JPanel(new BorderLayout(0, 16));
        superior.setOpaque(false);
        superior.add(new PanelTarjeta("Partido y jugador", seleccion), BorderLayout.NORTH);
        superior.add(tarjetaCampos, BorderLayout.CENTER);
        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(superior, BorderLayout.NORTH);
        cuerpo.add(tarjetaTabla, BorderLayout.CENTER);
        setContenidoAjustable(cuerpo, 580);
    }

    private Entrenador entrenador() {
        return (Entrenador) usuario();
    }

    private static String describir(Partido p) {
        String origen = p instanceof PartidoCompetencia ? ((PartidoCompetencia) p).getCompetencia().getNombre() : "Partido interno";
        return Estilo.fecha(p.getFechaLocal()) + " · " + p.getDeporte().getNombre() + " · " + p.getNombreLocal() + " "
                + p.getMarcador() + " " + p.getNombreVisitante() + " · " + origen;
    }

    private static boolean esFutbol(Partido p) {
        return p != null && DeporteConjunto.FUTBOL.equalsIgnoreCase(p.getDeporte().getNombre());
    }

    private static List<String> numericas(Partido p) {
        List<String> nombres = new ArrayList<>(EstadisticaPartido.nombresPara(p.getDeporte()));
        nombres.remove(EstadisticaFutbol.AMARILLAS);
        nombres.remove(EstadisticaFutbol.ROJAS);
        return nombres;
    }

    private static String tarjetas(EstadisticaPartido e) {
        if (e == null) {
            return "-";
        }
        int a = e.getValor(EstadisticaFutbol.AMARILLAS);
        boolean r = e.getValor(EstadisticaFutbol.ROJAS) > 0;
        String texto = a == 0 ? "" : a == 1 ? "1 amarilla" : a + " amarillas";
        if (r) {
            texto = texto.isEmpty() ? "Roja" : texto + " + roja";
        }
        return texto.isEmpty() ? "Sin tarjetas" : texto;
    }

    private void mostrarPartido() {
        Partido p = Opcion.valorDe(partido);
        boolean reconstruir = tablaEstadisticas == null || partidoActual == null || p == null
                || partidoActual.getDeporte() != p.getDeporte();
        partidoActual = p;
        boolean previo = cargando;
        cargando = true;
        Socio elegido = (Socio) jugador.getSelectedItem();
        List<Socio> participantes = p == null ? new ArrayList<>() : new ArrayList<>(p.getParticipantes());
        participantes.sort(Comparator.comparing(Socio::getLogin));
        Estilo.recargarCombo(jugador, participantes);
        if (elegido != null && participantes.contains(elegido)) {
            jugador.setSelectedItem(elegido);
        } else if (jugador.getItemCount() > 0) {
            jugador.setSelectedIndex(0);
        }
        cargando = previo;
        if (reconstruir) {
            construirTabla();
            construirCampos();
        }
        tablaEstadisticas.setDatos(participantes);
        tarjetaTabla.setTitulo(p == null ? "Estadísticas del partido"
                : "Estadísticas del partido · " + p.getNombreLocal() + " " + p.getMarcador() + " " + p.getNombreVisitante()
                + " · " + participantes.size() + " participantes");
        cargarValores();
    }

    private void construirTabla() {
        List<String> nombres = partidoActual == null ? new ArrayList<>() : numericas(partidoActual);
        boolean futbol = esFutbol(partidoActual);
        String[] columnas = new String[nombres.size() + (futbol ? 2 : 1)];
        columnas[0] = "Jugador";
        for (int i = 0; i < nombres.size(); i++) {
            columnas[i + 1] = nombres.get(i);
        }
        if (futbol) {
            columnas[columnas.length - 1] = "Tarjetas";
        }
        tablaEstadisticas = new TablaObjetos<>(columnas, s -> {
            Object[] fila = new Object[columnas.length];
            fila[0] = s.getLogin();
            EstadisticaPartido e = partidoActual == null ? null : partidoActual.getEstadistica(s);
            for (int i = 0; i < nombres.size(); i++) {
                fila[i + 1] = e == null ? "-" : (Object) e.getValor(nombres.get(i));
            }
            if (futbol) {
                fila[columnas.length - 1] = tarjetas(e);
            }
            return fila;
        });
        tablaEstadisticas.alSeleccionar(s -> {
            if (s != null) {
                jugador.setSelectedItem(s);
            }
        });
        contenedorTabla.removeAll();
        contenedorTabla.add(tablaEstadisticas, BorderLayout.CENTER);
        contenedorTabla.revalidate();
        contenedorTabla.repaint();
    }

    private void construirCampos() {
        campos.clear();
        FormularioEnLinea formulario = new FormularioEnLinea();
        if (partidoActual == null) {
            tarjetaCampos.setTitulo("Campos según el deporte");
            aviso.setText("Aún no hay partidos registrados en el club.");
        } else {
            tarjetaCampos.setTitulo("Campos según el deporte · " + partidoActual.getDeporte().getNombre());
            for (String nombre : numericas(partidoActual)) {
                JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, 500, 1));
                spinner.setFont(Estilo.NORMAL);
                campos.put(nombre, spinner);
                formulario.agregar(nombre, spinner, 0.6);
            }
            if (esFutbol(partidoActual)) {
                formulario.agregar("Amarillas", amarillas, 0.5);
                formulario.agregar(" ", roja, 0.3);
                aviso.setText("Dos amarillas o una roja en el último partido suspenden al jugador en su equipo.");
            } else {
                aviso.setText("Las tarjetas solo se registran en partidos de fútbol.");
            }
            formulario.agregarBotones(botonRegistrar);
        }
        contenedorCampos.removeAll();
        contenedorCampos.add(formulario, BorderLayout.CENTER);
        contenedorCampos.add(aviso, BorderLayout.SOUTH);
        contenedorCampos.revalidate();
        contenedorCampos.repaint();
    }

    private void cargarValores() {
        Socio s = (Socio) jugador.getSelectedItem();
        EstadisticaPartido e = partidoActual == null || s == null ? null : partidoActual.getEstadistica(s);
        for (Map.Entry<String, JSpinner> campo : campos.entrySet()) {
            campo.getValue().setValue(e == null ? 0 : e.getValor(campo.getKey()));
        }
        if (esFutbol(partidoActual)) {
            amarillas.setSelectedItem(e == null ? 0 : Math.min(2, e.getValor(EstadisticaFutbol.AMARILLAS)));
            roja.setSelected(e != null && e.getValor(EstadisticaFutbol.ROJAS) > 0);
        }
    }

    private void registrar() {
        Partido p = partidoActual;
        Socio s = (Socio) jugador.getSelectedItem();
        Map<String, Integer> valores = new LinkedHashMap<>();
        for (Map.Entry<String, JSpinner> campo : campos.entrySet()) {
            valores.put(campo.getKey(), (Integer) campo.getValue().getValue());
        }
        if (esFutbol(p)) {
            valores.put(EstadisticaFutbol.AMARILLAS, (Integer) amarillas.getSelectedItem());
            valores.put(EstadisticaFutbol.ROJAS, roja.isSelected() ? 1 : 0);
        }
        ejecutar("Estadísticas de " + (s == null ? "" : s.getLogin()) + " registradas.", () -> {
            Dialogos.requerido(p, "un partido");
            Dialogos.requerido(s, "un jugador");
            entrenador().registrarEstadistica(p, s, valores);
        });
        restaurar(p, s);
    }

    private void restaurar(Partido p, Socio s) {
        if (p == null) {
            return;
        }
        for (int i = 0; i < partido.getItemCount(); i++) {
            if (partido.getItemAt(i).getValor() == p) {
                partido.setSelectedIndex(i);
                break;
            }
        }
        if (s != null) {
            jugador.setSelectedItem(s);
        }
    }

    @Override
    public void refrescar() {
        cargando = true;
        List<Partido> partidos = new ArrayList<>(club().getPartidos());
        partidos.sort(Comparator.comparing(Partido::getFechaLocal).reversed());
        List<Opcion<Partido>> opciones = new ArrayList<>();
        for (Partido p : partidos) {
            opciones.add(new Opcion<>(describir(p), p));
        }
        Estilo.recargarCombo(partido, opciones);
        if (partido.getSelectedIndex() < 0 && partido.getItemCount() > 0) {
            partido.setSelectedIndex(0);
        }
        cargando = false;
        mostrarPartido();
    }
}
