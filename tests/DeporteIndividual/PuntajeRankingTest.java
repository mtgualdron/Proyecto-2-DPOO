package DeporteIndividual;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Usuarios.Socio;

public class PuntajeRankingTest {

    private Socio laura;
    private Socio sofia;
    private DisciplinaIndividual tenis;

    @BeforeEach
    void setUp() {
        laura = new Socio("laura", "c", 22);
        sofia = new Socio("sofia", "c", 23);
        tenis = new DisciplinaIndividual("Tenis", 2);
        laura.inscribirseEnDisciplina(tenis, "INTERMEDIO");
        sofia.inscribirseEnDisciplina(tenis, "INTERMEDIO");
        laura.obtenerRanking(tenis).establecerInicio(1250, LocalDate.of(2026, 9, 1));
        sofia.obtenerRanking(tenis).establecerInicio(1250, LocalDate.of(2026, 9, 1));
    }

    @Test
    void laEvolucionSeReconstruyeEnOrdenCronologico() {
        PuntajeRanking r = laura.obtenerRanking(tenis);
        r.actualizar(true, LocalDate.of(2026, 10, 10));
        r.actualizar(false, LocalDate.of(2026, 10, 1));
        List<RegistroRanking> evolucion = r.getEvolucion();
        assertEquals(LocalDate.of(2026, 10, 1), evolucion.get(0).getFecha());
        assertEquals(1235, evolucion.get(0).getEloResultante());
        assertEquals(1250, evolucion.get(1).getEloResultante());
        assertEquals(1250, r.getElo());
    }

    @Test
    void eloEnUnaFechaUsaSoloPartidosAnteriores() {
        PuntajeRanking r = laura.obtenerRanking(tenis);
        r.actualizar(true, LocalDate.of(2026, 9, 10));
        r.actualizar(true, LocalDate.of(2026, 9, 20));
        assertEquals(1250, r.eloEn(LocalDate.of(2026, 9, 9)));
        assertEquals(1265, r.eloEn(LocalDate.of(2026, 9, 10)));
        assertEquals(1280, r.eloEn(LocalDate.of(2026, 12, 31)));
    }

    @Test
    void partidoDePracticaActualizaAmbosRankings() {
        PartidoPractica p = laura.programarPartidoParactica(sofia, tenis, LocalDate.of(2026, 10, 5));
        p.actualizarRanking(laura);
        assertEquals(1265, laura.obtenerRanking(tenis).getElo());
        assertEquals(1235, sofia.obtenerRanking(tenis).getElo());
        assertEquals(Partidos.ResultadoPartido.VICTORIA, p.resultadoPara(laura));
        assertEquals(Partidos.ResultadoPartido.DERROTA, p.resultadoPara(sofia));
        assertThrows(Excepciones.ClubException.class, () -> p.actualizarRanking(sofia));
    }

    @Test
    void nivelSeAjustaConElElo() {
        assertEquals("PRINCIPIANTE", InscripcionIndividual.nivelParaElo(1099));
        assertEquals("INTERMEDIO", InscripcionIndividual.nivelParaElo(1100));
        assertEquals("AVANZADO", InscripcionIndividual.nivelParaElo(1400));
    }
}
