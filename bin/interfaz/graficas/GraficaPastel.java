package interfaz.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import interfaz.componentes.Estilo;
import reportes.DatosGrafica;

public class GraficaPastel extends Grafica {

    private DatosGrafica datos;
    private String serie;
    private final Map<String, Color> colores;
    private String etiquetaTotal;
    private Function<Double, String> formato;

    public GraficaPastel(String titulo) {
        super(titulo);
        this.colores = new HashMap<>();
        this.etiquetaTotal = "total";
        this.formato = Estilo::numero;
    }

    public void setDatos(DatosGrafica datos) {
        this.datos = datos;
        this.serie = datos == null || datos.getNombresSeries().isEmpty() ? null : datos.getNombresSeries().get(0);
        repaint();
    }

    public void setColor(String categoria, Color color) {
        colores.put(categoria, color);
    }

    public void setEtiquetaTotal(String etiquetaTotal) {
        this.etiquetaTotal = etiquetaTotal;
    }

    public void setFormato(Function<Double, String> formato) {
        this.formato = formato;
    }

    private Color colorDe(int indice, String categoria) {
        Color c = colores.get(categoria);
        return c != null ? c : Paleta.serie(indice);
    }

    @Override
    protected boolean sinDatos() {
        return datos == null || serie == null || datos.getTotal(serie) <= 0;
    }

    @Override
    protected void dibujarContenido(Graphics2D g, Rectangle area) {
        List<String> categorias = datos.getCategorias();
        double total = datos.getTotal(serie);
        g.setFont(Estilo.NORMAL);
        FontMetrics fm = g.getFontMetrics();
        int anchoLeyenda = 0;
        for (int i = 0; i < categorias.size(); i++) {
            anchoLeyenda = Math.max(anchoLeyenda, fm.stringWidth(categorias.get(i)) + 24 + fm.stringWidth(detalle(i, total)) + 16);
        }
        int diametro = Math.min(area.height - 10, area.width - anchoLeyenda - 36);
        diametro = Math.max(diametro, 90);
        double radio = diametro / 2.0;
        double grosor = Math.max(18, radio * 0.42);
        double cx = area.x + 8 + radio;
        double cy = area.y + area.height / 2.0;

        double inicio = 90;
        for (int i = 0; i < categorias.size(); i++) {
            double valor = valor(i);
            if (valor <= 0) {
                continue;
            }
            String categoria = categorias.get(i);
            double extension = 360.0 * valor / total;
            boolean activa = esActiva(categoria);
            double medio = Math.toRadians(inicio - extension / 2);
            double desplazamiento = activa ? 6 : 0;
            Area porcion = new Area(new Arc2D.Double(cx - radio, cy - radio, 2 * radio, 2 * radio, inicio, -extension, Arc2D.PIE));
            porcion.subtract(new Area(new Ellipse2D.Double(cx - radio + grosor, cy - radio + grosor, 2 * (radio - grosor), 2 * (radio - grosor))));
            porcion.transform(AffineTransform.getTranslateInstance(Math.cos(medio) * desplazamiento, -Math.sin(medio) * desplazamiento));
            Color color = colorDe(i, categoria);
            g.setColor(hayActiva() && !activa ? Paleta.atenuado(color) : color);
            g.fill(porcion);
            if (extension < 360) {
                g.setColor(getBackground());
                g.setStroke(new BasicStroke(2f));
                g.draw(porcion);
            }
            registrarRegion(porcion, html(categoria, detalle(i, total)), categoria);
            inicio -= extension;
        }

        g.setColor(Estilo.TEXTO);
        g.setFont(Estilo.fuente(Font.BOLD, Math.max(16, (int) (radio * 0.32))));
        FontMetrics grande = g.getFontMetrics();
        String textoTotal = formato.apply(total);
        g.drawString(textoTotal, (int) (cx - grande.stringWidth(textoTotal) / 2.0), (int) (cy + grande.getAscent() / 2.0 - 6));
        g.setFont(Estilo.PEQUENA);
        g.setColor(Estilo.TEXTO_SECUNDARIO);
        FontMetrics chica = g.getFontMetrics();
        g.drawString(etiquetaTotal, (int) (cx - chica.stringWidth(etiquetaTotal) / 2.0), (int) (cy + grande.getAscent() / 2.0 + chica.getHeight() - 4));

        int lx = (int) (cx + radio + 30);
        int altoFila = fm.getHeight() + 10;
        int ly = (int) (cy - altoFila * categorias.size() / 2.0);
        for (int i = 0; i < categorias.size(); i++) {
            String categoria = categorias.get(i);
            int y = ly + i * altoFila;
            Color color = colorDe(i, categoria);
            g.setColor(hayActiva() && !esActiva(categoria) ? Paleta.atenuado(color) : color);
            g.fillRoundRect(lx, y + (fm.getHeight() - 12) / 2, 12, 12, 4, 4);
            g.setFont(esActiva(categoria) ? Estilo.NEGRITA : Estilo.NORMAL);
            g.setColor(Estilo.TEXTO);
            g.drawString(categoria, lx + 20, y + fm.getAscent());
            int anchoNombre = g.getFontMetrics().stringWidth(categoria);
            g.setFont(Estilo.NORMAL);
            g.setColor(Estilo.TEXTO_SECUNDARIO);
            g.drawString(detalle(i, total), lx + 20 + anchoNombre + 10, y + fm.getAscent());
            registrarRegion(new Rectangle(lx - 4, y - 4, area.x + area.width - lx + 4, altoFila), html(categoria, detalle(i, total)), categoria);
        }
    }

    private double valor(int indice) {
        double v = datos.getValor(serie, indice);
        return Double.isNaN(v) ? 0 : v;
    }

    private String detalle(int indice, double total) {
        double v = valor(indice);
        return formato.apply(v) + " (" + porcentaje(total == 0 ? 0 : Math.round(1000.0 * v / total) / 10.0) + ")";
    }

    @Override
    public String[] columnasTabla() {
        return new String[]{"Categoría", serie == null ? "Valor" : serie, "Porcentaje"};
    }

    @Override
    public Object[][] filasTabla() {
        List<String> categorias = datos.getCategorias();
        double total = datos.getTotal(serie);
        Object[][] filas = new Object[categorias.size()][];
        for (int i = 0; i < categorias.size(); i++) {
            double v = valor(i);
            filas[i] = new Object[]{categorias.get(i), formato.apply(v), porcentaje(total == 0 ? 0 : Math.round(1000.0 * v / total) / 10.0)};
        }
        return filas;
    }
}
