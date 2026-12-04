package persistencias;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import DeporteConjunto.Equipo;
import Excepciones.ClubException;
import Excepciones.PersistenciaException;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaPartido;
import Partidos.Partido;
import Partidos.PartidoInterno;
import Usuarios.Socio;
import club.Club;

public class PersistenciaPartidos {

    private static final String ARCHIVO_PARTIDOS = "partidos.txt";
    private static final String ARCHIVO_JUGADORES = "partido_jugadores.txt";
    private static final String ARCHIVO_ESTADISTICAS = "estadisticas.txt";
    private static final String SEPARADOR = ";";
    private static final String TIPO_INTERNO = "INTERNO";
    private static final String TIPO_FUTBOL = "FUTBOL";

    public PersistenciaPartidos() {
    }

    public void cargarPartidos(Club seneca, String carpeta) throws IOException, PersistenciaException {
        Map<String, PartidoInterno> partidosPorId = cargarListaPartidos(seneca, carpeta);
        cargarJugadores(seneca, carpeta, partidosPorId);
        cargarEstadisticas(seneca, carpeta, partidosPorId);
    }
    private Map<String, PartidoInterno> cargarListaPartidos(Club seneca, String carpeta)
            throws IOException, PersistenciaException {
        Map<String, PartidoInterno> partidosPorId = new HashMap<>();
        String ruta = carpeta + "/" + ARCHIVO_PARTIDOS;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                String id = partes[0];
                if (!TIPO_INTERNO.equalsIgnoreCase(partes[1])) {
                    throw new PersistenciaException(ARCHIVO_PARTIDOS + ": tipo de partido no soportado: " + partes[1]);
                }
                Date fecha = fechaDesdeTexto(partes[2]);
                Equipo local = seneca.buscarEquipo(partes[3]);
                Equipo visitante = seneca.buscarEquipo(partes[4]);
                if (local == null) {
                    throw new PersistenciaException(ARCHIVO_PARTIDOS + ": no existe el equipo " + partes[3]);
                }
                if (visitante == null) {
                    throw new PersistenciaException(ARCHIVO_PARTIDOS + ": no existe el equipo " + partes[4]);
                }

                List<Equipo> equipos = new ArrayList<>();
                equipos.add(local);
                equipos.add(visitante);
                PartidoInterno partido = new PartidoInterno(fecha, local.getDeporte(), equipos);
                partido.registrarMarcador(Integer.parseInt(partes[5]), Integer.parseInt(partes[6]));

                local.registrarPartidoJugado(partido);
                visitante.registrarPartidoJugado(partido);
                seneca.agregarPartido(partido);
                partidosPorId.put(id, partido);
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
        return partidosPorId;
    }

    private void cargarJugadores(Club seneca, String carpeta, Map<String, PartidoInterno> partidosPorId)
            throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_JUGADORES;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                PartidoInterno partido = buscarPartido(partidosPorId, partes[0], ARCHIVO_JUGADORES);
                Socio socio = buscarSocio(seneca, partes[1], ARCHIVO_JUGADORES);
                partido.agregarParticipante(socio);
                socio.registrarPartido(partido);
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void cargarEstadisticas(Club seneca, String carpeta, Map<String, PartidoInterno> partidosPorId)
            throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_ESTADISTICAS;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = reader.readLine()) != null) {
                numeroLinea++;
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                PartidoInterno partido = buscarPartido(partidosPorId, partes[0], ARCHIVO_ESTADISTICAS);
                Socio socio = buscarSocio(seneca, partes[1], ARCHIVO_ESTADISTICAS);
                if (!TIPO_FUTBOL.equalsIgnoreCase(partes[2])) {
                    throw new PersistenciaException(ARCHIVO_ESTADISTICAS + ", linea " + numeroLinea
                            + ": tipo de estadistica no soportado: " + partes[2]);
                }
                int goles = Integer.parseInt(partes[3]);
                int asistencias = Integer.parseInt(partes[4]);
                int amarillas = Integer.parseInt(partes[5]);
                boolean roja = Boolean.parseBoolean(partes[6]);
                try {
                    partido.registrarEstadistica(new EstadisticaFutbol(socio, goles, asistencias, amarillas, roja, partido));
                } catch (ClubException | IllegalArgumentException e) {
                    throw new PersistenciaException(ARCHIVO_ESTADISTICAS + ", linea " + numeroLinea + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private PartidoInterno buscarPartido(Map<String, PartidoInterno> partidosPorId, String id, String archivo)
            throws PersistenciaException {
        PartidoInterno partido = partidosPorId.get(id);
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


    public void guardarPartidos(Club seneca, String carpeta) throws IOException, PersistenciaException {
        List<PartidoInterno> internos = new ArrayList<>();
        for (Partido p : seneca.getPartidos()) {
            if (p instanceof PartidoInterno) {
                internos.add((PartidoInterno) p);
            }
        }
        guardarListaPartidos(internos, carpeta);
        guardarJugadores(internos, carpeta);
        guardarEstadisticas(internos, carpeta);
    }

    private void guardarListaPartidos(List<PartidoInterno> internos, String carpeta)
            throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_PARTIDOS;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta))) {
            escritor.println("# id;tipo;fecha(AAAA-MM-DD);equipoLocal;equipoVisitante;marcadorLocal;marcadorVisitante");
            for (int i = 0; i < internos.size(); i++) {
                PartidoInterno p = internos.get(i);
                Equipo local = p.getEquiposParticipantes().get(0);
                Equipo visitante = p.getEquiposParticipantes().get(1);
                escritor.println((i + 1) + SEPARADOR + TIPO_INTERNO + SEPARADOR + textoDesdeFecha(p.getFecha())
                        + SEPARADOR + local.getNombre() + SEPARADOR + visitante.getNombre()
                        + SEPARADOR + p.getMarcadorLocal() + SEPARADOR + p.getMarcadorVisitante());
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void guardarJugadores(List<PartidoInterno> internos, String carpeta)
            throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_JUGADORES;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta))) {
            escritor.println("# idPartido;loginSocio");
            for (int i = 0; i < internos.size(); i++) {
                for (Socio s : internos.get(i).getParticipantes()) {
                    escritor.println((i + 1) + SEPARADOR + s.getLogin());
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void guardarEstadisticas(List<PartidoInterno> internos, String carpeta)
            throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_ESTADISTICAS;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta))) {
            escritor.println("# idPartido;loginSocio;FUTBOL;goles;asistencias;amarillas;roja");
            for (int i = 0; i < internos.size(); i++) {
                PartidoInterno p = internos.get(i);
                for (Socio s : p.getParticipantes()) {
                    EstadisticaPartido e = p.getEstadistica(s);
                    if (e instanceof EstadisticaFutbol) {
                        EstadisticaFutbol f = (EstadisticaFutbol) e;
                        escritor.println((i + 1) + SEPARADOR + s.getLogin() + SEPARADOR + TIPO_FUTBOL
                                + SEPARADOR + f.getGoles() + SEPARADOR + f.getAsistencias()
                                + SEPARADOR + f.getTarjetasAmarillas() + SEPARADOR + f.isTarjetasRojas());
                    }
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private Date fechaDesdeTexto(String texto) {
        return Date.from(LocalDate.parse(texto).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private String textoDesdeFecha(Date fecha) {
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().toString();
    }
}