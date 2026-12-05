package reportes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.PartidoPractica;
import DeporteIndividual.PuntajeRanking;
import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Partidos.EstadisticaPartido;
import Partidos.Partido;
import Partidos.ResultadoPartido;
import TiendaCafeteria.Venta;
import Usuarios.Socio;
import club.Club;

public class ReportesClub {

    public static final String SERIE_PARTIDOS = "Partidos";
    public static final String SERIE_TIENDA = "Tienda";
    public static final String SERIE_CAFETERIA = "Cafetería";
    public static final String SERIE_MENSUALIDADES = "Mensualidades";
    public static final String SERIE_ASISTENCIA = "% de asistencia";
    public static final int DIAS_INGRESOS = 5;

    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM");

    private final Club club;

    public ReportesClub(Club club) {
        this.club = club;
    }

    public DatosGrafica resultadosEquipo(Equipo equipo, FiltroPartidos filtro) {
        Map<ResultadoPartido, Double> conteo = conteoVacio();
        if (equipo != null) {
            for (Partido p : club.getPartidosDe(equipo)) {
                if (filtro.acepta(p)) {
                    ResultadoPartido r = p.resultadoPara(equipo);
                    conteo.put(r, conteo.get(r) + 1);
                }
            }
        }
        return desdeConteo(conteo);
    }

    public DatosGrafica resultadosJugadorIndividual(Socio socio, DisciplinaIndividual disciplina, LocalDate desde, LocalDate hasta) {
        Map<ResultadoPartido, Double> conteo = conteoVacio();
        FiltroPartidos rango = new FiltroPartidos().entre(desde, hasta);
        if (socio != null) {
            for (PartidoPractica p : club.getPracticasDe(socio)) {
                boolean disciplinaValida = disciplina == null || p.getDisciplina() == disciplina;
                ResultadoPartido r = p.resultadoPara(socio);
                if (disciplinaValida && r != null && rango.aceptaFecha(p.getFecha())) {
                    conteo.put(r, conteo.get(r) + 1);
                }
            }
        }
        return desdeConteo(conteo);
    }

    private Map<ResultadoPartido, Double> conteoVacio() {
        Map<ResultadoPartido, Double> conteo = new LinkedHashMap<>();
        for (ResultadoPartido r : ResultadoPartido.values()) {
            conteo.put(r, 0.0);
        }
        return conteo;
    }

    private DatosGrafica desdeConteo(Map<ResultadoPartido, Double> conteo) {
        List<String> categorias = new ArrayList<>();
        List<Double> valores = new ArrayList<>();
        for (Map.Entry<ResultadoPartido, Double> e : conteo.entrySet()) {
            categorias.add(e.getKey().getPlural());
            valores.add(e.getValue());
        }
        DatosGrafica datos = new DatosGrafica(categorias);
        datos.agregarSerie(SERIE_PARTIDOS, valores);
        return datos;
    }

    public List<String> estadisticasDisponibles(Equipo equipo) {
        return equipo == null ? new ArrayList<>() : EstadisticaPartido.nombresPara(equipo.getDeporte());
    }

    public DatosGrafica estadisticaPorJugador(Equipo equipo, String estadistica, FiltroPartidos filtro) {
        Map<Socio, Double> totales = new LinkedHashMap<>();
        if (equipo != null && estadistica != null) {
            for (Socio s : equipo.getJugadores()) {
                totales.put(s, 0.0);
            }
            for (Partido p : club.getPartidosDe(equipo)) {
                if (!filtro.acepta(p)) {
                    continue;
                }
                for (Socio s : totales.keySet()) {
                    EstadisticaPartido e = p.getEstadistica(s);
                    if (e != null) {
                        totales.put(s, totales.get(s) + e.getValor(estadistica));
                    }
                }
            }
        }
        List<Map.Entry<Socio, Double>> ordenados = new ArrayList<>(totales.entrySet());
        ordenados.sort(Map.Entry.<Socio, Double>comparingByValue().reversed());
        List<String> categorias = new ArrayList<>();
        List<Double> valores = new ArrayList<>();
        for (Map.Entry<Socio, Double> e : ordenados) {
            categorias.add(e.getKey().getLogin());
            valores.add(e.getValue());
        }
        DatosGrafica datos = new DatosGrafica(categorias);
        datos.agregarSerie(estadistica == null ? "" : estadistica, valores);
        return datos;
    }

    public DatosGrafica ingresosPorRubro(LocalDate inicio) {
        List<String> categorias = new ArrayList<>();
        List<LocalDate> dias = new ArrayList<>();
        for (int i = 0; i < DIAS_INGRESOS; i++) {
            LocalDate dia = inicio.plusDays(i);
            dias.add(dia);
            categorias.add(dia.format(FORMATO_DIA));
        }
        Map<String, String> rubros = new LinkedHashMap<>();
        rubros.put(Venta.TIENDA, SERIE_TIENDA);
        rubros.put(Venta.CAFETERIA, SERIE_CAFETERIA);
        rubros.put(Venta.MENSUALIDAD, SERIE_MENSUALIDADES);
        DatosGrafica datos = new DatosGrafica(categorias);
        for (Map.Entry<String, String> rubro : rubros.entrySet()) {
            List<Double> valores = new ArrayList<>();
            for (LocalDate dia : dias) {
                valores.add(ingresoNeto(rubro.getKey(), dia, dia));
            }
            datos.agregarSerie(rubro.getValue(), valores);
        }
        return datos;
    }

    public double ingresoNeto(String rubro, LocalDate desde, LocalDate hasta) {
        double total = 0;
        for (Venta v : club.getVentas()) {
            if (v.esRubro(rubro) && !v.getFecha().isBefore(desde) && !v.getFecha().isAfter(hasta)) {
                total += v.calcularIngresoNeto();
            }
        }
        return total;
    }

    public List<LocalDate> semanasDesde(LocalDate desde, int semanas) {
        List<LocalDate> inicios = new ArrayList<>();
        LocalDate lunes = desde.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        for (int i = 0; i < semanas; i++) {
            inicios.add(lunes.plusWeeks(i));
        }
        return inicios;
    }

    private List<String> etiquetasSemanas(List<LocalDate> inicios) {
        List<String> etiquetas = new ArrayList<>();
        for (LocalDate l : inicios) {
            etiquetas.add(l.format(FORMATO_DIA));
        }
        return etiquetas;
    }

    public DatosGrafica evolucionRanking(List<Socio> socios, DisciplinaIndividual disciplina, LocalDate desde, int semanas) {
        List<LocalDate> inicios = semanasDesde(desde, semanas);
        DatosGrafica datos = new DatosGrafica(etiquetasSemanas(inicios));
        if (disciplina == null || socios == null) {
            return datos;
        }
        for (Socio s : socios) {
            if (s.getInscripcion(disciplina) == null) {
                continue;
            }
            PuntajeRanking ranking = s.obtenerRanking(disciplina);
            List<Double> valores = new ArrayList<>();
            for (LocalDate inicio : inicios) {
                LocalDate cierre = inicio.plusDays(6);
                valores.add(cierre.isBefore(ranking.getFechaInicio()) ? Double.NaN : (double) ranking.eloEn(cierre));
            }
            datos.agregarSerie(s.getLogin(), valores);
        }
        return datos;
    }

    public List<Socio> inscritosEn(DisciplinaIndividual disciplina) {
        List<Socio> inscritos = new ArrayList<>();
        if (disciplina != null) {
            disciplina.getInscripciones().forEach(i -> inscritos.add(i.getSocio()));
            inscritos.sort(Comparator.comparing(Socio::getLogin));
        }
        return inscritos;
    }

    public DatosGrafica asistenciaSemanal(Equipo equipo, LocalDate desde, int semanas) {
        List<LocalDate> inicios = semanasDesde(desde, semanas);
        DatosGrafica datos = new DatosGrafica(etiquetasSemanas(inicios));
        if (equipo == null) {
            return datos;
        }
        List<Socio> jugadores = equipo.getJugadores();
        List<Double> porcentajes = new ArrayList<>();
        for (LocalDate inicio : inicios) {
            LocalDate fin = inicio.plusDays(6);
            int convocados = 0;
            int asistieron = 0;
            for (SesionesEntrenamiento s : club.getSesiones()) {
                if (s.getFecha().isBefore(inicio) || s.getFecha().isAfter(fin) || s.getAsistencias().isEmpty()) {
                    continue;
                }
                for (Socio j : jugadores) {
                    if (s.fueConvocado(j)) {
                        convocados++;
                        Asistencia a = s.getAsistencia(j);
                        if (a != null && Asistencia.asistio.equals(a.getEstado())) {
                            asistieron++;
                        }
                    }
                }
            }
            porcentajes.add(convocados == 0 ? Double.NaN : 100.0 * asistieron / convocados);
        }
        datos.agregarSerie(SERIE_ASISTENCIA, porcentajes);
        return datos;
    }

    public double porcentajeAsistencia(Socio socio, LocalDate desde, LocalDate hasta) {
        int convocado = 0;
        int asistio = 0;
        FiltroPartidos rango = new FiltroPartidos().entre(desde, hasta);
        for (SesionesEntrenamiento s : club.getSesiones()) {
            if (!s.fueConvocado(socio) || s.getAsistencias().isEmpty() || !rango.aceptaFecha(s.getFecha())) {
                continue;
            }
            convocado++;
            Asistencia a = s.getAsistencia(socio);
            if (a != null && Asistencia.asistio.equals(a.getEstado())) {
                asistio++;
            }
        }
        return convocado == 0 ? Double.NaN : 100.0 * asistio / convocado;
    }

    public List<PuntoDispersion> asistenciaVsRendimiento(Equipo equipo, String estadistica, FiltroPartidos filtro) {
        List<PuntoDispersion> puntos = new ArrayList<>();
        if (equipo == null || estadistica == null) {
            return puntos;
        }
        for (Socio s : equipo.getJugadores()) {
            double asistencia = porcentajeAsistencia(s, filtro.getDesde(), filtro.getHasta());
            if (Double.isNaN(asistencia)) {
                continue;
            }
            int partidos = 0;
            double total = 0;
            for (Partido p : club.getPartidosDe(equipo)) {
                EstadisticaPartido e = p.getEstadistica(s);
                if (filtro.acepta(p) && e != null) {
                    partidos++;
                    total += e.getValor(estadistica);
                }
            }
            if (partidos > 0) {
                puntos.add(new PuntoDispersion(s.getLogin(), asistencia, total / partidos, partidos));
            }
        }
        return puntos;
    }

    public double coeficienteCorrelacion(List<PuntoDispersion> puntos) {
        int n = puntos.size();
        if (n < 2) {
            return Double.NaN;
        }
        double sx = 0, sy = 0;
        for (PuntoDispersion p : puntos) {
            sx += p.getX();
            sy += p.getY();
        }
        double mx = sx / n, my = sy / n;
        double cov = 0, vx = 0, vy = 0;
        for (PuntoDispersion p : puntos) {
            cov += (p.getX() - mx) * (p.getY() - my);
            vx += (p.getX() - mx) * (p.getX() - mx);
            vy += (p.getY() - my) * (p.getY() - my);
        }
        return (vx == 0 || vy == 0) ? Double.NaN : cov / Math.sqrt(vx * vy);
    }
}
