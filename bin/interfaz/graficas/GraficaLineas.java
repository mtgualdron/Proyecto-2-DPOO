package interfaz.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import interfaz.componentes.Estilo;
import reportes.DatosGrafica;

public class GraficaLineas extends Grafica {

    private DatosGrafica datos;
    private final Map<String, Color> colores;
    private Function<Double, String> formatoEje;
    private Function<Double, String> formatoValor;
    private Double minimoFijo;
    private Double maximoFijo;
    private boolean enteros;

    public GraficaLineas(String titulo) {
        super(titulo);
        this.colores = new HashMap<>();
        this.formatoEje = Estilo::numero;
        this.formatoValor = Estilo::numero;
    }

    public void setDatos(DatosGrafica datos) {
        this.datos = datos;
        repaint();
    }

    public void setColor(String serie, Color color) {
        colores.put(serie, color);
    }

    public void limpiarColores() {
        colores.clear();
    }

    public void setFormatos(Function<Double, String> eje, Function<Double, String> valor) {
        this.formatoEje = eje;
        this.formatoValor = valor;
    }

    public void setRangoY(Double minimo, Double maximo) {
        this.minimoFijo = minimo;
        this.maximoFijo = maximo;
    }

    public void setEnteros(boolean enteros) {
        this.enteros = enteros;
    }

    private Color colorDe(int indice, String serie) {
        Color c = colores.get(serie);
        return c != null ? c : Paleta.serie(indice);
    }

    @Override
    protected boolean sinDatos() {
        if (datos == null || datos.getCategorias().isEmpty()) {
            return true;
        }
        for (String s : datos.getNombresSeries()) {
            for (Double v : datos.getSerie(s)) {
                if (v != null && !v.isNaN()) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    protected void dibujarContenido(Graphics2D g, Rectangle area) {
        List<String> series = datos.getNombresSeries();
        List<String> categorias = datos.getCategorias();
        List<Color> listaColores = new ArrayList<>();
        for (int j = 0; j < series.size(); j++) {
            listaColores.add(colorDe(j, series.get(j)));
        }
        int altoLeyenda = series.size() >= 2 ? dibujarLeyenda(g, series, listaColores, area.x, area.y, area.width) + 10 : 0;
        Rectangle zona = new Rectangle(area.x, area.y + altoLeyenda, area.width, area.height - altoLeyenda);

        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (String s : series) {
            for (Double v : datos.getSerie(s)) {
                if (v != null && !v.isNaN()) {
                    min = Math.min(min, v);
                    max = Math.max(max, v);
                }
            }
        }
        double holgura = Math.max((max - min) * 0.08, 1);
        double desde = minimoFijo != null ? minimoFijo : min - holgura;
        double hasta = maximoFijo != null ? maximoFijo : max + holgura;
        double[] marcas = ticks(desde, hasta, 5, enteros);
        if (minimoFijo != null) {
            marcas[0] = Math.min(marcas[0], minimoFijo);
        }
        double ejeMin = marcas[0];
        double ejeMax = marcas[marcas.length - 1];

        boolean etiquetasDirectas = series.size() >= 2 && series.size() <= 4;
        g.setFont(Estilo.PEQUENA);
        FontMetrics fm = g.getFontMetrics();
        int reservaDerecha = 12;
        if (etiquetasDirectas) {
            for (String s : series) {
                reservaDerecha = Math.max(reservaDerecha, fm.stringWidth(s) + 14);
            }
        }
        Rectangle plot = reservarEjes(g, zona, marcas, formatoEje, reservaDerecha);
        dibujarEjeY(g, zona, plot, marcas, formatoEje);

        int n = categorias.size();
        double[] xs = new double[n];
        int interior = 10;
        for (int i = 0; i < n; i++) {
            xs[i] = n == 1 ? plot.x + plot.width / 2.0 : plot.x + interior + i * (plot.width - 2.0 * interior) / (n - 1);
        }

        int anchoEtiqueta = 0;
        for (String c : categorias) {
            anchoEtiqueta = Math.max(anchoEtiqueta, fm.stringWidth(c));
        }
        double separacion = n <= 1 ? plot.width : (plot.width - 2.0 * interior) / (n - 1);
        int salto = Math.max(1, (int) Math.ceil((anchoEtiqueta + 10) / Math.max(1, separacion)));
        g.setColor(Estilo.TEXTO_SECUNDARIO);
        int base = plot.y + plot.height;
        for (int i = 0; i < n; i += salto) {
            String c = categorias.get(i);
            g.drawString(c, (int) (xs[i] - fm.stringWidth(c) / 2.0), base + fm.getAscent() + 6);
        }

        for (int i = 0; i < n; i++) {
            double izquierda = i == 0 ? plot.x : (xs[i - 1] + xs[i]) / 2;
            double derecha = i == n - 1 ? plot.x + plot.width : (xs[i] + xs[i + 1]) / 2;
            String[] lineas = new String[series.size()];
            for (int j = 0; j < series.size(); j++) {
                double v = datos.getValor(series.get(j), i);
                lineas[j] = series.get(j) + ": " + (Double.isNaN(v) ? "sin datos" : formatoValor.apply(v));
            }
            registrarRegion(new Rectangle((int) izquierda, plot.y, (int) Math.ceil(derecha - izquierda), plot.height),
                    html(categorias.get(i), lineas), i);
            if (esActiva(i)) {
                g.setColor(Paleta.GUIA);
                g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{3f, 3f}, 0f));
                g.drawLine((int) xs[i], plot.y, (int) xs[i], base);
            }
        }

        boolean marcadores = n <= 24;
        for (int j = 0; j < series.size(); j++) {
            String nombre = series.get(j);
            Color color = listaColores.get(j);
            Path2D.Double camino = new Path2D.Double();
            boolean abierto = false;
            int ultimo = -1;
            for (int i = 0; i < n; i++) {
                double v = datos.getValor(nombre, i);
                if (Double.isNaN(v)) {
                    abierto = false;
                    continue;
                }
                double y = aPixelY(v, ejeMin, ejeMax, plot);
                if (abierto) {
                    camino.lineTo(xs[i], y);
                } else {
                    camino.moveTo(xs[i], y);
                    abierto = true;
                }
                ultimo = i;
            }
            g.setColor(color);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(camino);
            for (int i = 0; i < n; i++) {
                double v = datos.getValor(nombre, i);
                if (Double.isNaN(v) || !(marcadores || esActiva(i) || i == ultimo)) {
                    continue;
                }
                double y = aPixelY(v, ejeMin, ejeMax, plot);
                double r = esActiva(i) ? 5.5 : 4;
                g.setColor(getBackground());
                g.fill(new Ellipse2D.Double(xs[i] - r - 2, y - r - 2, 2 * r + 4, 2 * r + 4));
                g.setColor(color);
                g.fill(new Ellipse2D.Double(xs[i] - r, y - r, 2 * r, 2 * r));
            }
            if (etiquetasDirectas && ultimo >= 0) {
                double y = aPixelY(datos.getValor(nombre, ultimo), ejeMin, ejeMax, plot);
                g.setFont(Estilo.PEQUENA);
                g.setColor(Estilo.TEXTO);
                g.drawString(nombre, (int) xs[ultimo] + 10, (int) y + fm.getAscent() / 2 - 1);
            }
        }
    }

    @Override
    public String[] columnasTabla() {
        List<String> series = datos == null ? new ArrayList<>() : datos.getNombresSeries();
        String[] columnas = new String[series.size() + 1];
        columnas[0] = "Periodo";
        for (int j = 0; j < series.size(); j++) {
            columnas[j + 1] = series.get(j);
        }
        return columnas;
    }

    @Override
    public Object[][] filasTabla() {
        List<String> series = datos.getNombresSeries();
        List<String> categorias = datos.getCategorias();
        Object[][] filas = new Object[categorias.size()][];
        for (int i = 0; i < categorias.size(); i++) {
            Object[] fila = new Object[series.size() + 1];
            fila[0] = categorias.get(i);
            for (int j = 0; j < series.size(); j++) {
                double v = datos.getValor(series.get(j), i);
                fila[j + 1] = Double.isNaN(v) ? "sin datos" : formatoValor.apply(v);
            }
            filas[i] = fila;
        }
        return filas;
    }
}
