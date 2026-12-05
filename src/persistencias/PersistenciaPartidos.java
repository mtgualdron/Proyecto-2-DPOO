package persistencias;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import Competencias.Competencia;
import Competencias.EquipoExterno;
import DeporteConjunto.Equipo;
import Excepciones.ClubException;
import Excepciones.PersistenciaException;
import Partidos.EstadisticaBaloncesto;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaPartido;
import Partidos.EstadisticaVoleibol;
import Partidos.Partido;
import Partidos.PartidoCompetencia;
import Partidos.PartidoInterno;
import Usuarios.Socio;
import club.Club;

public class PersistenciaPartidos {

    private static final String ARCHIVO_PARTIDOS = "partidos.txt";
    private static final String ARCHIVO_JUGADORES = "partido_jugadores.txt";
    private static final String ARCHIVO_ESTADISTICAS = "estadisticas.txt";
    private static final String TIPO_FUTBOL = "FUTBOL";
    private static final String TIPO_BALONCESTO = "BALONCESTO";
    private static final String TIPO_VOLEIBOL = "VOLEIBOL";
    private static final String LOCAL = "LOCAL";

    public void cargarPartidos(Club seneca, String carpeta) throws PersistenciaException {
        Map<String, Partido> partidosPorId = cargarListaPartidos(seneca, carpeta);
        cargarJugadores(seneca, carpeta, partidosPorId);
        cargarEstadisticas(seneca, carpeta, partidosPorId);
    }

    private Map<String, Partido> cargarListaPartidos(Club seneca, String carpeta) throws PersistenciaException {
        Map<String, Partido> partidosPorId = new HashMap<>();
        for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_PARTIDOS)) {
            String id = p[0];
            try {
                Partido partido;
                if (PartidoInterno.TIPO.equalsIgnoreCase(p[1])) {
                    partido = cargarInterno(seneca, p);
                } else if (PartidoCompetencia.TIPO.equalsIgnoreCase(p[1])) {
                    partido = cargarCompetencia(seneca, p);
                } else {
                    throw new PersistenciaException(ARCHIVO_PARTIDOS + ": tipo de partido no soportado: " + p[1]);
                }
                seneca.agregarPartido(partido);
                partidosPorId.put(id, partido);
            } catch (ClubException | IllegalArgumentException e) {
                throw new PersistenciaException(ARCHIVO_PARTIDOS + ", partido " + id + ": " + e.getMessage());
            }
        }
        return partidosPorId;
    }

    private PartidoInterno cargarInterno(Club seneca, String[] p) throws PersistenciaException {
        Equipo local = buscarEquipo(seneca, p[3]);
        Equipo visitante = buscarEquipo(seneca, p[4]);
        List<Equipo> equipos = new ArrayList<>();
        equipos.add(local);
        equipos.add(visitante);
        PartidoInterno partido = new PartidoInterno(fechaDesdeTexto(p[2]), local.getDeporte(), equipos);
        partido.registrarMarcador(Integer.parseInt(p[5]), Integer.parseInt(p[6]));
        local.registrarPartidoJugado(partido);
        visitante.registrarPartidoJugado(partido);
        return partido;
    }

    private PartidoCompetencia cargarCompetencia(Club seneca, String[] p) throws PersistenciaException {
        Equipo equipo = buscarEquipo(seneca, p[3]);
        Competencia competencia = seneca.buscarCompetencia(p[4]);
        if (competencia == null) {
            throw new PersistenciaException("no existe la competencia " + p[4]);
        }
        EquipoExterno rival = competencia.buscarEquipoExterno(p[5]);
        if (rival == null) {
            throw new PersistenciaException("no existe el equipo externo " + p[5] + " en " + p[4]);
        }
        boolean clubEsLocal = LOCAL.equalsIgnoreCase(p[8]);
        PartidoCompetencia partido = new PartidoCompetencia(fechaDesdeTexto(p[2]), equipo, rival, competencia,
                ArchivoTexto.columna(p, 9, ""), clubEsLocal);
        partido.registrarMarcadorClub(Integer.parseInt(p[6]), Integer.parseInt(p[7]));
        equipo.registrarPartidoJugado(partido);
        competencia.registrarPartido(partido);
        return partido;
    }

    private void cargarJugadores(Club seneca, String carpeta, Map<String, Partido> partidosPorId)
            throws PersistenciaException {
        for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_JUGADORES)) {
            Partido partido = buscarPartido(partidosPorId, p[0], ARCHIVO_JUGADORES);
            Socio socio = buscarSocio(seneca, p[1], ARCHIVO_JUGADORES);
            partido.agregarParticipante(socio);
            socio.registrarPartido(partido);
        }
    }

    private void cargarEstadisticas(Club seneca, String carpeta, Map<String, Partido> partidosPorId)
            throws PersistenciaException {
        int numero = 0;
        for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_ESTADISTICAS)) {
            numero++;
            Partido partido = buscarPartido(partidosPorId, p[0], ARCHIVO_ESTADISTICAS);
            Socio socio = buscarSocio(seneca, p[1], ARCHIVO_ESTADISTICAS);
            try {
                EstadisticaPartido estadistica;
                if (TIPO_FUTBOL.equalsIgnoreCase(p[2])) {
                    estadistica = new EstadisticaFutbol(socio, Integer.parseInt(p[3]), Integer.parseInt(p[4]),
                            Integer.parseInt(p[5]), Boolean.parseBoolean(p[6]), partido);
                } else if (TIPO_BALONCESTO.equalsIgnoreCase(p[2])) {
                    estadistica = new EstadisticaBaloncesto(socio, partido, Integer.parseInt(p[3]), Integer.parseInt(p[4]));
                } else if (TIPO_VOLEIBOL.equalsIgnoreCase(p[2])) {
                    estadistica = new EstadisticaVoleibol(socio, Integer.parseInt(p[3]), Integer.parseInt(p[4]), partido);
                } else {
                    throw new PersistenciaException(ARCHIVO_ESTADISTICAS + ", registro " + numero
                            + ": tipo de estadística no soportado: " + p[2]);
                }
                partido.registrarEstadistica(estadistica);
            } catch (ClubException | IllegalArgumentException e) {
                throw new PersistenciaException(ARCHIVO_ESTADISTICAS + ", registro " + numero + ": " + e.getMessage());
            }
        }
    }

    private Equipo buscarEquipo(Club seneca, String nombre) throws PersistenciaException {
        Equipo equipo = seneca.buscarEquipo(nombre);
        if (equipo == null) {
            throw new PersistenciaException("no existe el equipo " + nombre);
        }
        return equipo;
    }

    private Partido buscarPartido(Map<String, Partido> partidosPorId, String id, String archivo)
            throws PersistenciaException {
        Partido partido = partidosPorId.get(id);
        if (partido == null) {
            throw new PersistenciaException(archivo + ": no existe el partido con id " + id);
        }
        return partido;
    }

    private Socio buscarSocio(Club seneca, String login, String archivo) throws PersistenciaException {
        Socio socio = seneca.buscarSocio(login);
        if (socio == null) {
            throw new PersistenciaException(archivo + ": no existe el socio " + login);
        }
        return socio;
    }

    public void guardarPartidos(Club seneca, String carpeta) throws PersistenciaException {
        List<String> partidos = new ArrayList<>();
        List<String> jugadores = new ArrayList<>();
        List<String> estadisticas = new ArrayList<>();
        List<Partido> lista = seneca.getPartidos();
        for (int i = 0; i < lista.size(); i++) {
            Partido p = lista.get(i);
            String id = String.valueOf(i + 1);
            partidos.add(lineaPartido(id, p));
            for (Socio s : p.getParticipantes()) {
                jugadores.add(ArchivoTexto.unir(id, s.getLogin()));
                EstadisticaPartido e = p.getEstadistica(s);
                if (e != null) {
                    estadisticas.add(lineaEstadistica(id, s, e));
                }
            }
        }
        ArchivoTexto.escribir(carpeta, ARCHIVO_PARTIDOS,
                "# id;INTERNO;fecha;equipoLocal;equipoVisitante;marcadorLocal;marcadorVisitante"
                        + " | id;COMPETENCIA;fecha;equipoClub;competencia;equipoExterno;golesClub;golesRival;LOCAL/VISITANTE;escenario",
                partidos);
        ArchivoTexto.escribir(carpeta, ARCHIVO_JUGADORES, "# idPartido;loginSocio", jugadores);
        ArchivoTexto.escribir(carpeta, ARCHIVO_ESTADISTICAS,
                "# idPartido;loginSocio;FUTBOL;goles;asistencias;amarillas;roja | BALONCESTO;puntos;rebotes | VOLEIBOL;aces;bloqueos",
                estadisticas);
    }

    private String lineaPartido(String id, Partido p) {
        String fecha = p.getFechaLocal().toString();
        if (p instanceof PartidoCompetencia) {
            PartidoCompetencia c = (PartidoCompetencia) p;
            return ArchivoTexto.unir(id, PartidoCompetencia.TIPO, fecha, c.getEquipoClub().getNombre(),
                    c.getCompetencia().getNombre(), c.getEquipoExterno().getNombre(),
                    c.golesAFavor(c.getEquipoClub()), c.golesEnContra(c.getEquipoClub()),
                    c.isClubEsLocal() ? LOCAL : "VISITANTE", c.getEscenario());
        }
        PartidoInterno interno = (PartidoInterno) p;
        return ArchivoTexto.unir(id, PartidoInterno.TIPO, fecha, interno.getLocal().getNombre(),
                interno.getVisitante().getNombre(), p.getMarcadorLocal(), p.getMarcadorVisitante());
    }

    private String lineaEstadistica(String id, Socio s, EstadisticaPartido e) {
        if (e instanceof EstadisticaBaloncesto) {
            EstadisticaBaloncesto b = (EstadisticaBaloncesto) e;
            return ArchivoTexto.unir(id, s.getLogin(), TIPO_BALONCESTO, b.getPuntos(), b.getRebotes());
        }
        if (e instanceof EstadisticaVoleibol) {
            EstadisticaVoleibol v = (EstadisticaVoleibol) e;
            return ArchivoTexto.unir(id, s.getLogin(), TIPO_VOLEIBOL, v.getAces(), v.getBloques());
        }
        EstadisticaFutbol f = (EstadisticaFutbol) e;
        return ArchivoTexto.unir(id, s.getLogin(), TIPO_FUTBOL, f.getGoles(), f.getAsistencias(),
                f.getTarjetasAmarillas(), f.isTarjetasRojas());
    }

    private Date fechaDesdeTexto(String texto) {
        return Date.from(LocalDate.parse(texto).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
