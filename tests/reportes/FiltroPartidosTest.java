package reportes;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import soporte.ClubPrueba;

public class FiltroPartidosTest {

    private ClubPrueba prueba;

    @BeforeEach
    void setUp() {
        prueba = new ClubPrueba().conPartidos();
    }

    @Test
    void porDefectoAceptaTodo() {
        FiltroPartidos filtro = FiltroPartidos.todos();
        assertEquals(TipoCompetencia.TODOS, filtro.getTipo());
        assertTrue(filtro.acepta(prueba.victoria));
        assertTrue(filtro.acepta(prueba.derrota));
        assertFalse(filtro.acepta(null));
    }

    @Test
    void filtraPorTipo() {
        FiltroPartidos internos = new FiltroPartidos().conTipo(TipoCompetencia.INTERNOS);
        assertTrue(internos.acepta(prueba.victoria));
        assertFalse(internos.acepta(prueba.derrota));
        FiltroPartidos oficiales = new FiltroPartidos().conTipo(TipoCompetencia.COMPETENCIAS);
        assertFalse(oficiales.acepta(prueba.empate));
        assertTrue(oficiales.acepta(prueba.derrota));
    }

    @Test
    void elegirCompetenciaImplicaTipoCompetencias() {
        FiltroPartidos filtro = new FiltroPartidos().conCompetencia(prueba.liga);
        assertEquals(TipoCompetencia.COMPETENCIAS, filtro.getTipo());
        assertTrue(filtro.acepta(prueba.derrota));
        assertFalse(filtro.acepta(prueba.victoria));
    }

    @Test
    void rangoDeFechasEsInclusivo() {
        FiltroPartidos filtro = new FiltroPartidos().entre(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 8));
        assertTrue(filtro.acepta(prueba.victoria));
        assertTrue(filtro.acepta(prueba.empate));
        assertFalse(filtro.acepta(prueba.derrota));
        assertTrue(filtro.aceptaFecha(LocalDate.of(2026, 10, 1)));
        assertFalse(filtro.aceptaFecha(LocalDate.of(2026, 9, 30)));
    }
}
