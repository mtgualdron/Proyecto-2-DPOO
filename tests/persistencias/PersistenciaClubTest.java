package persistencias;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import DeporteIndividual.DisciplinaIndividual;
import Usuarios.Socio;
import club.Club;
import reportes.DatosGrafica;
import reportes.FiltroPartidos;
import reportes.ReportesClub;

public class PersistenciaClubTest {

    @TempDir
    Path carpeta;

    @Test
    void guardarYCargarConservaElEstadoDelClub() throws Exception {
        Club original = new PersistenciaClub("datos").cargarClub();
        new PersistenciaClub(carpeta.toString()).guardarClub(original);
        Club copia = new PersistenciaClub(carpeta.toString()).cargarClub();

        assertEquals(original.getUsuarios().size(), copia.getUsuarios().size());
        assertEquals(original.getEquipos().size(), copia.getEquipos().size());
        assertEquals(original.getEquiposActivos().size(), copia.getEquiposActivos().size());
        assertEquals(original.getPartidos().size(), copia.getPartidos().size());
        assertEquals(original.getCompetencias().size(), copia.getCompetencias().size());
        assertEquals(original.getPracticas().size(), copia.getPracticas().size());
        assertEquals(original.getSesiones().size(), copia.getSesiones().size());
        assertEquals(original.getVentas().size(), copia.getVentas().size());
        assertEquals(original.getReservas().size(), copia.getReservas().size());
        assertEquals(original.getRegistrosMedicos().size(), copia.getRegistrosMedicos().size());
        assertEquals(original.getSolicitudesTurnoPendientes().size(), copia.getSolicitudesTurnoPendientes().size());
        assertEquals(original.getSociosActivos().size(), copia.getSociosActivos().size());
    }

    @Test
    void losReportesDanLoMismoDespuesDeRecargar() throws Exception {
        Club original = new PersistenciaClub("datos").cargarClub();
        new PersistenciaClub(carpeta.toString()).guardarClub(original);
        Club copia = new PersistenciaClub(carpeta.toString()).cargarClub();
        ReportesClub a = new ReportesClub(original);
        ReportesClub b = new ReportesClub(copia);

        LocalDate inicio = LocalDate.of(2026, 11, 1);
        DatosGrafica ingresosA = a.ingresosPorRubro(inicio);
        DatosGrafica ingresosB = b.ingresosPorRubro(inicio);
        for (String serie : ingresosA.getNombresSeries()) {
            assertEquals(ingresosA.getTotal(serie), ingresosB.getTotal(serie), 0.01);
        }
        DatosGrafica resultadosA = a.resultadosEquipo(original.buscarEquipo("Águilas"), FiltroPartidos.todos());
        DatosGrafica resultadosB = b.resultadosEquipo(copia.buscarEquipo("Águilas"), FiltroPartidos.todos());
        assertEquals(resultadosA.getSerie(ReportesClub.SERIE_PARTIDOS), resultadosB.getSerie(ReportesClub.SERIE_PARTIDOS));

        DisciplinaIndividual tenisA = original.buscarDisciplina("Tenis");
        DisciplinaIndividual tenisB = copia.buscarDisciplina("Tenis");
        for (Socio s : a.inscritosEn(tenisA)) {
            Socio t = copia.buscarSocio(s.getLogin());
            assertEquals(s.obtenerRanking(tenisA).getElo(), t.obtenerRanking(tenisB).getElo(), s.getLogin());
        }
    }

    @Test
    void carpetaInexistenteReportaUnErrorClaro() {
        PersistenciaClub persistencia = new PersistenciaClub(carpeta.resolve("no-existe").toString());
        Excepciones.PersistenciaException e = assertThrows(Excepciones.PersistenciaException.class, persistencia::cargarClub);
        assertTrue(e.getMessage().contains("no-existe"));
    }
}
