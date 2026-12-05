package interfaz.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import interfaz.componentes.Estilo;
import reportes.PuntoDispersion;

public class GraficaDispersion extends Grafica {

    private List<PuntoDispersion> puntos;
    private Color color;
    private double minimoX;
    private double maximoX;
    private Function<Double, String> formatoX;
    private Function<Double, String> formatoY;
    private String nombreTamano;

    public GraficaDispersion(String titulo) {
        super(titulo);
        this.puntos = new ArrayList<>();
        this.color = Paleta.serie(0);
        this.minimoX = 0;
        this.maximoX = 100;
        this.formatoX = Grafica::porcentaje;
        this.formatoY = Estilo::numero;
        this.nombreTamano = "Partidos";
    }

    public void setPuntos(List<PuntoDispersion> puntos) {
        this.puntos = puntos == null ? new ArrayList<>() : new ArrayList<>(puntos);
        repaint();
    }

    public void ajustarRangoX(double limiteInferior, double limiteSuperior, double paso) {
        double menor = limiteSuperior;
        for (PuntoDispersion p : puntos) {
            menor = Math.min(menor, p.getX());
        }
        double inicio = Math.max(limiteInferior, Math.floor(menor / paso) * paso - paso);
        setRangoX(Math.min(inicio, limiteSuperior - paso), limiteSuperior);
    }

    public void setRangoX(double minimo, double maximo) {
        this.minimoX = minimo;
        this.maximoX = maximo;
    }

    public void setFormatos(Function<Double, String> x, Function<Double, String> y) {
        this.formatoX = x;
        this.formatoY = y;
    }

    public void setNombreTamano(String nombreTamano) {
        this.nombreTamano = nombreTamano;
    }

    @Override
    protected boolean sinDatos() {
        return puntos.isEmpty();
    }

    @Override
    protected void dibujarContenido(Graphics2D g, Rectangle area) {
        double maxY = 0;
        int minT = Integer.MAX_VALUE;
        int maxT = Integer.MIN_VALUE;
        for (PuntoDispersion p : puntos) {
            maxY = Math.max(maxY, p.getY());
            minT = Math.min(minT, p.getTamano());
            maxT = Math.max(maxT, p.getTamano());
        }
        double[] marcasY = ticks(0, maxY * 1.1, 5, false);
        double[] marcasX = ticks(minimoX, maximoX, 5, true);
        double ejeMaxY = marcasY[marcasY.length - 1];
        Rectangle plot = reservarEjes(g, area, marcasY, formatoY, 16);
        dibujarEjeY(g, area, plot, marcasY, formatoY);

        g.setFont(Estilo.PEQUENA);
        FontMetrics fm = g.getFontMetrics();
        int base = plot.y + plot.height;
        for (double t : marcasX) {
            int x = aPixelX(t, plot);
            g.setColor(Paleta.GRILLA);
            g.drawLine(x, plot.y, x, base);
            g.setColor(Estilo.TEXTO_SECUNDARIO);
            String s = formatoX.apply(t);
            g.drawString(s, x - fm.stringWidth(s) / 2, base + fm.getAscent() + 6);
        }

        if (puntos.size() >= 2) {
            double[] recta = regresion();
            if (recta != null) {
                double y1 = recta[0] + recta[1] * minimoX;
                double y2 = recta[0] + recta[1] * maximoX;
                Shape anterior = g.getClip();
                g.clip(plot);
                g.setColor(Paleta.GUIA);
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 5f}, 0f));
                g.draw(new Line2D.Double(aPixelX(minimoX, plot), aPixelY(y1, 0, ejeMaxY, plot), aPixelX(maximoX, plot), aPixelY(y2, 0, ejeMaxY, plot)));
                g.setClip(anterior);
            }
        }

        boolean etiquetar = puntos.size() <= 12;
        List<Rectangle> ocupadas = new ArrayList<>();
        for (int i = 0; i < puntos.size(); i++) {
            PuntoDispersion p = puntos.get(i);
            double radio = maxT == minT ? 6 : 5 + 5.0 * (p.getTamano() - minT) / (maxT - minT);
            double x = aPixelX(p.getX(), plot);
            double y = aPixelY(p.getY(), 0, ejeMaxY, plot);
            boolean activa = esActiva(i);
            double r = activa ? radio + 2 : radio;
            g.setColor(getBackground());
            g.fill(new Ellipse2D.Double(x - r - 2, y - r - 2, 2 * r + 4, 2 * r + 4));
            g.setColor(hayActiva() && !activa ? Paleta.atenuado(color) : color);
            g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
            registrarRegion(new Ellipse2D.Double(x - r - 5, y - r - 5, 2 * r + 10, 2 * r + 10),
                    html(p.getEtiqueta(),
                            (getTituloEjeX() == null ? "X" : getTituloEjeX()) + ": " + formatoX.apply(p.getX()),
                            (getTituloEjeY() == null ? "Y" : getTituloEjeY()) + ": " + formatoY.apply(p.getY()),
                            nombreTamano + ": " + p.getTamano()), i);
            if (etiquetar || activa) {
                g.setFont(activa ? Estilo.fuente(java.awt.Font.BOLD, 11) : Estilo.PEQUENA);
                g.setColor(Estilo.TEXTO);
                int tx = (int) (x + r + 4);
                int ty = (int) (y + fm.getAscent() / 2.0 - 1);
                Rectangle caja = new Rectangle(tx, ty - fm.getAscent(), fm.stringWidth(p.getEtiqueta()), fm.getHeight());
                for (int intento = 0; intento < 4 && chocaCon(caja, ocupadas); intento++) {
                    caja.translate(0, fm.getHeight());
                }
                ocupadas.add(caja);
                g.drawString(p.getEtiqueta(), caja.x, caja.y + fm.getAscent());
            }
        }
    }

    private static boolean chocaCon(Rectangle caja, List<Rectangle> ocupadas) {
        for (Rectangle o : ocupadas) {
            if (o.intersects(caja)) {
                return true;
            }
        }
        return false;
    }

    private int aPixelX(double valor, Rectangle plot) {
        return (int) Math.round(plot.x + (valor - minimoX) / (maximoX - minimoX) * plot.width);
    }

    private double[] regresion() {
        int n = puntos.size();
        double sx = 0;
        double sy = 0;
        for (PuntoDispersion p : puntos) {
            sx += p.getX();
            sy += p.getY();
        }
        double mx = sx / n;
        double my = sy / n;
        double num = 0;
        double den = 0;
        for (PuntoDispersion p : puntos) {
            num += (p.getX() - mx) * (p.getY() - my);
            den += (p.getX() - mx) * (p.getX() - mx);
        }
        if (den == 0) {
            return null;
        }
        double pendiente = num / den;
        return new double[]{my - pendiente * mx, pendiente};
    }

    @Override
    public String[] columnasTabla() {
        return new String[]{"Jugador", getTituloEjeX() == null ? "X" : getTituloEjeX(),
                getTituloEjeY() == null ? "Y" : getTituloEjeY(), nombreTamano};
    }

    @Override
    public Object[][] filasTabla() {
        Object[][] filas = new Object[puntos.size()][];
        for (int i = 0; i < puntos.size(); i++) {
            PuntoDispersion p = puntos.get(i);
            filas[i] = new Object[]{p.getEtiqueta(), formatoX.apply(p.getX()), formatoY.apply(p.getY()), p.getTamano()};
        }
        return filas;
    }
}
