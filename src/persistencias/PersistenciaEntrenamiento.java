package persistencias;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import DeporteIndividual.Instalacion;
import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Excepciones.ClubException;
import Excepciones.PersistenciaException;
import Usuarios.Entrenador;
import Usuarios.Socio;
import Usuarios.Usuario;
import club.Club;

public class PersistenciaEntrenamiento {

    private static final String ARCHIVO_SESIONES = "sesiones.txt";
    private static final String ARCHIVO_CONVOCADOS = "convocados.txt";
    private static final String ARCHIVO_ASISTENCIAS = "asistencias.txt";
    private static final String SEPARADOR = ";";
    private static final int SIN_NOTA = -1;

    public PersistenciaEntrenamiento() {
    }

    public void cargarEntrenamientos(Club seneca, String carpeta) throws IOException, PersistenciaException {
        Map<String, SesionesEntrenamiento> sesionesPorId = cargarSesiones(seneca, carpeta);
        cargarConvocados(seneca, carpeta, sesionesPorId);
        cargarAsistencias(seneca, carpeta, sesionesPorId);
    }

    private Map<String, SesionesEntrenamiento> cargarSesiones(Club seneca, String carpeta)
            throws IOException, PersistenciaException {
        Map<String, SesionesEntrenamiento> sesionesPorId = new HashMap<>();
        String ruta = carpeta + "/" + ARCHIVO_SESIONES;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                String id = partes[0];
                LocalDate fecha = LocalDate.parse(partes[1]);
                LocalTime hora = LocalTime.parse(partes[2]);
                int duracion = Integer.parseInt(partes[3]);

                Usuario usuario = seneca.buscarUsuario(partes[4]);
                if (!(usuario instanceof Entrenador)) {
                    throw new PersistenciaException(ARCHIVO_SESIONES + ": " + partes[4] + " no es un entrenador");
                }
                Instalacion instalacion = seneca.buscarInstalacion(partes[5]);
                if (instalacion == null) {
                    throw new PersistenciaException(ARCHIVO_SESIONES + ": no existe la instalacion " + partes[5]);
                }

                try {

                    SesionesEntrenamiento sesion = ((Entrenador) usuario).programarSesion(fecha, hora, duracion, instalacion);
                    seneca.agregarSesion(sesion);
                    sesionesPorId.put(id, sesion);
                } catch (ClubException e) {
                    throw new PersistenciaException(ARCHIVO_SESIONES + ", sesion " + id + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
        return sesionesPorId;
    }


    private void cargarConvocados(Club seneca, String carpeta, Map<String, SesionesEntrenamiento> sesionesPorId)
            throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_CONVOCADOS;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                SesionesEntrenamiento sesion = buscarSesion(sesionesPorId, partes[0], ARCHIVO_CONVOCADOS);
                Socio socio = buscarSocio(seneca, partes[1], ARCHIVO_CONVOCADOS);
                try {
                    sesion.convocar(socio);
                } catch (ClubException e) {
                    throw new PersistenciaException(ARCHIVO_CONVOCADOS + ", sesion " + partes[0] + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void cargarAsistencias(Club seneca, String carpeta, Map<String, SesionesEntrenamiento> sesionesPorId)
            throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_ASISTENCIAS;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                SesionesEntrenamiento sesion = buscarSesion(sesionesPorId, partes[0], ARCHIVO_ASISTENCIAS);
                Socio socio = buscarSocio(seneca, partes[1], ARCHIVO_ASISTENCIAS);
                String estado = partes[2];
                int nota = Integer.parseInt(partes[3]);
                String comentario = partes[4];
                try {
                    if (nota == SIN_NOTA) {
                        sesion.registrarAsistencia(socio, estado);
                    } else {
                        sesion.registrarAsistencia(socio, estado, nota, comentario);
                    }
                } catch (ClubException e) {
                    throw new PersistenciaException(ARCHIVO_ASISTENCIAS + ", sesion " + partes[0] + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private SesionesEntrenamiento buscarSesion(Map<String, SesionesEntrenamiento> sesionesPorId, String id, String archivo)
            throws PersistenciaException {
        SesionesEntrenamiento sesion = sesionesPorId.get(id);
        if (sesion == null) {
            throw new PersistenciaException(archivo + ": no existe la sesion con id " + id);
        }
        return sesion;
    }

    private Socio buscarSocio(Club seneca, String login, String archivo) throws PersistenciaException {
        Socio socio = seneca.buscarSocio(login);
        if (socio == null) {
            throw new PersistenciaException(archivo + ": no existe el socio " + login);
        }
        return socio;
    }

    // ---------------------------------------------------------------
    // Guardado: el id de cada sesion es su posicion en la lista del club + 1
    // ---------------------------------------------------------------

    public void guardarEntrenamientos(Club seneca, String carpeta) throws IOException, PersistenciaException {
        List<SesionesEntrenamiento> sesiones = seneca.getSesiones();
        guardarSesiones(sesiones, carpeta);
        guardarConvocados(sesiones, carpeta);
        guardarAsistencias(sesiones, carpeta);
    }

    private void guardarSesiones(List<SesionesEntrenamiento> sesiones, String carpeta)
            throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_SESIONES;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta, StandardCharsets.UTF_8))) {
            escritor.println("# id;fecha;hora;duracionMinutos;loginEntrenador;instalacion");
            for (int i = 0; i < sesiones.size(); i++) {
                SesionesEntrenamiento s = sesiones.get(i);
                escritor.println((i + 1) + SEPARADOR + s.getFecha() + SEPARADOR + s.getHora()
                        + SEPARADOR + s.getDuracion() + SEPARADOR + s.getEntrenador().getLogin()
                        + SEPARADOR + s.getInstalacion().getNombre());
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void guardarConvocados(List<SesionesEntrenamiento> sesiones, String carpeta)
            throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_CONVOCADOS;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta, StandardCharsets.UTF_8))) {
            escritor.println("# idSesion;loginSocio");
            for (int i = 0; i < sesiones.size(); i++) {
                for (Socio s : sesiones.get(i).getJugConvocados()) {
                    escritor.println((i + 1) + SEPARADOR + s.getLogin());
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void guardarAsistencias(List<SesionesEntrenamiento> sesiones, String carpeta)
            throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_ASISTENCIAS;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta, StandardCharsets.UTF_8))) {
            escritor.println("# idSesion;loginSocio;estado(ASISTIO/FALLO);nota(-1 si no hay);comentario");
            for (int i = 0; i < sesiones.size(); i++) {
                for (Asistencia a : sesiones.get(i).getAsistencias()) {
                    String nota = a.tieneEvaluacion() ? String.valueOf(a.getNota()) : String.valueOf(SIN_NOTA);
                    String comentario = (a.tieneEvaluacion() && a.getComentario() != null) ? a.getComentario() : "";
                    escritor.println((i + 1) + SEPARADOR + a.getSocio().getLogin()
                            + SEPARADOR + a.getEstado().toUpperCase() + SEPARADOR + nota + SEPARADOR + comentario);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }
}