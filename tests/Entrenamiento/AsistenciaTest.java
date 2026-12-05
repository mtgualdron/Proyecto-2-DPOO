package Entrenamiento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import Excepciones.ClubException;
import Usuarios.Socio;

public class AsistenciaTest {

    @Test
    void marcarFaltaBorraLaEvaluacionPrevia() throws ClubException {
        Asistencia a = new Asistencia(new Socio("ana", "1234", 20), Asistencia.asistio);
        a.asignarEvaluacion(8, "Buen trabajo");
        assertTrue(a.tieneEvaluacion());
        a.setEstado(Asistencia.fallo);
        assertFalse(a.tieneEvaluacion());
        assertEquals(Asistencia.sin_nota, a.getNota());
        assertEquals("", a.getComentario());
    }

    @Test
    void noSePuedeEvaluarAQuienFalto() throws ClubException {
        Asistencia a = new Asistencia(new Socio("ana", "1234", 20), Asistencia.fallo);
        assertThrows(ClubException.class, () -> a.asignarEvaluacion(7, ""));
    }
}
