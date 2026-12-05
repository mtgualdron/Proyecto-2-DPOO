package interfaz.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JPanel;

import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.InscripcionIndividual;
import DeporteIndividual.PartidoPractica;
import DeporteIndividual.PuntajeRanking;
import Partidos.EstadisticaPartido;
import Partidos.Partido;
import Partidos.ResultadoPartido;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Estilo;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.SelectorFecha;
import interfaz.componentes.TablaObjetos;
import reportes.FiltroPartidos;
import reportes.TipoCompetencia;

public class PanelEstadisticas extends PanelAdmin {

    private final JComboBox<Equipo> equipo;
    private final JComboBox<TipoCompetencia> tipo;
    private final SelectorFecha desde;
    private final SelectorFecha hasta;
    private final JPanel contenedorEquipo;
    private final PanelTarjeta tarjetaEquipo;
    private final JComboBox<DisciplinaIndividual> disciplina;
    private final TablaObjetos<FilaRanking> ranking;
    private boolean cargando;

    public PanelEstadisticas(ContextoAplicacion ctx) {
        super(ctx, "Estadísticas", "Desempeño acumulado por equipo y rankings ELO de las disciplinas individuales");
        equipo = Estilo.combo(new ArrayList<Equipo>());
        tipo = Estilo.combo(List.of(TipoCompetencia.values()));
        desde = new SelectorFecha(java.time.LocalDate.of(ctx.hoy().getYear(), 1, 1));
        hasta = new SelectorFecha(java.time.LocalDate.of(ctx.hoy().getYear(), 12, 31));
        equipo.addActionListener(e -> cargarEquipo());
        tipo.addActionListener(e -> cargarEquipo());
        desde.addChangeListener(e -> cargarEquipo());
        hasta.addChangeListener(e -> cargarEquipo());

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(Estilo.etiqueta("Equipo:"));
        filtros.add(equipo);
        filtros.add(Estilo.etiqueta("Tipo:"));
        filtros.add(tipo);
        filtros.add(Estilo.etiqueta("Desde:"));
        filtros.add(desde);
        filtros.add(Estilo.etiqueta("Hasta:"));
        filtros.add(hasta);
        contenedorEquipo = new JPanel(new BorderLayout());
        contenedorEquipo.setOpaque(false);
        JPanel cuerpoEquipo = new JPanel(new BorderLayout(0, 8));
        cuerpoEquipo.setOpaque(false);
        cuerpoEquipo.add(filtros, BorderLayout.NORTH);
        cuerpoEquipo.add(contenedorEquipo, BorderLayout.CENTER);
        tarjetaEquipo = new PanelTarjeta("Estadísticas por equipo", cuerpoEquipo);

        disciplina = Estilo.combo(new ArrayList<DisciplinaIndividual>());
        disciplina.addActionListener(e -> cargarRanking());
        ranking = new TablaObjetos<>(new String[]{"Posición", "Jugador", "Nivel", "ELO actual", "ELO inicial", "Prácticas", "Victorias", "Derrotas"},
                f -> new Object[]{f.posicion, f.ranking.getSocio().getLogin(), f.nivel, f.ranking.getElo(), f.ranking.getEloInicial(),
                        f.jugadas, f.victorias, f.jugadas - f.victorias});
        JPanel filtroDisciplina = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtroDisciplina.setOpaque(false);
        filtroDisciplina.add(Estilo.etiqueta("Disciplina:"));
        filtroDisciplina.add(disciplina);
        JPanel cuerpoRanking = new JPanel(new BorderLayout(0, 8));
        cuerpoRanking.setOpaque(false);
        cuerpoRanking.add(filtroDisciplina, BorderLayout.NORTH);
        cuerpoRanking.add(ranking, BorderLayout.CENTER);

        JPanel contenido = new JPanel(new GridLayout(2, 1, 0, 16));
        contenido.setOpaque(false);
        contenido.add(tarjetaEquipo);
        contenido.add(new PanelTarjeta("Ranking de disciplinas individuales", cuerpoRanking));
        setContenido(contenido);
    }

    @Override
    public void refrescar() {
        cargando = true;
        Estilo.recargarCombo(equipo, club().getEquiposActivos());
        Estilo.recargarCombo(disciplina, club().getDisciplinas());
        cargando = false;
        cargarEquipo();
        cargarRanking();
    }

    private void cargarEquipo() {
        if (cargando) {
            return;
        }
        Equipo e = (Equipo) equipo.getSelectedItem();
        contenedorEquipo.removeAll();
        if (e == null) {
            contenedorEquipo.revalidate();
            return;
        }
        FiltroPartidos filtro = new FiltroPartidos().conTipo((TipoCompetencia) tipo.getSelectedItem()).entre(desde.getFecha(), hasta.getFecha());
        List<String> nombres = EstadisticaPartido.nombresPara(e.getDeporte());
        String[] columnas = new String[nombres.size() + 3];
        columnas[0] = "Jugador";
        columnas[1] = "Partidos";
        for (int i = 0; i < nombres.size(); i++) {
            columnas[i + 2] = nombres.get(i);
        }
        columnas[columnas.length - 1] = "Estado";
        List<Partido> partidos = new ArrayList<>();
        int v = 0;
        int em = 0;
        int d = 0;
        for (Partido p : club().getPartidosDe(e)) {
            if (filtro.acepta(p)) {
                partidos.add(p);
                ResultadoPartido r = p.resultadoPara(e);
                if (r == ResultadoPartido.VICTORIA) {
                    v++;
                } else if (r == ResultadoPartido.EMPATE) {
                    em++;
                } else {
                    d++;
                }
            }
        }
        TablaObjetos<Socio> tabla = new TablaObjetos<>(columnas, s -> {
            Object[] fila = new Object[columnas.length];
            fila[0] = s.getLogin();
            int jugados = 0;
            int[] totales = new int[nombres.size()];
            for (Partido p : partidos) {
                if (p.getParticipantes().contains(s)) {
                    jugados++;
                }
                EstadisticaPartido est = p.getEstadistica(s);
                if (est != null) {
                    for (int i = 0; i < nombres.size(); i++) {
                        totales[i] += est.getValor(nombres.get(i));
                    }
                }
            }
            fila[1] = jugados;
            for (int i = 0; i < nombres.size(); i++) {
                fila[i + 2] = totales[i];
            }
            fila[columnas.length - 1] = !s.isFisicoApto() ? "No apto" : e.getComposicion(s).estaSuspendido() ? "Suspendido" : "Habilitado";
            return fila;
        });
        tabla.setDatos(e.getJugadores());
        tarjetaEquipo.setTitulo("Estadísticas de " + e.getNombre() + " · " + partidos.size() + " partidos (" + v + "V " + em + "E " + d + "D)");
        contenedorEquipo.add(tabla, BorderLayout.CENTER);
        contenedorEquipo.revalidate();
        contenedorEquipo.repaint();
    }

    private void cargarRanking() {
        if (cargando) {
            return;
        }
        DisciplinaIndividual d = (DisciplinaIndividual) disciplina.getSelectedItem();
        List<FilaRanking> filas = new ArrayList<>();
        if (d != null) {
            for (InscripcionIndividual ins : d.getInscripciones()) {
                try {
                    PuntajeRanking r = ins.getSocio().obtenerRanking(d);
                    int jugadas = 0;
                    int victorias = 0;
                    for (PartidoPractica p : club().getPracticasDe(ins.getSocio())) {
                        if (p.getDisciplina() == d && p.isJugado()) {
                            jugadas++;
                            if (p.getGanador() == ins.getSocio()) {
                                victorias++;
                            }
                        }
                    }
                    filas.add(new FilaRanking(r, ins.getNivel(), jugadas, victorias));
                } catch (Excepciones.ClubException ex) {
                    continue;
                }
            }
        }
        filas.sort(Comparator.comparingInt((FilaRanking f) -> f.ranking.getElo()).reversed());
        for (int i = 0; i < filas.size(); i++) {
            filas.get(i).posicion = i + 1;
        }
        ranking.setDatos(filas);
    }

    private static final class FilaRanking {
        private final PuntajeRanking ranking;
        private final String nivel;
        private final int jugadas;
        private final int victorias;
        private int posicion;

        private FilaRanking(PuntajeRanking ranking, String nivel, int jugadas, int victorias) {
            this.ranking = ranking;
            this.nivel = nivel;
            this.jugadas = jugadas;
            this.victorias = victorias;
        }
    }
}
