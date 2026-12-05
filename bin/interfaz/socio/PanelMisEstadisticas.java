package interfaz.socio;

import java.awt.Dimension;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.InscripcionIndividual;
import Partidos.EstadisticaPartido;
import Partidos.Partido;
import Partidos.ResultadoPartido;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Estilo;
import interfaz.componentes.Opcion;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.SelectorFecha;
import interfaz.componentes.TablaObjetos;
import interfaz.graficas.GraficaBarras;
import interfaz.graficas.GraficaLineas;
import interfaz.graficas.GraficaPastel;
import interfaz.graficas.PanelGrafica;
import interfaz.graficas.Paleta;
import reportes.DatosGrafica;
import reportes.FiltroPartidos;
import reportes.TipoCompetencia;

public class PanelMisEstadisticas extends PanelSeccion {

    private static final int ALTO_GRAFICA = 400;

    private boolean cargando;

    private final GraficaPastel pastel;
    private final PanelGrafica panelPastel;
    private final JComboBox<Opcion<Object>> comboVerPastel;
    private final JComboBox<TipoCompetencia> comboTipoPastel;
    private final JPanel filtroTipoPastel;
    private final SelectorFecha desdePastel;
    private final SelectorFecha hastaPastel;

    private final GraficaLineas lineas;
    private final JComboBox<DisciplinaIndividual> comboDisciplinaLineas;
    private final SelectorFecha desdeLineas;
    private final JSpinner semanasLineas;

    private final GraficaBarras barras;
    private final JComboBox<Equipo> comboEquipoBarras;
    private final JComboBox<String> comboEstadisticaBarras;
    private final JComboBox<TipoCompetencia> comboTipoBarras;
    private final SelectorFecha desdeBarras;
    private final SelectorFecha hastaBarras;

    private final TablaObjetos<Partido> tablaPartidos;

    public PanelMisEstadisticas(ContextoAplicacion ctx) {
        super(ctx, "Mis estadísticas", "Tu desempeño en equipos y disciplinas individuales");
        LocalDate hoy = ctx.hoy();
        LocalDate inicioTemporada = LocalDate.of(hoy.getYear(), 1, 1);
        LocalDate finTemporada = LocalDate.of(hoy.getYear(), 12, 31);

        pastel = new GraficaPastel(null);
        pastel.setColor(ResultadoPartido.VICTORIA.getPlural(), Paleta.VICTORIA);
        pastel.setColor(ResultadoPartido.DERROTA.getPlural(), Paleta.DERROTA);
        pastel.setColor(ResultadoPartido.EMPATE.getPlural(), Paleta.EMPATE);
        pastel.setEtiquetaTotal("partidos");
        panelPastel = new PanelGrafica("Mis resultados", pastel);
        comboVerPastel = combo(230);
        comboTipoPastel = new JComboBox<>(TipoCompetencia.values());
        comboTipoPastel.setFont(Estilo.NORMAL);
        desdePastel = new SelectorFecha(inicioTemporada);
        hastaPastel = new SelectorFecha(finTemporada);
        panelPastel.agregarFiltro("Ver:", comboVerPastel);
        filtroTipoPastel = panelPastel.agregarFiltro("Tipo:", comboTipoPastel);
        panelPastel.agregarFiltro("Desde:", desdePastel);
        panelPastel.agregarFiltro("Hasta:", hastaPastel);

        lineas = new GraficaLineas(null);
        PanelGrafica panelLineas = new PanelGrafica("Evolución de mi ranking ELO", lineas);
        comboDisciplinaLineas = combo(170);
        desdeLineas = new SelectorFecha(hoy.minusWeeks(12));
        semanasLineas = new JSpinner(new SpinnerNumberModel(13, 2, 40, 1));
        semanasLineas.setFont(Estilo.NORMAL);
        panelLineas.agregarFiltro("Disciplina:", comboDisciplinaLineas);
        panelLineas.agregarFiltro("Desde:", desdeLineas);
        panelLineas.agregarFiltro("Semanas:", semanasLineas);

        barras = new GraficaBarras(null);
        PanelGrafica panelBarras = new PanelGrafica("Comparación con mi equipo", barras);
        comboEquipoBarras = combo(160);
        comboEstadisticaBarras = combo(170);
        comboTipoBarras = new JComboBox<>(TipoCompetencia.values());
        comboTipoBarras.setFont(Estilo.NORMAL);
        desdeBarras = new SelectorFecha(inicioTemporada);
        hastaBarras = new SelectorFecha(finTemporada);
        panelBarras.agregarFiltro("Equipo:", comboEquipoBarras);
        panelBarras.agregarFiltro("Estadística:", comboEstadisticaBarras);
        panelBarras.agregarFiltro("Tipo:", comboTipoBarras);
        panelBarras.agregarFiltro("Desde:", desdeBarras);
        panelBarras.agregarFiltro("Hasta:", hastaBarras);

        tablaPartidos = new TablaObjetos<>(new String[]{"Fecha", "Partido", "Marcador", "Mi equipo", "Resultado", "Mis estadísticas"},
                p -> {
                    Equipo mio = miEquipoEn(p);
                    return new Object[]{Estilo.fecha(p.getFechaLocal()), p.getNombreLocal() + " vs " + p.getNombreVisitante(),
                            p.getMarcador(), mio == null ? "" : mio.getNombre(),
                            mio == null ? "" : UtilSocio.resultado(p.resultadoPara(mio)), describir(p.getEstadistica(socio()))};
                });
        tablaPartidos.setAnchoColumna(1, 200);
        tablaPartidos.setAnchoColumna(5, 260);
        PanelTarjeta tarjetaTabla = new PanelTarjeta("Mis estadísticas por partido", tablaPartidos);

        UtilSocio.PanelDesplazable contenido = new UtilSocio.PanelDesplazable(null);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        agregar(contenido, panelPastel, ALTO_GRAFICA);
        agregar(contenido, panelLineas, ALTO_GRAFICA);
        agregar(contenido, panelBarras, ALTO_GRAFICA);
        agregar(contenido, tarjetaTabla, 320);
        setContenidoDesplazable(contenido);

        comboVerPastel.addActionListener(e -> actualizarPastel());
        comboTipoPastel.addActionListener(e -> actualizarPastel());
        desdePastel.addChangeListener(e -> actualizarPastel());
        hastaPastel.addChangeListener(e -> actualizarPastel());
        comboDisciplinaLineas.addActionListener(e -> actualizarLineas());
        desdeLineas.addChangeListener(e -> actualizarLineas());
        semanasLineas.addChangeListener(e -> actualizarLineas());
        comboEquipoBarras.addActionListener(e -> {
            recargarEstadisticas();
            actualizarBarras();
        });
        comboEstadisticaBarras.addActionListener(e -> actualizarBarras());
        comboTipoBarras.addActionListener(e -> actualizarBarras());
        desdeBarras.addChangeListener(e -> actualizarBarras());
        hastaBarras.addChangeListener(e -> actualizarBarras());
    }

    private static void agregar(JPanel contenedor, JComponent tarjeta, int alto) {
        if (contenedor.getComponentCount() > 0) {
            contenedor.add(javax.swing.Box.createVerticalStrut(16));
        }
        tarjeta.setPreferredSize(new Dimension(400, alto));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        tarjeta.setAlignmentX(LEFT_ALIGNMENT);
        contenedor.add(tarjeta);
    }

    private static <T> JComboBox<T> combo(int ancho) {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(Estilo.NORMAL);
        c.setPreferredSize(new Dimension(ancho, c.getPreferredSize().height));
        return c;
    }

    private Socio socio() {
        return (Socio) usuario();
    }

    private Equipo miEquipoEn(Partido p) {
        for (Equipo e : p.getEquiposParticipantes()) {
            if (e.tieneJugador(socio())) {
                return e;
            }
        }
        return p.getEquiposParticipantes().size() == 1 ? p.getEquiposParticipantes().get(0) : null;
    }

    private static String describir(EstadisticaPartido e) {
        if (e == null) {
            return "Sin registro";
        }
        List<String> partes = new ArrayList<>();
        for (String nombre : e.getNombresEstadisticas()) {
            int valor = e.getValor(nombre);
            if (valor != 0) {
                partes.add(nombre + ": " + valor);
            }
        }
        return partes.isEmpty() ? "Sin aportes registrados" : String.join(" · ", partes);
    }

    @Override
    public void refrescar() {
        cargando = true;
        Socio s = socio();
        List<Opcion<Object>> opciones = new ArrayList<>();
        for (Equipo e : s.getEquipos()) {
            opciones.add(new Opcion<>("Equipo · " + e.getNombre(), e));
        }
        List<DisciplinaIndividual> disciplinas = new ArrayList<>();
        for (InscripcionIndividual i : s.getInscripciones()) {
            disciplinas.add(i.getDisciplina());
            opciones.add(new Opcion<>("Disciplina · " + i.getDisciplina().getNombre(), i.getDisciplina()));
        }
        Estilo.recargarCombo(comboVerPastel, opciones);
        if (comboVerPastel.getSelectedIndex() < 0 && comboVerPastel.getItemCount() > 0) {
            comboVerPastel.setSelectedIndex(0);
        }
        Estilo.recargarCombo(comboDisciplinaLineas, disciplinas);
        Estilo.recargarCombo(comboEquipoBarras, s.getEquipos());
        recargarEstadisticas();
        List<Partido> jugados = new ArrayList<>();
        for (Partido p : club().getPartidos()) {
            if (p.getParticipantes().contains(s)) {
                jugados.add(p);
            }
        }
        jugados.sort(Comparator.comparing(Partido::getFechaLocal).reversed());
        tablaPartidos.setDatos(jugados);
        setSubtitulo(s.getEquipos().size() + " equipo(s) · " + disciplinas.size() + " disciplina(s) individual(es) · "
                + jugados.size() + " partido(s) disputado(s)");
        cargando = false;
        actualizarPastel();
        actualizarLineas();
        actualizarBarras();
    }

    private void recargarEstadisticas() {
        boolean previo = cargando;
        cargando = true;
        Estilo.recargarCombo(comboEstadisticaBarras, ctx.getReportes().estadisticasDisponibles((Equipo) comboEquipoBarras.getSelectedItem()));
        if (comboEstadisticaBarras.getSelectedIndex() < 0 && comboEstadisticaBarras.getItemCount() > 0) {
            comboEstadisticaBarras.setSelectedIndex(0);
        }
        cargando = previo;
    }

    private void actualizarPastel() {
        if (cargando) {
            return;
        }
        Object seleccion = Opcion.valorDe(comboVerPastel);
        LocalDate desde = desdePastel.getFecha();
        LocalDate hasta = hastaPastel.getFecha();
        filtroTipoPastel.setVisible(!(seleccion instanceof DisciplinaIndividual));
        pastel.setMensajeVacio("No tienes partidos con resultado en ese periodo.");
        if (seleccion instanceof Equipo) {
            Equipo equipo = (Equipo) seleccion;
            FiltroPartidos filtro = new FiltroPartidos().conTipo((TipoCompetencia) comboTipoPastel.getSelectedItem()).entre(desde, hasta);
            Map<ResultadoPartido, Double> conteo = new LinkedHashMap<>();
            for (ResultadoPartido r : ResultadoPartido.values()) {
                conteo.put(r, 0.0);
            }
            for (Partido p : club().getPartidosDe(equipo)) {
                if (filtro.acepta(p) && p.getParticipantes().contains(socio())) {
                    ResultadoPartido r = p.resultadoPara(equipo);
                    if (r != null) {
                        conteo.put(r, conteo.get(r) + 1);
                    }
                }
            }
            List<String> categorias = new ArrayList<>();
            List<Double> valores = new ArrayList<>();
            for (Map.Entry<ResultadoPartido, Double> e : conteo.entrySet()) {
                categorias.add(e.getKey().getPlural());
                valores.add(e.getValue());
            }
            DatosGrafica datos = new DatosGrafica(categorias);
            datos.agregarSerie("Partidos", valores);
            pastel.setSubtitulo("Partidos de " + equipo.getNombre() + " en los que participaste · " + comboTipoPastel.getSelectedItem()
                    + " · " + Estilo.fecha(desde) + " a " + Estilo.fecha(hasta));
            pastel.setDatos(datos);
        } else if (seleccion instanceof DisciplinaIndividual) {
            DisciplinaIndividual d = (DisciplinaIndividual) seleccion;
            pastel.setSubtitulo("Tus partidos de práctica de " + d.getNombre() + " · " + Estilo.fecha(desde) + " a " + Estilo.fecha(hasta));
            pastel.setDatos(ctx.getReportes().resultadosJugadorIndividual(socio(), d, desde, hasta));
        } else {
            pastel.setSubtitulo("Únete a un equipo o inscríbete en una disciplina para ver tus resultados");
            pastel.setDatos(null);
        }
        panelPastel.revalidate();
    }

    private void actualizarLineas() {
        if (cargando) {
            return;
        }
        DisciplinaIndividual d = (DisciplinaIndividual) comboDisciplinaLineas.getSelectedItem();
        lineas.limpiarColores();
        lineas.setColor(socio().getLogin(), Paleta.serie(0));
        lineas.setRangoY(null, null);
        lineas.setEnteros(true);
        lineas.setFormatos(Estilo::numero, Estilo::numero);
        lineas.setTitulosEjes("Semana (lunes)", "Puntaje ELO");
        lineas.setMensajeVacio(d == null ? "Inscríbete en una disciplina individual para ver tu ranking."
                : "No tienes ranking registrado en ese periodo.");
        if (d == null) {
            lineas.setSubtitulo("Sin disciplinas individuales");
            lineas.setDatos(null);
            return;
        }
        InscripcionIndividual ins = socio().getInscripcion(d);
        lineas.setSubtitulo("Tu puntaje ELO al cierre de cada semana en " + d.getNombre() + (ins == null ? "" : " · nivel " + ins.getNivel().toLowerCase()));
        lineas.setDatos(ctx.getReportes().evolucionRanking(Collections.singletonList(socio()), d, desdeLineas.getFecha(),
                (Integer) semanasLineas.getValue()));
    }

    private void actualizarBarras() {
        if (cargando) {
            return;
        }
        Equipo equipo = (Equipo) comboEquipoBarras.getSelectedItem();
        String estadistica = (String) comboEstadisticaBarras.getSelectedItem();
        barras.setEnteros(true);
        barras.setFormatos(Estilo::numero, Estilo::numero);
        barras.setTitulosEjes(null, estadistica == null ? null : estadistica + " acumulados");
        if (equipo == null || estadistica == null) {
            barras.setSubtitulo("Únete a un equipo para compararte con tus compañeros");
            barras.setMensajeVacio("No perteneces a ningún equipo.");
            barras.setDatos(null);
            return;
        }
        FiltroPartidos filtro = new FiltroPartidos().conTipo((TipoCompetencia) comboTipoBarras.getSelectedItem())
                .entre(desdeBarras.getFecha(), hastaBarras.getFecha());
        DatosGrafica datos = ctx.getReportes().estadisticaPorJugador(equipo, estadistica, filtro);
        int posicion = datos.getCategorias().indexOf(socio().getLogin());
        String miValor = posicion < 0 ? "" : " · tú: " + Estilo.numero(datos.getValor(estadistica, posicion))
                + " (puesto " + (posicion + 1) + " de " + datos.getCategorias().size() + ")";
        barras.setSubtitulo(estadistica + " por jugador de " + equipo.getNombre() + miValor);
        barras.setMensajeVacio("Ningún jugador registra esta estadística con los filtros seleccionados.");
        barras.setDatos(datos);
    }
}
