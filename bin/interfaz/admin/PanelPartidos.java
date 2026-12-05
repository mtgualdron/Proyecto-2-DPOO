package interfaz.admin;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import Competencias.Competencia;
import Competencias.EquipoExterno;
import Competencias.InscripcionCompetencia;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import Partidos.EstadisticaPartido;
import Partidos.Partido;
import Partidos.PartidoCompetencia;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.FormularioEnLinea;
import interfaz.componentes.Opcion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.SelectorFecha;
import interfaz.componentes.TablaObjetos;
import reportes.FiltroPartidos;
import reportes.TipoCompetencia;

public class PanelPartidos extends PanelAdmin {

    private static final String LOCAL = "Local";
    private static final String VISITANTE = "Visitante";
    private static final String TARJETA_INTERNO = "interno";
    private static final String TARJETA_EXTERNO = "externo";

    private final JRadioButton modoInterno;
    private final JRadioButton modoCompetencia;
    private final SelectorFecha fecha;
    private final JComboBox<DeporteConjunto> deporte;
    private final JComboBox<Equipo> local;
    private final JComboBox<Equipo> visitante;
    private final JComboBox<Object> externo;
    private final JPanel rival;
    private final JComboBox<Competencia> competencia;
    private final JTextField institucion;
    private final JTextField escenario;
    private final JComboBox<String> condicion;
    private final JTextField marcadorLocal;
    private final JTextField marcadorVisitante;
    private final FormularioEnLinea filaPartido;
    private final FormularioEnLinea filaCompetencia;
    private boolean actualizando;

    private final JComboBox<Opcion<DeporteConjunto>> filtroDeporte;
    private final JComboBox<TipoCompetencia> filtroTipo;
    private final TablaObjetos<Partido> partidos;

    public PanelPartidos(ContextoAplicacion ctx) {
        super(ctx, "Registro de partidos", "Registra partidos internos o de competencia y consulta el historial con sus estadísticas");
        modoInterno = new JRadioButton("Interno", true);
        modoCompetencia = new JRadioButton("Competencia");
        ButtonGroup grupo = new ButtonGroup();
        JPanel modos = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        modos.setOpaque(false);
        modos.add(Estilo.etiqueta("Tipo de partido"));
        modos.add(Box.createHorizontalStrut(12));
        for (JRadioButton r : new JRadioButton[]{modoInterno, modoCompetencia}) {
            r.setOpaque(false);
            r.setFont(Estilo.NORMAL);
            r.addActionListener(e -> actualizarModo());
            grupo.add(r);
            modos.add(r);
            modos.add(Box.createHorizontalStrut(10));
        }

        fecha = new SelectorFecha(ctx.hoy());
        deporte = Estilo.combo(new ArrayList<DeporteConjunto>());
        local = Estilo.combo(new ArrayList<Equipo>());
        visitante = Estilo.combo(new ArrayList<Equipo>());
        externo = Estilo.combo(new ArrayList<>());
        externo.setEditable(true);
        rival = new JPanel(new CardLayout());
        rival.setOpaque(false);
        rival.add(visitante, TARJETA_INTERNO);
        rival.add(externo, TARJETA_EXTERNO);
        competencia = Estilo.combo(new ArrayList<Competencia>());
        institucion = Estilo.campoTexto(12);
        escenario = Estilo.campoTexto(12);
        condicion = Estilo.combo(List.of(LOCAL, VISITANTE));
        marcadorLocal = Estilo.campoTexto(3);
        marcadorVisitante = Estilo.campoTexto(3);
        deporte.addActionListener(e -> recargarEquipos());
        competencia.addActionListener(e -> recargarEquipos());
        externo.addActionListener(e -> {
            if (externo.getSelectedItem() instanceof EquipoExterno) {
                institucion.setText(((EquipoExterno) externo.getSelectedItem()).getClub());
            }
        });

        modos.add(Box.createHorizontalStrut(24));
        modos.add(Estilo.etiqueta("El club juega de"));
        modos.add(Box.createHorizontalStrut(8));
        modos.add(ancho(condicion, 110));
        competencia.setPrototypeDisplayValue(new Competencia("Liga Universitaria", "-", 2026, Competencia.LIGA));

        filaPartido = new FormularioEnLinea()
                .agregar("Fecha", fecha, 0.6)
                .agregar("Deporte", deporte, 0.8)
                .agregar("Equipo local", local)
                .agregar("Visitante / Equipo externo", rival);
        filaCompetencia = new FormularioEnLinea()
                .agregar("Competencia", competencia, 1.2)
                .agregar("Institución rival", institucion)
                .agregar("Escenario", escenario)
                .agregar("Marcador L", marcadorLocal, 0.25)
                .agregar("Marcador V", marcadorVisitante, 0.25)
                .agregarBotones(Boton.primario("Guardar partido", e -> guardarPartido()));
        PanelTarjeta tarjetaRegistro = new PanelTarjeta("Nuevo partido", columna(10, modos, filaPartido, filaCompetencia));

        filtroDeporte = Estilo.combo(new ArrayList<Opcion<DeporteConjunto>>());
        filtroTipo = Estilo.combo(List.of(TipoCompetencia.values()));
        filtroDeporte.addActionListener(e -> cargarPartidos());
        filtroTipo.addActionListener(e -> cargarPartidos());
        partidos = new TablaObjetos<>(new String[]{"Fecha", "Tipo", "Deporte", "Local", "Visitante", "Marcador", "Competencia"},
                p -> new Object[]{Estilo.fecha(p.getFechaLocal()), PartidoCompetencia.TIPO.equals(p.getTipo()) ? "Competencia" : "Interno",
                        p.getDeporte().getNombre(), p.getNombreLocal(), p.getNombreVisitante(), p.getMarcador(), competenciaDe(p)});
        partidos.setAnchoColumna(6, 200);
        partidos.getTabla().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    verEstadisticas();
                }
            }
        });
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filtros.setOpaque(false);
        filtros.add(Estilo.etiqueta("Filtrar por deporte"));
        filtros.add(Box.createHorizontalStrut(8));
        filtros.add(ancho(filtroDeporte, 200));
        filtros.add(Box.createHorizontalStrut(18));
        filtros.add(Estilo.etiqueta("Tipo"));
        filtros.add(Box.createHorizontalStrut(8));
        filtros.add(ancho(filtroTipo, 160));
        JPanel cuerpo = new JPanel(new BorderLayout(0, 10));
        cuerpo.setOpaque(false);
        cuerpo.add(filtros, BorderLayout.NORTH);
        cuerpo.add(partidos, BorderLayout.CENTER);
        PanelTarjeta tarjetaHistorial = new PanelTarjeta("Historial de partidos", cuerpo);
        tarjetaHistorial.agregarBotonPie(Boton.secundario("Ver estadísticas", e -> verEstadisticas()));

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setOpaque(false);
        contenido.add(tarjetaRegistro, BorderLayout.NORTH);
        contenido.add(tarjetaHistorial, BorderLayout.CENTER);
        setContenidoAjustable(contenido, 540);
        actualizarModo();
    }

    private static String competenciaDe(Partido p) {
        if (p instanceof PartidoCompetencia) {
            PartidoCompetencia c = (PartidoCompetencia) p;
            return c.getCompetencia().getNombre() + " · " + c.getEscenario();
        }
        return "—";
    }

    private static String equipoDe(EstadisticaPartido e) {
        for (Equipo eq : e.getPartido().getEquiposParticipantes()) {
            if (eq.tieneJugador(e.getSocio())) {
                return eq.getNombre();
            }
        }
        return "";
    }

    private static String resumen(EstadisticaPartido e) {
        StringBuilder sb = new StringBuilder();
        for (String nombre : e.getNombresEstadisticas()) {
            if (sb.length() > 0) {
                sb.append("  ·  ");
            }
            sb.append(nombre).append(": ").append(e.getValor(nombre));
        }
        return sb.toString();
    }

    private boolean esCompetencia() {
        return modoCompetencia.isSelected();
    }

    private void actualizarModo() {
        boolean c = esCompetencia();
        for (JComponent campo : new JComponent[]{competencia, institucion, escenario, condicion}) {
            campo.setEnabled(c);
        }
        ((CardLayout) rival.getLayout()).show(rival, c ? TARJETA_EXTERNO : TARJETA_INTERNO);
        filaPartido.etiquetaDe(local).setText(c ? "Equipo del club" : "Equipo local");
        filaPartido.etiquetaDe(rival).setText(c ? "Equipo externo" : "Equipo visitante");
        recargarEquipos();
    }

    private void recargarEquipos() {
        if (actualizando) {
            return;
        }
        actualizando = true;
        DeporteConjunto d = (DeporteConjunto) deporte.getSelectedItem();
        List<Equipo> equipos = new ArrayList<>();
        if (esCompetencia()) {
            Competencia c = (Competencia) competencia.getSelectedItem();
            if (c != null) {
                for (InscripcionCompetencia i : c.getInscripciones()) {
                    Equipo e = i.getEquipo();
                    if (e.isActivo() && (d == null || e.getDeporte().equals(d))) {
                        equipos.add(e);
                    }
                }
                Estilo.recargarCombo(externo, new ArrayList<Object>(c.getEquiposParticipantes()));
            } else {
                Estilo.recargarCombo(externo, new ArrayList<>());
            }
        } else {
            for (Equipo e : club().getEquiposActivos()) {
                if (d == null || e.getDeporte().equals(d)) {
                    equipos.add(e);
                }
            }
        }
        equipos.sort(Comparator.comparing(Equipo::getNombre, Collator.getInstance(Locale.forLanguageTag("es"))));
        Estilo.recargarCombo(local, equipos);
        Estilo.recargarCombo(visitante, equipos);
        if (visitante.getSelectedItem() == local.getSelectedItem()) {
            for (Equipo e : equipos) {
                if (e != local.getSelectedItem()) {
                    visitante.setSelectedItem(e);
                    break;
                }
            }
        }
        actualizando = false;
    }

    @Override
    public void refrescar() {
        actualizando = true;
        Estilo.recargarCombo(deporte, club().getDeportes());
        Estilo.recargarCombo(competencia, club().getCompetencias());
        Estilo.recargarCombo(filtroDeporte, Opcion.lista("Todos los deportes", club().getDeportes()));
        if (filtroDeporte.getSelectedIndex() < 0) {
            filtroDeporte.setSelectedIndex(0);
        }
        actualizando = false;
        recargarEquipos();
        cargarPartidos();
    }

    private void cargarPartidos() {
        DeporteConjunto d = Opcion.valorDe(filtroDeporte);
        List<Partido> lista;
        try {
            lista = d == null ? admin().consultarHistorialPartidos(club()) : admin().consultarPartidosPorDeporte(club(), d);
        } catch (Exception e) {
            lista = new ArrayList<>();
        }
        FiltroPartidos filtro = new FiltroPartidos().conTipo((TipoCompetencia) filtroTipo.getSelectedItem());
        List<Partido> filtrados = new ArrayList<>();
        for (Partido p : lista) {
            if (filtro.acepta(p)) {
                filtrados.add(p);
            }
        }
        filtrados.sort(Comparator.comparing(Partido::getFechaLocal).reversed());
        partidos.setDatos(filtrados);
    }

    private void guardarPartido() {
        ejecutar("Partido registrado.", () -> {
            Equipo l = (Equipo) Dialogos.requerido(local.getSelectedItem(), esCompetencia() ? "el equipo del club" : "el equipo local");
            int ml = Dialogos.entero(marcadorLocal.getText(), "Marcador L");
            int mv = Dialogos.entero(marcadorVisitante.getText(), "Marcador V");
            if (esCompetencia()) {
                Competencia c = (Competencia) Dialogos.requerido(competencia.getSelectedItem(), "una competencia");
                boolean clubEsLocal = LOCAL.equals(condicion.getSelectedItem());
                admin().registrarPartidoCompetencia(club(), c, l, nombreRival(c), institucion.getText().trim(), fecha.getFecha(),
                        clubEsLocal, escenario.getText().trim(), clubEsLocal ? ml : mv, clubEsLocal ? mv : ml);
            } else {
                Equipo v = (Equipo) Dialogos.requerido(visitante.getSelectedItem(), "el equipo visitante");
                admin().programarPartidoInterno(club(), l, v, fecha.getFecha(), ml, mv);
            }
            marcadorLocal.setText("");
            marcadorVisitante.setText("");
        });
    }

    private String nombreRival(Competencia c) {
        Object valor = externo.getEditor().getItem();
        if (valor instanceof EquipoExterno) {
            return ((EquipoExterno) valor).getNombre();
        }
        String texto = valor == null ? "" : valor.toString().trim();
        if (texto.isEmpty()) {
            throw new Excepciones.ClubException("Selecciona o escribe el equipo externo.");
        }
        for (EquipoExterno e : c.getEquiposParticipantes()) {
            if (e.toString().equalsIgnoreCase(texto)) {
                return e.getNombre();
            }
        }
        return texto;
    }

    private void verEstadisticas() {
        Partido p = partidos.getSeleccionado();
        if (p == null) {
            Dialogos.error(this, "Selecciona un partido del historial.");
            return;
        }
        TablaObjetos<EstadisticaPartido> detalle = new TablaObjetos<>(new String[]{"Jugador", "Equipo", "Estadísticas"},
                e -> new Object[]{e.getSocio().getLogin(), equipoDe(e), resumen(e)});
        detalle.setAnchoColumna(2, 360);
        detalle.setDatos(p.getEstadisticas());
        detalle.setPreferredSize(new Dimension(680, 260));
        String titulo = p.getNombreLocal() + " " + p.getMarcador() + " " + p.getNombreVisitante() + " · " + Estilo.fecha(p.getFechaLocal());
        JOptionPane.showMessageDialog(this, detalle.getCantidad() == 0 ? "Este partido aún no tiene estadísticas registradas." : detalle,
                titulo, JOptionPane.PLAIN_MESSAGE);
    }
}
