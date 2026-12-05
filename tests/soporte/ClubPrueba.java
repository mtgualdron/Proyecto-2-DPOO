package soporte;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import Competencias.Competencia;
import Competencias.EquipoExterno;
import DeporteConjunto.Categoria;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.Instalacion;
import Partidos.PartidoCompetencia;
import Partidos.PartidoInterno;
import Usuarios.Administrador;
import Usuarios.Entrenador;
import Usuarios.Socio;
import club.Club;

public class ClubPrueba {

    public final Club club = new Club();
    public final Administrador admin = new Administrador("admin", "admin");
    public final Entrenador entrenador = new Entrenador("coach", "coach", "COACH10");
    public final DeporteConjunto futbol = DeporteConjunto.futbol();
    public final Equipo rojos;
    public final Equipo azules;
    public final List<Socio> jugadoresRojos = new ArrayList<>();
    public final List<Socio> jugadoresAzules = new ArrayList<>();
    public final Competencia liga;
    public final EquipoExterno externo;
    public final DisciplinaIndividual tenis;
    public final Instalacion cancha;
    public PartidoInterno victoria;
    public PartidoInterno empate;
    public PartidoCompetencia derrota;

    public ClubPrueba() {
        club.agregarUsuario(admin);
        club.agregarUsuario(entrenador);
        club.agregarDeporte(futbol);
        club.agregarCategoria(Categoria.MAYORES);
        rojos = admin.crearEquipo(club, "Rojos", futbol, Categoria.MAYORES, 12);
        azules = admin.crearEquipo(club, "Azules", futbol, Categoria.MAYORES, 12);
        for (int i = 1; i <= 7; i++) {
            jugadoresRojos.add(nuevoJugador("r" + i, rojos, i));
            jugadoresAzules.add(nuevoJugador("z" + i, azules, i));
        }
        liga = admin.crearCompetencia(club, "Liga", "Asociación", 2026, Competencia.LIGA);
        externo = liga.agregarEquipoExterno("Tigres", "Club Tigres");
        liga.inscribirEquipo(rojos, rojos.getJugadores());
        tenis = new DisciplinaIndividual("Tenis", 2);
        cancha = new Instalacion("Cancha 1", "Cancha de tenis", 4, false);
        tenis.agregarInstalacion(cancha);
        club.agregarDisciplina(tenis);
        club.agregarInstalacion(cancha);
    }

    private Socio nuevoJugador(String login, Equipo equipo, int camiseta) {
        Socio s = admin.crearJugador(club, login, "clave", 25);
        equipo.agregarJugador(s, "Medio", camiseta);
        return s;
    }

    public ClubPrueba conPartidos() {
        victoria = admin.programarPartidoInterno(club, rojos, azules, LocalDate.of(2026, 10, 1), 2, 1);
        victoria.obtenerOCrearEstadistica(jugadoresRojos.get(0)).registrarValor("Goles", 2);
        victoria.obtenerOCrearEstadistica(jugadoresRojos.get(1)).registrarValor("Goles", 0);
        empate = admin.programarPartidoInterno(club, rojos, azules, LocalDate.of(2026, 10, 8), 0, 0);
        derrota = admin.registrarPartidoCompetencia(club, liga, rojos, externo, LocalDate.of(2026, 10, 15), true, "Estadio", 1, 3);
        derrota.obtenerOCrearEstadistica(jugadoresRojos.get(1)).registrarValor("Goles", 1);
        empate.obtenerOCrearEstadistica(jugadoresRojos.get(1)).registrarValor("Goles", 0);
        return this;
    }
}
