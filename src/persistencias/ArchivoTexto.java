package persistencias;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import Excepciones.PersistenciaException;

public final class ArchivoTexto {

    public static final String SEPARADOR = ";";

    private ArchivoTexto() {
    }

    public static List<String[]> leer(String carpeta, String archivo) throws PersistenciaException {
        Path ruta = Paths.get(carpeta, archivo);
        List<String[]> filas = new ArrayList<>();
        if (!Files.exists(ruta)) {
            return filas;
        }
        try (BufferedReader reader = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                filas.add(linea.split(SEPARADOR, -1));
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + ruta + ". Error: " + e.getMessage());
        }
        return filas;
    }

    public static void escribir(String carpeta, String archivo, String encabezado, List<String> lineas)
            throws PersistenciaException {
        Path ruta = Paths.get(carpeta, archivo);
        try (BufferedWriter writer = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)) {
            if (encabezado != null) {
                writer.write(encabezado);
                writer.newLine();
            }
            for (String linea : lineas) {
                writer.write(linea);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo escribir " + ruta + ". Error: " + e.getMessage());
        }
    }

    public static String unir(Object... valores) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < valores.length; i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            sb.append(valores[i] == null ? "" : String.valueOf(valores[i]).replace(SEPARADOR, ","));
        }
        return sb.toString();
    }

    public static String columna(String[] partes, int indice, String porDefecto) {
        return partes.length > indice && !partes[indice].isBlank() ? partes[indice].trim() : porDefecto;
    }
}
