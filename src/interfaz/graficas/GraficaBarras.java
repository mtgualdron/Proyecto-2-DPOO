package interfaz.graficas;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import interfaz.componentes.Estilo;
import reportes.DatosGrafica;

public class GraficaBarras extends Grafica {

    private DatosGrafica datos;
    private final Map<String, Color> colores;
    private Function<Double, String> formatoEje;
    private Function<Double, String> formatoValor;
    private boolean enteros;
    private boolean mostrarValores;

    public GraficaBarras(String titulo) {
        super(titulo);
        this.colores = new HashMap<>();
        this.formatoEje = Estilo::numero;
        this.formatoValor = Estilo::numero;
        this.mostrarValores = true;
    }

    public void setDatos(DatosGrafica datos) {
        this.datos = datos;
        repaint();
    }

    public void setColor(String serie, Color color) {
        colores.put(serie, color);
    }

    public void setFormatos(Function<Double, String> eje, Function<Double, String> valor) {
        this.formatoEje = eje;
        this.formatoValor = valor;
    }

    public void setEnteros(boolean enteros) {
        this.enteros = enteros;
    }

    public void setMostrarValores(boolean mostrarValores) {
        this.mostrarValores = mostrarValores;
    }

    private Color colorDe(int indice, String serie) {
        Color c = colores.get(serie);
        return c != null ? c : Paleta.serie(indice);
    }

    @Override
    protected boolean sinDatos() {
        return datos == null || datos.estaVacia();
    }

    @Override
    protected void dibujarContenido(Graphics2D g, Rectangle area) {
        List<String> series = datos.getNombresSeries();
        List<String> categorias = datos.getCategorias();
        int altoLeyenda = 0;
        if (series.size() >= 2) {
            List<Color> lista = new ArrayList<>();
            for (int j = 0; j < series.size(); j++) {
                lista.add(colorDe(j, series.get(j)));
            }
            altoLeyenda = dibujarLeyenda(g, series, lista, area.x, area.y, area.width) + 10;
        }
        Rectangle zona = new Rectangle(area.x, area.y + altoLeyenda, area.width, area.height - altoLeyenda);
        double[] marcas = ticks(0, Math.max(datos.getMaximo(), enteros ? 1 : 0), 5, enteros);
        double maximo = marcas[marcas.length - 1];
        Rectangle plot = reservarEjes(g, zona, marcas, formatoEje, 0);
        dibujarEjeY(g, zona, plot, marcas, formatoEje);

        int n = categorias.size();
        int m = series.size();
        double anchoGrupo = plot.width / (double) n;
        double relleno = anchoGrupo * (m == 1 ? 0.22 : 0.14);
        double anchoBarra = Math.max(3, Math.min(56, (anchoGrupo - 2 * relleno - (m - 1) * 2) / m));
        double anchoUsado = anchoBarra * m + (m - 1) * 2;
        int base = plot.y + plot.height;
        g.setFont(Estilo.PEQUENA);
        FontMetrics fm = g.getFontMetrics();
        boolean etiquetarValores = mostrarValores && m == 1 && n <= 16;

        for (int i = 0; i < n; i++) {
            double inicioGrupo = plot.x + i * anchoGrupo;
            double x0 = inicioGrupo + (anchoGrupo - anchoUsado) / 2;
            for (int j = 0; j < m; j++) {
                String nombre = series.get(j);
                double v = datos.getValor(nombre, i);
                if (Double.isNaN(v)) {
                    v = 0;
                }
                double x = x0 + j * (anchoBarra + 2);
                double alto = maximo == 0 ? 0 : v / maximo * plot.height;
                String clave = i + ":" + j;
                Color color = colorDe(j, nombre);
                if (hayActiva() && !esActiva(clave)) {
                    color = Paleta.atenuado(color);
                }
                if (alto >= 0.5) {
                    Shape barra = barraRedondeada(x, base - alto, anchoBarra, alto, 4);
                    g.setColor(color);
                    g.fill(barra);
                }
                String encabezado = m == 1 ? categorias.get(i) : nombre + " · " + categorias.get(i);
                registrarRegion(new Rectangle((int) x - 1, plot.y, (int) Math.ceil(anchoBarra) + 2, plot.height + 1),
                        html(encabezado, (m == 1 ? nombre + ": " : "") + formatoValor.apply(v)), clave);
                if (etiquetarValores && v > 0) {
                    String texto = formatoValor.apply(v);
                    if (fm.stringWidth(texto) <= anchoGrupo - 2) {
                        g.setColor(Estilo.TEXTO);
                        g.drawString(texto, (int) (x + (anchoBarra - fm.stringWidth(texto)) / 2), (int) (base - alto - 4));
                    }
                }
            }
            g.setColor(Estilo.TEXTO_SECUNDARIO);
            String etiqueta = recortar(categorias.get(i), fm, (int) anchoGrupo - 4);
            g.drawString(etiqueta, (int) (inicioGrupo + (anchoGrupo - fm.stringWidth(etiqueta)) / 2), base + fm.getAscent() + 6);
        }
    }

    @Override
    public String[] columnasTabla() {
        List<String> series = datos == null ? new ArrayList<>() : datos.getNombresSeries();
        String[] columnas = new String[series.size() + 1];
        columnas[0] = "Categoría";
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
                fila[j + 1] = Double.isNaN(v) ? "" : formatoValor.apply(v);
            }
            filas[i] = fila;
        }
        return filas;
    }
}
