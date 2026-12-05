package Usuarios;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.Instalacion;
import DeporteIndividual.Reserva;
import Excepciones.ClubException;

public class SocioTest {
    private Socio socio1;
    private DisciplinaIndividual deporte1;
    private DisciplinaIndividual deporte2;
    private Instalacion lugar;

    @BeforeEach
    void SetUp() {
        socio1 = new Socio("juan123", "password1", 19);
        deporte1 = new DisciplinaIndividual("tenis", 5);
        deporte2 = new DisciplinaIndividual("padel", 5);
        lugar = new Instalacion("Cancha tenis 1", "Cancha de tenis", 4, false);
        deporte1.agregarInstalacion(lugar);
    }

    @Test
    void obtenerRankingDosDeportes() {
        socio1.inscribirseEnDisciplina(deporte1, "PRINCIPIANTE");
        socio1.inscribirseEnDisciplina(deporte2, "INTERMEDIO");
        assertEquals("padel", socio1.obtenerRanking(deporte2).getDisciplina().getNombre());
    }

    @Test
    void reservarInstalacion() {
        socio1.inscribirseEnDisciplina(deporte1, "INTERMEDIO");
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 10, 8, 0);
        Reserva r = socio1.reservarInstalacion(lugar, inicio, inicio.plusHours(1), 2, "SENCILLOS");
        assertSame(lugar, r.getInstalacion());
        assertTrue(lugar.estaOcupada(inicio.plusMinutes(30), inicio.plusMinutes(45)));
        assertEquals(1, socio1.getReservasVigentes(inicio.minusDays(1)).size());
    }

    @Test
    void reservarConHorarioInvalidoFalla() {
        socio1.inscribirseEnDisciplina(deporte1, "INTERMEDIO");
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 10, 8, 0);
        assertThrows(ClubException.class, () -> socio1.reservarInstalacion(lugar, inicio, inicio.minusHours(1), 2, "SENCILLOS"));
    }

    @Test
    void reservarSinInscripcionFalla() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 10, 8, 0);
        assertThrows(ClubException.class, () -> socio1.reservarInstalacion(lugar, inicio, inicio.plusHours(1), 2, "SENCILLOS"));
    }
}
