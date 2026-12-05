package persistencias;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.io.PrintWriter;

import DeporteConjunto.Categoria;
import DeporteConjunto.ComposicionEquipo;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import Excepciones.PersistenciaException;
import Usuarios.Socio;
import club.Club;

public class PersistenciaDeportes {

    private static final String ARCHIVO_DEPORTES = "deportes.txt";
    private static final String ARCHIVO_CATEGORIAS = "categorias.txt";
    private static final String ARCHIVO_EQUIPOS = "equipos.txt";
    private static final String ARCHIVO_COMPOSICIONES = "composiciones.txt";
    private static final String SEPARADOR = ";";

    public PersistenciaDeportes() {
    }


    public void cargarDeportes(Club seneca, String carpeta) throws IOException, PersistenciaException {
        cargarDeportesConjunto(seneca, carpeta);
        cargarCategorias(seneca, carpeta);
        cargarEquipos(seneca, carpeta);
        cargarComposiciones(seneca, carpeta);
    }

    private void cargarDeportesConjunto(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_DEPORTES;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                String nombre = partes[0];
                int minimoJugadores = Integer.parseInt(partes[1]);
                boolean permiteEmpate = Boolean.parseBoolean(partes[2]);

                DeporteConjunto deporte = new DeporteConjunto(nombre, minimoJugadores, permiteEmpate);
                seneca.agregarDeporte(deporte);

            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
    }


    private void cargarCategorias(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_CATEGORIAS;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                String nombre = partes[0];
                int edadMinima = Integer.parseInt(partes[1]);
                int edadMaxima = Integer.parseInt(partes[2]);
                Categoria cat = new Categoria(nombre, edadMinima, edadMaxima);
                seneca.agregarCategoria(cat);

            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void cargarEquipos(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_EQUIPOS;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                String nombre = partes[0];
                String nombreDeporte = partes[1];
                String nombreCategoria = partes[2];
                int cupoMaximo = Integer.parseInt(partes[3]);
                DeporteConjunto deporte = seneca.buscarDeporte(nombreDeporte);
                Categoria cat = seneca.buscarCategoria(nombreCategoria);

                if (deporte == null){
                    throw new PersistenciaException(nombreDeporte + " no se encontró.");
                }
                else if (cat == null){
                    throw new PersistenciaException(nombreCategoria + " no se encontró.");
                }
                else{
                    Equipo equipo = new Equipo(nombre, deporte, cat, cupoMaximo);
                    equipo.setActivo(Boolean.parseBoolean(ArchivoTexto.columna(partes, 4, "true")));
                    seneca.agregarEquipo(equipo);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void cargarComposiciones(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_COMPOSICIONES;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                String nombreEquipo = partes[0];
                String login = partes[1];
                String posicion = partes[2];
                int numeroCamiseta = Integer.parseInt(partes[3]);

                Equipo equipo = seneca.buscarEquipo(nombreEquipo);
                Socio socio = seneca.buscarSocio(login);
                if (equipo == null){
                    throw new PersistenciaException(nombreEquipo + " no se encontró.");
                }
                else if (socio == null){
                    throw new PersistenciaException(login + " no se encontró ");
                }
                else{
                    equipo.agregarJugador(socio, posicion, numeroCamiseta);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // Guardado (cada linea con las mismas columnas y orden de la carga)
    // ---------------------------------------------------------------

    public void guardarDeportes(Club seneca, String carpeta) throws IOException, PersistenciaException {
        guardarDeportesConjunto(seneca, carpeta);
        guardarCategorias(seneca, carpeta);
        guardarEquipos(seneca, carpeta);
        guardarComposiciones(seneca, carpeta);
    }

    private void guardarDeportesConjunto(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_DEPORTES;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta, StandardCharsets.UTF_8))) {
            escritor.println("# nombre;minimoJugadores;permiteEmpate");
            for (DeporteConjunto d : seneca.getDeportes()) {
                String linea = d.getNombre() + SEPARADOR + d.getNumeroMinimoJugadores() + SEPARADOR + d.permiteEmpate();
                escritor.println(linea);
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void guardarCategorias(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_CATEGORIAS;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta, StandardCharsets.UTF_8))) {
            escritor.println("# nombre;edadMinima;edadMaxima");
            for (Categoria c : seneca.getCategorias()) {
                String linea = c.getNombre() + SEPARADOR + c.getEdadMinima() + SEPARADOR + c.getEdadMaxima();
                escritor.println(linea);
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void guardarEquipos(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_EQUIPOS;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta, StandardCharsets.UTF_8))) {
            escritor.println("# nombre;deporte;categoria;cupoMaximo;activo");
            for (Equipo e : seneca.getEquipos()) {
                String linea = e.getNombre() + SEPARADOR + e.getDeporte().getNombre() + SEPARADOR + e.getCategoria().getNombre() + SEPARADOR + e.getCupoMaximo() + SEPARADOR + e.isActivo();
                escritor.println(linea);
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void guardarComposiciones(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_COMPOSICIONES;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta, StandardCharsets.UTF_8))) {
            escritor.println("# equipo;loginSocio;posicion;numeroCamiseta");
            for (Equipo e : seneca.getEquipos()) {
                for (ComposicionEquipo c : e.getComposicion()) {
                    String linea = e.getNombre() + SEPARADOR + c.getJugador().getLogin() + SEPARADOR + c.getPosicion() + SEPARADOR + c.getNumeroCamiseta();
                    escritor.println(linea);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }
}