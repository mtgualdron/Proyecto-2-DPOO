package interfaz.admin;

import java.awt.Dimension;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;

import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Estilo;
import interfaz.componentes.Opcion;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.SelectorFecha;
import interfaz.graficas.Grafica;
import interfaz.graficas.GraficaBarras;
import interfaz.graficas.GraficaDispersion;
import interfaz.graficas.GraficaLineas;
import interfaz.graficas.GraficaPastel;
import interfaz.graficas.PanelGrafica;
import interfaz.graficas.Paleta;
import reportes.DatosGrafica;
import reportes.PuntoDispersion;
import reportes.ReportesClub;

public class PanelDashboard extends PanelSeccion {

    private static final String[] MODOS_PASTEL = {"Equipo", "Jugador de disciplina individual"};
    private static final String[] MODOS_BARRAS = {"Estadística por jugador", "Ingresos por rubro (5 días)"};
    private static final String[] MODOS_LINEAS = {"Ranking ELO de jugadores", "Asistencia semanal de un equipo"};

    private boolean cargando;

    private final GraficaPastel pastel;
    private final PanelGrafica panelPastel;
    private final JComboBox<String> modoPastel;
    private final JComboBox<Equipo> equipoPastel;
    private final ControlesPartidos filtrosPastel;
    private final JComboBox<DisciplinaIndividual> disciplinaPastel;
    private final JComboBox<Socio> jugadorPastel;
    private final List<JPanel> grupoEquipoPastel;
    private final List<JPanel> grupoJugadorPastel;

    private final GraficaBarras barras;
    private final PanelGrafica panelBarras;
    private final JComboBox<String> modoBarras;
    private final JComboBox<Equipo> equipoBarras;
    private final JComboBox<String> estadisticaBarras;
    private final ControlesPartidos filtrosBarras;
    private final SelectorFecha inicioIngresos;
    private final List<JPanel> grupoEstadistica;
    private final List<JPanel> grupoIngresos;

    private final GraficaLineas lineas;
    private final PanelGrafica panelLineas;
    private final JComboBox<String> modoLineas;
    private final JComboBox<DisciplinaIndividual> disciplinaLineas;
    private final JComboBox<Opcion<Socio>> jugadorLineas;
    private final JComboBox<Equipo> equipoLineas;
    private final SelectorFecha desdeLineas;
    private final JSpinner semanasLineas;
    private final List<JPanel> grupoRanking;
    private final List<JPanel> grupoAsistencia;

    private final GraficaDispersion dispersion;
    private final JComboBox<Equipo> equipoDispersion;
    private final JComboBox<String> estadisticaDispersion;
    private final ControlesPartidos filtrosDispersion;

    public PanelDashboard(ContextoAplicacion ctx) {
        super(ctx, "Dashboard", "Visualizaciones dinámicas de los datos deportivos y financieros del club");
        LocalDate hoy = ctx.hoy();
        LocalDate inicioTemporada = LocalDate.of(hoy.getYear(), 1, 1);
        LocalDate finTemporada = LocalDate.of(hoy.getYear(), 12, 31);

        pastel = new GraficaPastel(null);
        pastel.setColor("Victorias", Paleta.VICTORIA);
        pastel.setColor("Derrotas", Paleta.DERROTA);
        pastel.setColor("Empates", Paleta.EMPATE);
        pastel.setEtiquetaTotal("partidos");
        panelPastel = new PanelGrafica("Distribución de resultados", pastel);
        modoPastel = combo(MODOS_PASTEL, 230);
        equipoPastel = combo(160);
        filtrosPastel = new ControlesPartidos(inicioTemporada, finTemporada);
        disciplinaPastel = combo(150);
        jugadorPastel = combo(140);
        grupoEquipoPastel = new ArrayList<>();
        grupoJugadorPastel = new ArrayList<>();
        panelPastel.agregarFiltro("Ver:", modoPastel);
        grupoEquipoPastel.add(panelPastel.agregarFiltro("Equipo:", equipoPastel));
        filtrosPastel.agregarTipo(panelPastel, grupoEquipoPastel);
        grupoJugadorPastel.add(panelPastel.agregarFiltro("Disciplina:", disciplinaPastel));
        grupoJugadorPastel.add(panelPastel.agregarFiltro("Jugador:", jugadorPastel));
        filtrosPastel.agregarFechas(panelPastel);

        barras = new GraficaBarras(null);
        panelBarras = new PanelGrafica("Comparación por barras", barras);
        modoBarras = combo(MODOS_BARRAS, 220);
        equipoBarras = combo(160);
        estadisticaBarras = combo(170);
        filtrosBarras = new ControlesPartidos(inicioTemporada, finTemporada);
        inicioIngresos = new SelectorFecha(hoy.minusDays(ReportesClub.DIAS_INGRESOS));
        grupoEstadistica = new ArrayList<>();
        grupoIngresos = new ArrayList<>();
        panelBarras.agregarFiltro("Ver:", modoBarras);
        grupoEstadistica.add(panelBarras.agregarFiltro("Equipo:", equipoBarras));
        grupoEstadistica.add(panelBarras.agregarFiltro("Estadística:", estadisticaBarras));
        filtrosBarras.agregarTipo(panelBarras, grupoEstadistica);
        filtrosBarras.agregarFechas(panelBarras, grupoEstadistica);
        grupoIngresos.add(panelBarras.agregarFiltro("Primer día:", inicioIngresos));

        lineas = new GraficaLineas(null);
        panelLineas = new PanelGrafica("Evolución semanal", lineas);
        modoLineas = combo(MODOS_LINEAS, 240);
        disciplinaLineas = combo(150);
        jugadorLineas = combo(170);
        equipoLineas = combo(160);
        desdeLineas = new SelectorFecha(hoy.minusWeeks(12));
        semanasLineas = new JSpinner(new SpinnerNumberModel(13, 2, 40, 1));
        semanasLineas.setFont(Estilo.NORMAL);
        grupoRanking = new ArrayList<>();
        grupoAsistencia = new ArrayList<>();
        panelLineas.agregarFiltro("Ver:", modoLineas);
        grupoRanking.add(panelLineas.agregarFiltro("Disciplina:", disciplinaLineas));
        grupoRanking.add(panelLineas.agregarFiltro("Jugador:", jugadorLineas));
        grupoAsistencia.add(panelLineas.agregarFiltro("Equipo:", equipoLineas));
        panelLineas.agregarFiltro("Desde:", desdeLineas);
        panelLineas.agregarFiltro("Semanas:", semanasLineas);

        dispersion = new GraficaDispersion(null);
        PanelGrafica panelDispersion = new PanelGrafica("Asistencia a entrenamientos vs. rendimiento en partidos", dispersion);
        equipoDispersion = combo(160);
        estadisticaDispersion = combo(170);
        filtrosDispersion = new ControlesPartidos(inicioTemporada, finTemporada);
        panelDispersion.agregarFiltro("Equipo:", equipoDispersion);
        panelDispersion.agregarFiltro("Estadística:", estadisticaDispersion);
        filtrosDispersion.agregarTipo(panelDispersion, new ArrayList<>());
        filtrosDispersion.agregarFechas(panelDispersion);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilo.NEGRITA);
        pestanas.addTab("Resultados (pastel)", envolver(panelPastel));
        pestanas.addTab("Desempeño e ingresos (barras)", envolver(panelBarras));
        pestanas.addTab("Evolución (líneas)", envolver(panelLineas));
        pestanas.addTab("Asistencia vs. rendimiento", envolver(panelDispersion));
        setContenido(pestanas);

        conectarEventos();
    }

    private void conectarEventos() {
        modoPastel.addActionListener(e -> actualizarPastel());
        equipoPastel.addActionListener(e -> actualizarPastel());
        filtrosPastel.alCambiar(this::actualizarPastel);
        disciplinaPastel.addActionListener(e -> {
            recargarJugadoresPastel();
            actualizarPastel();
        });
        jugadorPastel.addActionListener(e -> actualizarPastel());

        modoBarras.addActionListener(e -> actualizarBarras());
        equipoBarras.addActionListener(e -> {
            recargarEstadisticas(equipoBarras, estadisticaBarras);
            actualizarBarras();
        });
        estadisticaBarras.addActionListener(e -> actualizarBarras());
        filtrosBarras.alCambiar(this::actualizarBarras);
        inicioIngresos.addChangeListener(e -> actualizarBarras());

        modoLineas.addActionListener(e -> actualizarLineas());
        disciplinaLineas.addActionListener(e -> {
            recargarJugadoresLineas();
            actualizarLineas();
        });
        jugadorLineas.addActionListener(e -> actualizarLineas());
        equipoLineas.addActionListener(e -> actualizarLineas());
        desdeLineas.addChangeListener(e -> actualizarLineas());
        semanasLineas.addChangeListener(e -> actualizarLineas());

        equipoDispersion.addActionListener(e -> {
            recargarEstadisticas(equipoDispersion, estadisticaDispersion);
            actualizarDispersion();
        });
        estadisticaDispersion.addActionListener(e -> actualizarDispersion());
        filtrosDispersion.alCambiar(this::actualizarDispersion);
    }

    @Override
    public void refrescar() {
        cargando = true;
        List<Equipo> equipos = club().getEquiposActivos();
        List<DisciplinaIndividual> disciplinas = new ArrayList<>(club().getDisciplinas());
        Estilo.recargarCombo(equipoPastel, equipos);
        Estilo.recargarCombo(equipoBarras, equipos);
        Estilo.recargarCombo(equipoLineas, equipos);
        Estilo.recargarCombo(equipoDispersion, equipos);
        Estilo.recargarCombo(disciplinaPastel, disciplinas);
        Estilo.recargarCombo(disciplinaLineas, disciplinas);
        filtrosPastel.recargar(club().getCompetencias());
        filtrosBarras.recargar(club().getCompetencias());
        filtrosDispersion.recargar(club().getCompetencias());
        recargarJugadoresPastel();
        recargarJugadoresLineas();
        recargarEstadisticas(equipoBarras, estadisticaBarras);
        recargarEstadisticas(equipoDispersion, estadisticaDispersion);
        cargando = false;
        actualizarPastel();
        actualizarBarras();
        actualizarLineas();
        actualizarDispersion();
    }

    private ReportesClub reportes() {
        return ctx.getReportes();
    }

    private void recargarJugadoresPastel() {
        boolean previo = cargando;
        cargando = true;
        DisciplinaIndividual d = (DisciplinaIndividual) disciplinaPastel.getSelectedItem();
        Estilo.recargarCombo(jugadorPastel, reportes().inscritosEn(d));
        cargando = previo;
    }

    private void recargarJugadoresLineas() {
        boolean previo = cargando;
        cargando = true;
        DisciplinaIndividual d = (DisciplinaIndividual) disciplinaLineas.getSelectedItem();
        Estilo.recargarCombo(jugadorLineas, Opcion.lista("Todos los inscritos", reportes().inscritosEn(d)));
        if (jugadorLineas.getSelectedIndex() < 0 && jugadorLineas.getItemCount() > 0) {
            jugadorLineas.setSelectedIndex(0);
        }
        cargando = previo;
    }

    private void recargarEstadisticas(JComboBox<Equipo> equipo, JComboBox<String> estadistica) {
        boolean previo = cargando;
        cargando = true;
        Estilo.recargarCombo(estadistica, reportes().estadisticasDisponibles((Equipo) equipo.getSelectedItem()));
        if (estadistica.getSelectedIndex() < 0 && estadistica.getItemCount() > 0) {
            estadistica.setSelectedIndex(0);
        }
        cargando = previo;
    }

    private void actualizarPastel() {
        if (cargando) {
            return;
        }
        boolean porEquipo = modoPastel.getSelectedIndex() == 0;
        mostrar(grupoEquipoPastel, porEquipo);
        mostrar(grupoJugadorPastel, !porEquipo);
        DatosGrafica datos;
        if (porEquipo) {
            Equipo equipo = (Equipo) equipoPastel.getSelectedItem();
            datos = reportes().resultadosEquipo(equipo, filtrosPastel.filtro());
            pastel.setSubtitulo(equipo == null ? "Selecciona un equipo"
                    : equipo.getNombre() + " (" + equipo.getDeporte() + ") · " + filtrosPastel.descripcion());
        } else {
            DisciplinaIndividual disciplina = (DisciplinaIndividual) disciplinaPastel.getSelectedItem();
            Socio jugador = (Socio) jugadorPastel.getSelectedItem();
            datos = reportes().resultadosJugadorIndividual(jugador, disciplina, filtrosPastel.getDesde(), filtrosPastel.getHasta());
            pastel.setSubtitulo(jugador == null ? "Selecciona un jugador inscrito"
                    : jugador.getLogin() + " en " + disciplina + " · partidos de práctica entre " + Estilo.fecha(filtrosPastel.getDesde())
                    + " y " + Estilo.fecha(filtrosPastel.getHasta()));
        }
        pastel.setDatos(datos);
        panelPastel.revalidate();
    }

    private void actualizarBarras() {
        if (cargando) {
            return;
        }
        boolean porEstadistica = modoBarras.getSelectedIndex() == 0;
        mostrar(grupoEstadistica, porEstadistica);
        mostrar(grupoIngresos, !porEstadistica);
        if (porEstadistica) {
            Equipo equipo = (Equipo) equipoBarras.getSelectedItem();
            String estadistica = (String) estadisticaBarras.getSelectedItem();
            barras.setEnteros(true);
            barras.setFormatos(Estilo::numero, Estilo::numero);
            barras.setTitulosEjes(null, estadistica == null ? null : estadistica + " acumulados");
            barras.setSubtitulo(equipo == null ? "Selecciona un equipo"
                    : estadistica + " por jugador de " + equipo.getNombre() + " · " + filtrosBarras.descripcion());
            barras.setMensajeVacio("Ningún jugador registra esta estadística con los filtros seleccionados.");
            barras.setDatos(reportes().estadisticaPorJugador(equipo, estadistica, filtrosBarras.filtro()));
        } else {
            LocalDate inicio = inicioIngresos.getFecha();
            LocalDate fin = inicio.plusDays(ReportesClub.DIAS_INGRESOS - 1);
            DatosGrafica datos = reportes().ingresosPorRubro(inicio);
            double total = 0;
            for (String serie : datos.getNombresSeries()) {
                total += datos.getTotal(serie);
            }
            barras.setEnteros(false);
            barras.setFormatos(Grafica::monedaCompacta, Estilo::moneda);
            barras.setTitulosEjes(null, "Ingreso neto");
            barras.setSubtitulo("Ingreso neto sin IVA, impuesto al consumo ni propinas · " + Estilo.fecha(inicio) + " a "
                    + Estilo.fecha(fin) + " · total " + Estilo.moneda(total));
            barras.setMensajeVacio("No hubo ventas ni mensualidades en esos 5 días.");
            barras.setDatos(datos);
        }
        panelBarras.revalidate();
    }

    private void actualizarLineas() {
        if (cargando) {
            return;
        }
        boolean ranking = modoLineas.getSelectedIndex() == 0;
        mostrar(grupoRanking, ranking);
        mostrar(grupoAsistencia, !ranking);
        LocalDate desde = desdeLineas.getFecha();
        int semanas = (Integer) semanasLineas.getValue();
        lineas.limpiarColores();
        if (ranking) {
            DisciplinaIndividual disciplina = (DisciplinaIndividual) disciplinaLineas.getSelectedItem();
            List<Socio> inscritos = reportes().inscritosEn(disciplina);
            for (int i = 0; i < inscritos.size(); i++) {
                lineas.setColor(inscritos.get(i).getLogin(), Paleta.serie(i));
            }
            Socio jugador = Opcion.valorDe(jugadorLineas);
            List<Socio> seleccion = jugador == null ? inscritos : Collections.singletonList(jugador);
            lineas.setRangoY(null, null);
            lineas.setEnteros(true);
            lineas.setFormatos(Estilo::numero, Estilo::numero);
            lineas.setTitulosEjes("Semana (lunes)", "Puntaje ELO");
            lineas.setSubtitulo(disciplina == null ? "Selecciona una disciplina"
                    : "Puntaje ELO al cierre de cada semana en " + disciplina
                    + (jugador == null && inscritos.size() > Paleta.maximoSeries() ? " · más de 8 jugadores: filtra por jugador para distinguirlos" : ""));
            lineas.setMensajeVacio("Los jugadores seleccionados no tienen ranking en ese periodo.");
            lineas.setDatos(reportes().evolucionRanking(seleccion, disciplina, desde, semanas));
        } else {
            Equipo equipo = (Equipo) equipoLineas.getSelectedItem();
            DatosGrafica datos = reportes().asistenciaSemanal(equipo, desde, semanas);
            double suma = 0;
            int conDatos = 0;
            for (Double v : datos.getSerie(ReportesClub.SERIE_ASISTENCIA)) {
                if (!v.isNaN()) {
                    suma += v;
                    conDatos++;
                }
            }
            lineas.setColor(ReportesClub.SERIE_ASISTENCIA, Paleta.serie(0));
            lineas.setRangoY(0.0, 100.0);
            lineas.setEnteros(false);
            lineas.setFormatos(Grafica::porcentaje, v -> Grafica.porcentaje(Math.round(v * 10) / 10.0));
            lineas.setTitulosEjes("Semana (lunes)", "Asistencia");
            lineas.setSubtitulo(equipo == null ? "Selecciona un equipo"
                    : "Porcentaje de convocados de " + equipo.getNombre() + " que asistieron"
                    + (conDatos == 0 ? "" : " · promedio " + Grafica.porcentaje(Math.round(suma / conDatos * 10) / 10.0)));
            lineas.setMensajeVacio("No hay sesiones con asistencia registrada en esas semanas.");
            lineas.setDatos(datos);
        }
        panelLineas.revalidate();
    }

    private void actualizarDispersion() {
        if (cargando) {
            return;
        }
        Equipo equipo = (Equipo) equipoDispersion.getSelectedItem();
        String estadistica = (String) estadisticaDispersion.getSelectedItem();
        List<PuntoDispersion> puntos = reportes().asistenciaVsRendimiento(equipo, estadistica, filtrosDispersion.filtro());
        double r = reportes().coeficienteCorrelacion(puntos);
        dispersion.setTitulosEjes("Asistencia a entrenamientos", estadistica == null ? "Rendimiento" : estadistica + " por partido");
        dispersion.setFormatos(Grafica::porcentaje, v -> Estilo.numero(Math.round(v * 100) / 100.0));
        dispersion.setSubtitulo(equipo == null ? "Selecciona un equipo"
                : "Cada punto es un jugador de " + equipo.getNombre() + " (tamaño = partidos jugados) · " + interpretar(r));
        dispersion.setMensajeVacio("No hay jugadores con asistencia y partidos registrados en ese periodo.");
        dispersion.setPuntos(puntos);
        dispersion.ajustarRangoX(0, 100, 10);
    }

    static String interpretar(double r) {
        if (Double.isNaN(r)) {
            return "se necesitan al menos 2 jugadores con datos distintos para medir la relación";
        }
        double abs = Math.abs(r);
        String fuerza = abs < 0.1 ? "sin relación apreciable" : abs < 0.3 ? "relación débil" : abs < 0.6 ? "relación moderada" : "relación fuerte";
        String sentido = abs < 0.1 ? "" : r > 0 ? " positiva" : " negativa";
        return "r = " + Estilo.numero(Math.round(r * 100) / 100.0) + ": " + fuerza + sentido;
    }

    private static void mostrar(List<JPanel> grupo, boolean visible) {
        for (JPanel p : grupo) {
            p.setVisible(visible);
        }
    }

    private static <T> JComboBox<T> combo(int ancho) {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(Estilo.NORMAL);
        c.setPreferredSize(new Dimension(ancho, c.getPreferredSize().height));
        return c;
    }

    private static JComboBox<String> combo(String[] valores, int ancho) {
        JComboBox<String> c = new JComboBox<>(valores);
        c.setFont(Estilo.NORMAL);
        c.setPreferredSize(new Dimension(ancho, c.getPreferredSize().height));
        return c;
    }

    private static JComponent envolver(JComponent contenido) {
        JPanel panel = new JPanel(new java.awt.BorderLayout());
        panel.setBackground(Estilo.FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        panel.add(contenido);
        return panel;
    }
}
