package persistencias;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.EstadisticaDisciplina;
import DeporteIndividual.EstadisticaTenisMesa;
import DeporteIndividual.EstadisticaTenisPadel;
import DeporteIndividual.InscripcionIndividual;
import DeporteIndividual.Instalacion;
import DeporteIndividual.PartidoPractica;
import DeporteIndividual.PuntajeRanking;
import DeporteIndividual.Reserva;
import Excepciones.ClubException;
import Excepciones.PersistenciaException;
import Usuarios.Socio;
import club.Club;

public class PersistenciaDeporteIndividual {

    private static final String ARCHIVO_INSCRIPCIONES = "inscripciones.txt";
    private static final String ARCHIVO_RESERVAS = "reservas.txt";
    private static final String ARCHIVO_PRACTICAS = "practicas.txt";
    private static final String ARCHIVO_ESTADISTICAS = "estadisticas_practicas.txt";
    private static final String SIN_GANADOR = "-";
    private static final String TENIS_PADEL = "TENIS_PADEL";
    private static final String TENIS_MESA = "TENIS_MESA";

    public void cargarDeporteIndividual(Club seneca, String carpeta) throws PersistenciaException {
        cargarInscripciones(seneca, carpeta);
        cargarReservas(seneca, carpeta);
        Map<String, PartidoPractica> practicas = cargarPracticas(seneca, carpeta);
        cargarEstadisticas(seneca, carpeta, practicas);
    }

    private void cargarInscripciones(Club seneca, String carpeta) throws PersistenciaException {
        for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_INSCRIPCIONES)) {
            Socio socio = buscarSocio(seneca, p[0], ARCHIVO_INSCRIPCIONES);
            DisciplinaIndividual disciplina = buscarDisciplina(seneca, p[1], ARCHIVO_INSCRIPCIONES);
            try {
                socio.inscribirseEnDisciplina(disciplina, p[2]);
                PuntajeRanking ranking = socio.obtenerRanking(disciplina);
                int elo = Integer.parseInt(ArchivoTexto.columna(p, 3, String.valueOf(ranking.getElo())));
                LocalDate inicio = LocalDate.parse(ArchivoTexto.columna(p, 4, LocalDate.now().toString()));
                ranking.establecerInicio(elo, inicio);
            } catch (ClubException | IllegalArgumentException e) {
                throw new PersistenciaException(ARCHIVO_INSCRIPCIONES + ": " + e.getMessage());
            }
        }
    }

    private void cargarReservas(Club seneca, String carpeta) throws PersistenciaException {
        for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_RESERVAS)) {
            Socio socio = buscarSocio(seneca, p[0], ARCHIVO_RESERVAS);
            Instalacion instalacion = seneca.buscarInstalacion(p[1]);
            if (instalacion == null) {
                throw new PersistenciaException(ARCHIVO_RESERVAS + ": no existe la instalación " + p[1]);
            }
            try {
                socio.reservarInstalacion(instalacion, LocalDateTime.parse(p[2]), LocalDateTime.parse(p[3]),
                        Integer.parseInt(p[4]), p[5]);
            } catch (ClubException | IllegalArgumentException e) {
                throw new PersistenciaException(ARCHIVO_RESERVAS + ": " + e.getMessage());
            }
        }
    }

    private Map<String, PartidoPractica> cargarPracticas(Club seneca, String carpeta) throws PersistenciaException {
        List<String[]> filas = new ArrayList<>(ArchivoTexto.leer(carpeta, ARCHIVO_PRACTICAS));
        filas.sort(Comparator.comparing(f -> LocalDate.parse(f[4])));
        Map<String, PartidoPractica> porId = new HashMap<>();
        for (String[] p : filas) {
            DisciplinaIndividual disciplina = buscarDisciplina(seneca, p[1], ARCHIVO_PRACTICAS);
            Socio a = buscarSocio(seneca, p[2], ARCHIVO_PRACTICAS);
            Socio b = buscarSocio(seneca, p[3], ARCHIVO_PRACTICAS);
            try {
                PartidoPractica practica = a.programarPartidoParactica(b, disciplina, LocalDate.parse(p[4]));
                String ganador = ArchivoTexto.columna(p, 5, SIN_GANADOR);
                if (!SIN_GANADOR.equals(ganador)) {
                    practica.actualizarRanking(buscarSocio(seneca, ganador, ARCHIVO_PRACTICAS));
                }
                seneca.agregarPractica(practica);
                porId.put(p[0], practica);
            } catch (ClubException | IllegalArgumentException e) {
                throw new PersistenciaException(ARCHIVO_PRACTICAS + ", práctica " + p[0] + ": " + e.getMessage());
            }
        }
        return porId;
    }

    private void cargarEstadisticas(Club seneca, String carpeta, Map<String, PartidoPractica> practicas)
            throws PersistenciaException {
        for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_ESTADISTICAS)) {
            PartidoPractica practica = practicas.get(p[0]);
            if (practica == null) {
                throw new PersistenciaException(ARCHIVO_ESTADISTICAS + ": no existe la práctica " + p[0]);
            }
            Socio socio = buscarSocio(seneca, p[1], ARCHIVO_ESTADISTICAS);
            try {
                EstadisticaDisciplina e;
                if (TENIS_MESA.equalsIgnoreCase(p[2])) {
                    e = new EstadisticaTenisMesa(Integer.parseInt(p[3]), socio, Integer.parseInt(p[4]));
                } else {
                    e = new EstadisticaTenisPadel(Integer.parseInt(p[3]), socio, Integer.parseInt(p[4]),
                            Integer.parseInt(p[5]), Integer.parseInt(p[6]));
                }
                practica.agregarEstadistica(e);
            } catch (ClubException | IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                throw new PersistenciaException(ARCHIVO_ESTADISTICAS + ": " + e.getMessage());
            }
        }
    }

    private Socio buscarSocio(Club seneca, String login, String archivo) throws PersistenciaException {
        Socio socio = seneca.buscarSocio(login);
        if (socio == null) {
            throw new PersistenciaException(archivo + ": no existe el socio " + login);
        }
        return socio;
    }

    private DisciplinaIndividual buscarDisciplina(Club seneca, String nombre, String archivo) throws PersistenciaException {
        DisciplinaIndividual d = seneca.buscarDisciplina(nombre);
        if (d == null) {
            throw new PersistenciaException(archivo + ": no existe la disciplina " + nombre);
        }
        return d;
    }

    public void guardarDeporteIndividual(Club seneca, String carpeta) throws PersistenciaException {
        List<String> inscripciones = new ArrayList<>();
        for (DisciplinaIndividual d : seneca.getDisciplinas()) {
            for (InscripcionIndividual ins : d.getInscripciones()) {
                PuntajeRanking r = ins.getSocio().obtenerRanking(d);
                inscripciones.add(ArchivoTexto.unir(ins.getSocio().getLogin(), d.getNombre(),
                        InscripcionIndividual.nivelParaElo(r.getEloInicial()), r.getEloInicial(), r.getFechaInicio()));
            }
        }
        List<String> reservas = new ArrayList<>();
        for (Reserva r : seneca.getReservas()) {
            reservas.add(ArchivoTexto.unir(r.getSocio().getLogin(), r.getInstalacion().getNombre(), r.getInicio(),
                    r.getFin(), r.getNumeroJugadores(), r.getModalidad()));
        }
        List<String> practicas = new ArrayList<>();
        List<String> estadisticas = new ArrayList<>();
        List<PartidoPractica> lista = seneca.getPracticas();
        for (int i = 0; i < lista.size(); i++) {
            PartidoPractica p = lista.get(i);
            String id = String.valueOf(i + 1);
            practicas.add(ArchivoTexto.unir(id, p.getDisciplina().getNombre(), p.getJugadores().get(0).getLogin(),
                    p.getJugadores().get(1).getLogin(), p.getFecha(),
                    p.getGanador() == null ? SIN_GANADOR : p.getGanador().getLogin()));
            for (EstadisticaDisciplina e : p.getEstadisticas()) {
                if (e instanceof EstadisticaTenisMesa) {
                    EstadisticaTenisMesa m = (EstadisticaTenisMesa) e;
                    estadisticas.add(ArchivoTexto.unir(id, e.getJugador().getLogin(), TENIS_MESA, m.getSets(), m.getPuntosTotales()));
                } else if (e instanceof EstadisticaTenisPadel) {
                    EstadisticaTenisPadel t = (EstadisticaTenisPadel) e;
                    estadisticas.add(ArchivoTexto.unir(id, e.getJugador().getLogin(), TENIS_PADEL, t.getSets(),
                            t.getGames(), t.getAces(), t.getErroresNoForzados()));
                }
            }
        }
        ArchivoTexto.escribir(carpeta, ARCHIVO_INSCRIPCIONES,
                "# loginSocio;disciplina;nivelInicial(PRINCIPIANTE/INTERMEDIO/AVANZADO);eloInicial;fechaInscripcion", inscripciones);
        ArchivoTexto.escribir(carpeta, ARCHIVO_RESERVAS,
                "# loginSocio;instalacion;inicio(AAAA-MM-DDTHH:mm);fin;numeroJugadores;modalidad", reservas);
        ArchivoTexto.escribir(carpeta, ARCHIVO_PRACTICAS,
                "# id;disciplina;loginJugadorA;loginJugadorB;fecha;loginGanador(o -)", practicas);
        ArchivoTexto.escribir(carpeta, ARCHIVO_ESTADISTICAS,
                "# idPractica;loginSocio;TENIS_PADEL;sets;games;aces;errores | TENIS_MESA;sets;puntos", estadisticas);
    }
}
