package reportes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DatosGrafica {

    private final List<String> categorias;
    private final Map<String, List<Double>> series;

    public DatosGrafica(List<String> categorias) {
        this.categorias = new ArrayList<>(categorias);
        this.series = new LinkedHashMap<>();
    }

    public void agregarSerie(String nombre, List<Double> valores) {
        if (valores.size() != categorias.size()) {
            throw new IllegalArgumentException("La serie " + nombre + " debe tener un valor por categoría.");
        }
        series.put(nombre, new ArrayList<>(valores));
    }

    public List<String> getCategorias() {
        return Collections.unmodifiableList(categorias);
    }

    public List<String> getNombresSeries() {
        return new ArrayList<>(series.keySet());
    }

    public List<Double> getSerie(String nombre) {
        List<Double> serie = series.get(nombre);
        return serie == null ? Collections.emptyList() : Collections.unmodifiableList(serie);
    }

    public double getValor(String serie, int indice) {
        return getSerie(serie).get(indice);
    }

    public double getTotal(String serie) {
        double total = 0;
        for (Double v : getSerie(serie)) {
            if (v != null && !v.isNaN()) {
                total += v;
            }
        }
        return total;
    }

    public double getMaximo() {
        double max = 0;
        for (List<Double> valores : series.values()) {
            for (Double v : valores) {
                if (v != null && !v.isNaN()) {
                    max = Math.max(max, v);
                }
            }
        }
        return max;
    }

    public double getMinimo() {
        double min = Double.MAX_VALUE;
        for (List<Double> valores : series.values()) {
            for (Double v : valores) {
                if (v != null && !v.isNaN()) {
                    min = Math.min(min, v);
                }
            }
        }
        return min == Double.MAX_VALUE ? 0 : min;
    }

    public boolean estaVacia() {
        if (categorias.isEmpty() || series.isEmpty()) {
            return true;
        }
        for (List<Double> valores : series.values()) {
            for (Double v : valores) {
                if (v != null && !v.isNaN() && v != 0) {
                    return false;
                }
            }
        }
        return true;
    }
}
