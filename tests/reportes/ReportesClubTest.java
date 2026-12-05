package reportes;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import DeporteIndividual.PuntajeRanking;
import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import TiendaCafeteria.Venta;
import Usuarios.Socio;
import soporte.ClubPrueba;

public class ReportesClubTest {

    private ClubPrueba prueba;
    private ReportesClub reportes;

    @BeforeEach
    void setUp() {
        prueba = new ClubPrueba().conPartidos();
        reportes = new ReportesClub(prueba.club);
    }

    @Test
    void resultadosDeEquipoSinFiltro() {
        DatosGrafica datos = reportes.resultadosEquipo(prueba.rojos, FiltroPartidos.todos());
        assertEquals(List.of("Victorias", "Derrotas", "Empates"), datos.getCategorias());
        assertEquals(1.0, datos.getValor(ReportesClub.SERIE_PARTIDOS, 0));
        assertEquals(1.0, datos.getValor(ReportesClub.SERIE_PARTIDOS, 1));
        assertEquals(1.0, datos.getValor(ReportesClub.SERIE_PARTIDOS, 2));
        assertEquals(3.0, datos.getTotal(ReportesClub.SERIE_PARTIDOS));
    }

    @Test
    void resultadosDelRivalSonSimetricos() {
        DatosGrafica datos = reportes.resultadosEquipo(prueba.azules, FiltroPartidos.todos());
        assertEquals(0.0, datos.getValor(ReportesClub.SERIE_PARTIDOS, 0));
        assertEquals(1.0, datos.getValor(ReportesClub.SERIE_PARTIDOS, 1));
        assertEquals(1.0, datos.getValor(ReportesClub.SERIE_PARTIDOS, 2));
    }

    @Test
    void resultadosFiltradosPorTipoYFecha() {
        DatosGrafica internos = reportes.resultadosEquipo(prueba.rojos, new FiltroPartidos().conTipo(TipoCompetencia.INTERNOS));
        assertEquals(2.0, internos.getTotal(ReportesClub.SERIE_PARTIDOS));
        assertEquals(0.0, internos.getValor(ReportesClub.SERIE_PARTIDOS, 1));
        DatosGrafica oficiales = reportes.resultadosEquipo(prueba.rojos, new FiltroPartidos().conCompetencia(prueba.liga));
        assertEquals(1.0, oficiales.getValor(ReportesClub.SERIE_PARTIDOS, 1));
        assertEquals(1.0, oficiales.getTotal(ReportesClub.SERIE_PARTIDOS));
        DatosGrafica octubreTarde = reportes.resultadosEquipo(prueba.rojos,
                new FiltroPartidos().entre(LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 31)));
        assertEquals(0.0, octubreTarde.getValor(ReportesClub.SERIE_PARTIDOS, 0));
        assertEquals(2.0, octubreTarde.getTotal(ReportesClub.SERIE_PARTIDOS));
    }

    @Test
    void estadisticaPorJugadorOrdenaDeMayorAMenor() {
        DatosGrafica todos = reportes.estadisticaPorJugador(prueba.rojos, "Goles", FiltroPartidos.todos());
        assertEquals("r1", todos.getCategorias().get(0));
        assertEquals(2.0, todos.getValor("Goles", 0));
        assertEquals("r2", todos.getCategorias().get(1));
        assertEquals(1.0, todos.getValor("Goles", 1));
        assertEquals(7, todos.getCategorias().size());
        DatosGrafica oficiales = reportes.estadisticaPorJugador(prueba.rojos, "Goles",
                new FiltroPartidos().conTipo(TipoCompetencia.COMPETENCIAS));
        assertEquals("r2", oficiales.getCategorias().get(0));
        assertEquals(1.0, oficiales.getTotal("Goles"));
    }

    @Test
    void estadisticasDisponiblesDependenDelDeporte() {
        assertTrue(reportes.estadisticasDisponibles(prueba.rojos).contains("Goles"));
        assertTrue(reportes.estadisticasDisponibles(null).isEmpty());
    }

    @Test
    void ingresosPorRubroDescuentanImpuestosYPropinas() {
        Socio comprador = prueba.jugadoresRojos.get(0);
        prueba.club.agregarVenta(new Venta(LocalDate.of(2026, 11, 2), Venta.TIENDA, 100000, 10000, 17100, 0, comprador));
        prueba.club.agregarVenta(new Venta(LocalDate.of(2026, 11, 3), Venta.CAFETERIA, 20000, 0, 1600, 2000, comprador));
        prueba.club.agregarVenta(new Venta(LocalDate.of(2026, 11, 3), Venta.CAFETERIA, 5000, 0, 400, 0, comprador));
        prueba.club.agregarVenta(new Venta(LocalDate.of(2026, 11, 9), Venta.MENSUALIDAD, 150000, 0, 28500, 0, comprador));
        DatosGrafica datos = reportes.ingresosPorRubro(LocalDate.of(2026, 11, 1));
        assertEquals(ReportesClub.DIAS_INGRESOS, datos.getCategorias().size());
        assertEquals(90000.0, datos.getValor(ReportesClub.SERIE_TIENDA, 1));
        assertEquals(25000.0, datos.getValor(ReportesClub.SERIE_CAFETERIA, 2));
        assertEquals(0.0, datos.getTotal(ReportesClub.SERIE_MENSUALIDADES));
        assertEquals(115000.0, datos.getTotal(ReportesClub.SERIE_TIENDA) + datos.getTotal(ReportesClub.SERIE_CAFETERIA));
    }

    @Test
    void evolucionRankingEsNaNAntesDeInscribirse() {
        Socio jugador = prueba.jugadoresRojos.get(0);
        jugador.inscribirseEnDisciplina(prueba.tenis, "PRINCIPIANTE");
        PuntajeRanking ranking = jugador.obtenerRanking(prueba.tenis);
        ranking.establecerInicio(1000, LocalDate.of(2026, 9, 1));
        ranking.actualizar(true, LocalDate.of(2026, 9, 10));
        ranking.actualizar(false, LocalDate.of(2026, 9, 20));
        DatosGrafica datos = reportes.evolucionRanking(List.of(jugador), prueba.tenis, LocalDate.of(2026, 8, 24), 5);
        List<Double> serie = datos.getSerie("r1");
        assertTrue(serie.get(0).isNaN());
        assertEquals(1000.0, serie.get(1));
        assertEquals(1015.0, serie.get(2));
        assertEquals(1000.0, serie.get(3));
        assertEquals(1000.0, serie.get(4));
    }

    @Test
    void evolucionRankingIgnoraSociosNoInscritos() {
        DatosGrafica datos = reportes.evolucionRanking(List.of(prueba.jugadoresAzules.get(0)), prueba.tenis, LocalDate.of(2026, 9, 1), 4);
        assertTrue(datos.getNombresSeries().isEmpty());
    }

    @Test
    void asistenciaSemanalCalculaPorcentajeYDejaHuecos() {
        SesionesEntrenamiento sesion = prueba.entrenador.programarSesion(LocalDate.of(2026, 10, 6), LocalTime.of(18, 0), 90, prueba.cancha);
        prueba.club.agregarSesion(sesion);
        Socio r1 = prueba.jugadoresRojos.get(0);
        Socio r2 = prueba.jugadoresRojos.get(1);
        prueba.entrenador.convocarJugador(sesion, r1);
        prueba.entrenador.convocarJugador(sesion, r2);
        prueba.entrenador.registrarAsistencia(sesion, r1, Asistencia.asistio);
        prueba.entrenador.registrarAsistencia(sesion, r2, Asistencia.fallo);
        DatosGrafica datos = reportes.asistenciaSemanal(prueba.rojos, LocalDate.of(2026, 10, 5), 2);
        assertEquals(50.0, datos.getValor(ReportesClub.SERIE_ASISTENCIA, 0));
        assertTrue(Double.isNaN(datos.getValor(ReportesClub.SERIE_ASISTENCIA, 1)));
        assertEquals(100.0, reportes.porcentajeAsistencia(r1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)));
        assertEquals(0.0, reportes.porcentajeAsistencia(r2, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)));
    }

    @Test
    void asistenciaVsRendimientoGeneraUnPuntoPorJugadorConDatos() {
        SesionesEntrenamiento sesion = prueba.entrenador.programarSesion(LocalDate.of(2026, 10, 6), LocalTime.of(18, 0), 90, prueba.cancha);
        prueba.club.agregarSesion(sesion);
        Socio r1 = prueba.jugadoresRojos.get(0);
        Socio r2 = prueba.jugadoresRojos.get(1);
        prueba.entrenador.convocarJugador(sesion, r1);
        prueba.entrenador.convocarJugador(sesion, r2);
        prueba.entrenador.registrarAsistencia(sesion, r1, Asistencia.asistio);
        prueba.entrenador.registrarAsistencia(sesion, r2, Asistencia.fallo);
        List<PuntoDispersion> puntos = reportes.asistenciaVsRendimiento(prueba.rojos, "Goles", FiltroPartidos.todos());
        assertEquals(2, puntos.size());
        PuntoDispersion p1 = puntos.stream().filter(p -> p.getEtiqueta().equals("r1")).findFirst().orElseThrow();
        assertEquals(100.0, p1.getX());
        assertEquals(2.0, p1.getY());
        assertEquals(1, p1.getTamano());
    }

    @Test
    void coeficienteDeCorrelacion() {
        List<PuntoDispersion> perfecta = List.of(new PuntoDispersion("a", 0, 0, 1), new PuntoDispersion("b", 50, 1, 1),
                new PuntoDispersion("c", 100, 2, 1));
        assertEquals(1.0, reportes.coeficienteCorrelacion(perfecta), 1e-9);
        List<PuntoDispersion> inversa = List.of(new PuntoDispersion("a", 0, 2, 1), new PuntoDispersion("b", 100, 0, 1));
        assertEquals(-1.0, reportes.coeficienteCorrelacion(inversa), 1e-9);
        assertTrue(Double.isNaN(reportes.coeficienteCorrelacion(List.of(new PuntoDispersion("a", 1, 1, 1)))));
    }
}
