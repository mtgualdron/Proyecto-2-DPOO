package persistencias;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.io.PrintWriter;

import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.Instalacion;
import Excepciones.ClubException;
import Excepciones.PersistenciaException;
import club.Club;

public class PersistenciaInstalaciones {

    private static final String ARCHIVO_DISCIPLINAS = "disciplinas.txt";
    private static final String ARCHIVO_INSTALACIONES = "instalaciones.txt";
    private static final String SEPARADOR = ";";
    private static final String SIN_DISCIPLINA = "-";

    public PersistenciaInstalaciones() {
    }


    public void cargarInstalaciones(Club seneca, String carpeta) throws IOException, PersistenciaException {
        cargarDisciplinas(seneca, carpeta);
        cargarListaInstalaciones(seneca, carpeta);
    }
    private void cargarDisciplinas(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_DISCIPLINAS;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                seneca.agregarDisciplina(new DisciplinaIndividual(partes[0], Integer.parseInt(partes[1])));
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void cargarListaInstalaciones(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_INSTALACIONES;
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                Instalacion instalacion = new Instalacion(partes[0], partes[1],
                        Integer.parseInt(partes[2]), Boolean.parseBoolean(partes[3]));
                seneca.agregarInstalacion(instalacion);

                String nombreDisciplina = partes[4];
                if (!SIN_DISCIPLINA.equals(nombreDisciplina)) {
                    DisciplinaIndividual disciplina = seneca.buscarDisciplina(nombreDisciplina);
                    if (disciplina == null) {
                        throw new PersistenciaException(ARCHIVO_INSTALACIONES + ": no existe la disciplina " + nombreDisciplina);
                    }
                    try {
                        disciplina.agregarInstalacion(instalacion);
                    } catch (ClubException e) {
                        throw new PersistenciaException(ARCHIVO_INSTALACIONES + ": " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo cargar " + ruta + ". Error: " + e.getMessage());
        }
    }


    public void guardarInstalaciones(Club seneca, String carpeta) throws IOException, PersistenciaException {
        guardarDisciplinas(seneca, carpeta);
        guardarListaInstalaciones(seneca, carpeta);
    }

    private void guardarDisciplinas(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_DISCIPLINAS;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta, StandardCharsets.UTF_8))) {
            escritor.println("# nombre;maxInstalacionesSimultaneas");
            for (DisciplinaIndividual d : seneca.getDisciplinas()) {
                escritor.println(d.getNombre() + SEPARADOR + d.getMaxInstalacionesSimultaneas());
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private void guardarListaInstalaciones(Club seneca, String carpeta) throws IOException, PersistenciaException {
        String ruta = carpeta + "/" + ARCHIVO_INSTALACIONES;
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta, StandardCharsets.UTF_8))) {
            escritor.println("# nombre;tipo;capacidad;techada;disciplina(o -)");
            for (Instalacion i : seneca.getInstalaciones()) {
                escritor.println(i.getNombre() + SEPARADOR + i.getTipo() + SEPARADOR + i.getCapacidad()
                        + SEPARADOR + i.isTechada() + SEPARADOR + nombreDisciplinaDe(seneca, i));
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + ruta + ". Error: " + e.getMessage());
        }
    }

    private String nombreDisciplinaDe(Club seneca, Instalacion instalacion) {
        for (DisciplinaIndividual d : seneca.getDisciplinas()) {
            if (d.tieneInstalacion(instalacion)) {
                return d.getNombre();
            }
        }
        return SIN_DISCIPLINA;
    }
}