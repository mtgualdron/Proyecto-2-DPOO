package Usuarios;

import static org.junit.jupiter.api.Assertions.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import DeporteConjunto.Categoria;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import Excepciones.ClubException;
import Partidos.PartidoCompetencia;
import Partidos.PartidoInterno;
import TiendaCafeteria.Venta;
import soporte.ClubPrueba;

public class AdministradorTest {

    private ClubPrueba prueba;
    private Administrador admin;

    @BeforeEach
    void setUp() {
        prueba = new ClubPrueba();
        admin = prueba.admin;
    }

    @Test
    void noPermiteLoginsRepetidos() {
        assertThrows(ClubException.class, () -> admin.crearJugador(prueba.club, "r1", "otra", 30));
        assertThrows(ClubException.class, () -> admin.registrarEmpleado(prueba.club, Administrador.ENTRENADOR, "coach", "x", "NUEVO"));
    }

    @Test
    void registraEmpleadosSegunTipo() {
        Empleado fisio = admin.registrarEmpleado(prueba.club, Administrador.FISIOTERAPEUTA, "fisio2", "clave", "fis20");
        assertTrue(fisio instanceof Fisioterapeuta);
        assertEquals("FIS20", fisio.getCodigoDescuento());
        assertSame(fisio, prueba.club.buscarEmpleadoPorCodigo("FIS20"));
        assertThrows(ClubException.class, () -> admin.registrarEmpleado(prueba.club, "PORTERO", "p", "c", "X1"));
    }

    @Test
    void partidoInternoQuedaRegistradoEnClubYEquipos() {
        PartidoInterno p = admin.programarPartidoInterno(prueba.club, prueba.rojos, prueba.azules, LocalDate.of(2026, 10, 1), 3, 2);
        assertTrue(prueba.club.getPartidos().contains(p));
        assertTrue(prueba.rojos.getPartidosJugados().contains(p));
        assertTrue(prueba.azules.getPartidosJugados().contains(p));
        assertEquals(14, p.getParticipantes().size());
        assertEquals("3 - 2", p.getMarcador().replace(" ", "").replace("-", " - "));
    }

    @Test
    void partidoInternoExigeMismoDeporte() {
        Equipo quinteto = admin.crearEquipo(prueba.club, "Quinteto", DeporteConjunto.baloncesto(), Categoria.MAYORES, 10);
        assertThrows(ClubException.class,
                () -> admin.programarPartidoInterno(prueba.club, prueba.rojos, quinteto, LocalDate.of(2026, 10, 1), 1, 0));
        assertThrows(ClubException.class,
                () -> admin.programarPartidoInterno(prueba.club, prueba.rojos, prueba.rojos, LocalDate.of(2026, 10, 1), 1, 0));
    }

    @Test
    void partidoInternoExigeMinimoDeHabilitados() {
        prueba.jugadoresAzules.get(0).setFisicoApto(false);
        assertThrows(ClubException.class,
                () -> admin.programarPartidoInterno(prueba.club, prueba.rojos, prueba.azules, LocalDate.of(2026, 10, 1), 1, 0));
    }

    @Test
    void partidoDeCompetenciaExigeInscripcion() {
        assertThrows(ClubException.class, () -> admin.registrarPartidoCompetencia(prueba.club, prueba.liga, prueba.azules,
                prueba.externo, LocalDate.of(2026, 10, 1), true, "Estadio", 1, 0));
        PartidoCompetencia p = admin.registrarPartidoCompetencia(prueba.club, prueba.liga, prueba.rojos, prueba.externo,
                LocalDate.of(2026, 10, 1), false, "Estadio rival", 2, 2);
        assertTrue(prueba.liga.getPartidos().contains(p));
        assertTrue(prueba.club.getPartidos().contains(p));
        assertEquals("Tigres", p.getNombreLocal());
        assertEquals(Partidos.ResultadoPartido.EMPATE, p.resultadoPara(prueba.rojos));
    }

    @Test
    void rivalNuevoSoloSeCreaSiElPartidoEsValido() {
        int rivales = prueba.liga.getEquiposParticipantes().size();
        assertThrows(ClubException.class, () -> admin.registrarPartidoCompetencia(prueba.club, prueba.liga, prueba.azules,
                "Halcones FC", "Colegio Halcón", LocalDate.of(2026, 10, 2), true, "Estadio", 1, 0));
        assertThrows(ClubException.class, () -> admin.registrarPartidoCompetencia(prueba.club, prueba.liga, prueba.rojos,
                "Halcones FC", "Colegio Halcón", LocalDate.of(2026, 10, 2), true, "Estadio", -1, 0));
        assertEquals(rivales, prueba.liga.getEquiposParticipantes().size());
        PartidoCompetencia p = admin.registrarPartidoCompetencia(prueba.club, prueba.liga, prueba.rojos,
                "Halcones FC", "Colegio Halcón", LocalDate.of(2026, 10, 2), true, "Estadio", 3, 1);
        assertEquals(rivales + 1, prueba.liga.getEquiposParticipantes().size());
        assertSame(prueba.liga.buscarEquipoExterno("halcones fc"), p.getEquipoExterno());
        PartidoCompetencia otro = admin.registrarPartidoCompetencia(prueba.club, prueba.liga, prueba.rojos,
                "Halcones FC", "", LocalDate.of(2026, 10, 9), false, "Cancha rival", 0, 0);
        assertSame(p.getEquipoExterno(), otro.getEquipoExterno());
        assertEquals(rivales + 1, prueba.liga.getEquiposParticipantes().size());
    }

    @Test
    void mensualidadIncluyeIvaPeroNoCuentaComoIngreso() {
        Socio socio = prueba.jugadoresRojos.get(0);
        Venta v = admin.registrarMensualidad(prueba.club, socio, LocalDate.of(2026, 11, 3));
        assertEquals(Administrador.VALOR_MENSUALIDAD * (1 + Administrador.IVA_MENSUALIDAD), v.calcularTotal(), 0.01);
        assertEquals(Administrador.VALOR_MENSUALIDAD, v.calcularIngresoNeto(), 0.01);
        assertEquals(1, admin.consultarVentas(prueba.club, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), Venta.MENSUALIDAD).size());
        assertTrue(socio.getHistorialCompras().contains(v));
    }

    @Test
    void darDeBajaJugadorLoRetiraYBloqueaElAcceso() {
        Socio socio = prueba.jugadoresRojos.get(0);
        admin.darDeBajaJugador(prueba.club, socio);
        assertFalse(prueba.rojos.tieneJugador(socio));
        assertFalse(socio.isActivo());
        assertNull(prueba.club.autenticar("r1", "clave"));
        assertThrows(ClubException.class, () -> admin.darDeBajaJugador(prueba.club, socio));
    }

    @Test
    void restablecerContrasenaPermiteIngresarConLaNueva() {
        Socio socio = prueba.jugadoresRojos.get(0);
        admin.restablecerContrasena(prueba.club, socio, "nueva123");
        assertNull(prueba.club.autenticar("r1", "clave"));
        assertSame(socio, prueba.club.autenticar("r1", "nueva123"));
        assertThrows(ClubException.class, () -> admin.restablecerContrasena(prueba.club, socio, "   "));
        assertThrows(ClubException.class, () -> admin.restablecerContrasena(prueba.club, socio, "a;b"));
        assertThrows(ClubException.class, () -> admin.restablecerContrasena(prueba.club, new Socio("fantasma", "x", 20), "otra"));
    }

    @Test
    void darDeBajaEquipoEsLogico() {
        admin.darDeBajaEquipo(prueba.club, prueba.azules);
        assertFalse(prueba.azules.isActivo());
        assertFalse(prueba.club.getEquiposActivos().contains(prueba.azules));
        assertSame(prueba.azules, prueba.club.buscarEquipo("Azules"));
    }

    @Test
    void cambioDeTurnoRespetaMinimoDeEmpleados() {
        Entrenador otro = (Entrenador) admin.registrarEmpleado(prueba.club, Administrador.ENTRENADOR, "coach2", "c", "C2");
        Turno t1 = new Turno(prueba.entrenador, DayOfWeek.MONDAY, LocalTime.of(8, 0));
        admin.asignarTurno(prueba.entrenador, t1);
        admin.asignarTurno(otro, new Turno(otro, DayOfWeek.MONDAY, LocalTime.of(8, 0)));
        prueba.entrenador.solicitarCambioTurno(t1, new Turno(prueba.entrenador, DayOfWeek.TUESDAY, LocalTime.of(8, 0)));
        assertEquals(1, prueba.club.getSolicitudesTurnoPendientes().size());
        assertThrows(ClubException.class, () -> admin.gestionarCambioTurno(prueba.entrenador, t1, true, prueba.club.getEmpleados()));
        Fisioterapeuta fisio = (Fisioterapeuta) admin.registrarEmpleado(prueba.club, Administrador.FISIOTERAPEUTA, "f", "c", "F1");
        admin.asignarTurno(fisio, new Turno(fisio, DayOfWeek.MONDAY, LocalTime.of(8, 0)));
        admin.gestionarCambioTurno(prueba.entrenador, t1, true, prueba.club.getEmpleados());
        assertEquals(DayOfWeek.TUESDAY, t1.getDia());
        assertTrue(prueba.club.getSolicitudesTurnoPendientes().isEmpty());
    }

    @Test
    void rechazarCambioDeTurnoLoDejaIgual() {
        Turno t1 = new Turno(prueba.entrenador, DayOfWeek.FRIDAY, LocalTime.of(10, 0));
        admin.asignarTurno(prueba.entrenador, t1);
        prueba.entrenador.solicitarCambioTurno(t1, new Turno(prueba.entrenador, DayOfWeek.SATURDAY, LocalTime.of(9, 0)));
        admin.gestionarCambioTurno(prueba.entrenador, t1, false, prueba.club.getEmpleados());
        assertEquals(DayOfWeek.FRIDAY, t1.getDia());
        assertEquals(EstadoSolicitud.RECHAZADO, t1.getEstado());
    }
}
