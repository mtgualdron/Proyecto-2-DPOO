package interfaz.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import javax.swing.JComponent;
import javax.swing.ToolTipManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

import interfaz.componentes.Estilo;

public abstract class Grafica extends JComponent {

    protected static final int MARGEN = 14;

    private String titulo;
    private String subtitulo;
    private String tituloEjeX;
    private String tituloEjeY;
    private String mensajeVacio;
    private final List<Region> regiones;
    private Object claveActiva;

    protected Grafica(String titulo) {
        this.titulo = titulo;
        this.mensajeVacio = "No hay datos para los filtros seleccionados.";
        this.regiones = new ArrayList<>();
        setOpaque(true);
        setBackground(Color.WHITE);
        setFont(Estilo.NORMAL);
        setPreferredSize(new Dimension(460, 300));
        setMinimumSize(new Dimension(260, 200));
        ToolTipManager.sharedInstance().registerComponent(this);
        ToolTipManager.sharedInstance().setInitialDelay(60);
        ToolTipManager.sharedInstance().setReshowDelay(0);
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                actualizarActiva(e.getPoint());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (claveActiva != null) {
                    claveActiva = null;
                    repaint();
                }
            }
        };
        addMouseMotionListener(raton);
        addMouseListener(raton);
    }

    protected abstract boolean sinDatos();

    protected abstract void dibujarContenido(Graphics2D g, Rectangle area);

    public abstract String[] columnasTabla();

    public abstract Object[][] filasTabla();

    public TableModel modeloTabla() {
        DefaultTableModel modelo = new DefaultTableModel(columnasTabla(), 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        if (!sinDatos()) {
            for (Object[] fila : filasTabla()) {
                modelo.addRow(fila);
            }
        }
        return modelo;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());
        regiones.clear();
        int y = MARGEN;
        if (titulo != null && !titulo.isEmpty()) {
            g2.setFont(Estilo.TITULO_TARJETA);
            g2.setColor(Estilo.TEXTO);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(recortar(titulo, fm, getWidth() - 2 * MARGEN), MARGEN, y + fm.getAscent());
            y += fm.getHeight();
        }
        if (subtitulo != null && !subtitulo.isEmpty()) {
            g2.setFont(Estilo.PEQUENA);
            g2.setColor(Estilo.TEXTO_SECUNDARIO);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(recortar(subtitulo, fm, getWidth() - 2 * MARGEN), MARGEN, y + fm.getAscent() + 2);
            y += fm.getHeight() + 2;
        }
        Rectangle area = new Rectangle(MARGEN, y + 8, getWidth() - 2 * MARGEN, getHeight() - y - 8 - MARGEN);
        if (area.width > 60 && area.height > 60) {
            if (sinDatos()) {
                dibujarVacio(g2, area);
            } else {
                dibujarContenido(g2, area);
            }
        }
        g2.dispose();
    }

    private void dibujarVacio(Graphics2D g, Rectangle area) {
        g.setColor(new Color(0xF8FAFC));
        g.fillRoundRect(area.x, area.y, area.width, area.height, 10, 10);
        g.setColor(Estilo.BORDE);
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4f, 4f}, 0f));
        g.drawRoundRect(area.x, area.y, area.width - 1, area.height - 1, 10, 10);
        g.setFont(Estilo.NORMAL);
        g.setColor(Estilo.TEXTO_SECUNDARIO);
        FontMetrics fm = g.getFontMetrics();
        String texto = recortar(mensajeVacio, fm, area.width - 20);
        g.drawString(texto, area.x + (area.width - fm.stringWidth(texto)) / 2, area.y + area.height / 2 + fm.getAscent() / 2 - 2);
    }

    private void actualizarActiva(Point p) {
        Region r = buscarRegion(p);
        Object nueva = r == null ? null : r.clave;
        if (!Objects.equals(nueva, claveActiva)) {
            claveActiva = nueva;
            repaint();
        }
    }

    private Region buscarRegion(Point p) {
        for (int i = regiones.size() - 1; i >= 0; i--) {
            if (regiones.get(i).forma.contains(p)) {
                return regiones.get(i);
            }
        }
        return null;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Region r = buscarRegion(e.getPoint());
        return r == null ? null : r.texto;
    }

    @Override
    public Point getToolTipLocation(MouseEvent e) {
        return new Point(e.getX() + 16, e.getY() + 12);
    }

    protected void registrarRegion(Shape forma, String texto, Object clave) {
        regiones.add(new Region(forma, texto, clave));
    }

    protected boolean esActiva(Object clave) {
        return claveActiva != null && claveActiva.equals(clave);
    }

    protected boolean hayActiva() {
        return claveActiva != null;
    }

    protected static double[] ticks(double min, double max, int cantidad, boolean enteros) {
        if (max <= min) {
            max = min + (enteros ? 1 : 1e-6 + Math.abs(min) * 0.1 + 1);
        }
        double paso = pasoRedondeado((max - min) / cantidad);
        if (enteros) {
            paso = Math.max(1, Math.round(paso));
        }
        double inicio = Math.floor(min / paso) * paso;
        double fin = Math.ceil(max / paso) * paso;
        int n = (int) Math.max(1, Math.round((fin - inicio) / paso));
        double[] valores = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            valores[i] = inicio + i * paso;
        }
        return valores;
    }

    private static double pasoRedondeado(double bruto) {
        double exponente = Math.pow(10, Math.floor(Math.log10(bruto)));
        double fraccion = bruto / exponente;
        double redondeado;
        if (fraccion <= 1) {
            redondeado = 1;
        } else if (fraccion <= 2) {
            redondeado = 2;
        } else if (fraccion <= 2.5) {
            redondeado = 2.5;
        } else if (fraccion <= 5) {
            redondeado = 5;
        } else {
            redondeado = 10;
        }
        return redondeado * exponente;
    }

    protected Rectangle reservarEjes(Graphics2D g, Rectangle zona, double[] marcas, Function<Double, String> formato, int reservaDerecha) {
        g.setFont(Estilo.PEQUENA);
        FontMetrics fm = g.getFontMetrics();
        int anchoEtiquetas = 0;
        for (double t : marcas) {
            anchoEtiquetas = Math.max(anchoEtiquetas, fm.stringWidth(formato.apply(t)));
        }
        int izquierda = anchoEtiquetas + 10 + (tituloEjeY != null ? fm.getHeight() + 6 : 0);
        int abajo = fm.getHeight() + 8 + (tituloEjeX != null ? fm.getHeight() + 4 : 0);
        int arriba = fm.getAscent() / 2 + 2;
        return new Rectangle(zona.x + izquierda, zona.y + arriba, zona.width - izquierda - reservaDerecha - 4, zona.height - abajo - arriba);
    }

    protected void dibujarEjeY(Graphics2D g, Rectangle zona, Rectangle plot, double[] marcas, Function<Double, String> formato) {
        g.setFont(Estilo.PEQUENA);
        FontMetrics fm = g.getFontMetrics();
        double min = marcas[0];
        double max = marcas[marcas.length - 1];
        g.setStroke(new BasicStroke(1f));
        for (double t : marcas) {
            int y = aPixelY(t, min, max, plot);
            g.setColor(Paleta.GRILLA);
            g.drawLine(plot.x, y, plot.x + plot.width, y);
            g.setColor(Estilo.TEXTO_SECUNDARIO);
            String s = formato.apply(t);
            g.drawString(s, plot.x - 8 - fm.stringWidth(s), y + fm.getAscent() / 2 - 2);
        }
        g.setColor(Paleta.EJE);
        g.drawLine(plot.x, plot.y + plot.height, plot.x + plot.width, plot.y + plot.height);
        dibujarTitulosEjes(g, zona, plot);
    }

    protected void dibujarTitulosEjes(Graphics2D g, Rectangle zona, Rectangle plot) {
        g.setFont(Estilo.PEQUENA);
        g.setColor(Estilo.TEXTO_SECUNDARIO);
        FontMetrics fm = g.getFontMetrics();
        if (tituloEjeX != null) {
            String s = recortar(tituloEjeX, fm, plot.width);
            g.drawString(s, plot.x + (plot.width - fm.stringWidth(s)) / 2, zona.y + zona.height - fm.getDescent());
        }
        if (tituloEjeY != null) {
            String s = recortar(tituloEjeY, fm, plot.height);
            AffineTransform original = g.getTransform();
            g.translate(zona.x + fm.getAscent(), plot.y + (plot.height + fm.stringWidth(s)) / 2.0);
            g.rotate(-Math.PI / 2);
            g.drawString(s, 0, 0);
            g.setTransform(original);
        }
    }

    protected static int aPixelY(double valor, double min, double max, Rectangle plot) {
        double proporcion = (valor - min) / (max - min);
        return (int) Math.round(plot.y + plot.height - proporcion * plot.height);
    }

    protected int medirLeyenda(Graphics2D g, List<String> nombres, int ancho) {
        return leyenda(g, nombres, null, 0, 0, ancho, false);
    }

    protected int dibujarLeyenda(Graphics2D g, List<String> nombres, List<Color> colores, int x, int y, int ancho) {
        return leyenda(g, nombres, colores, x, y, ancho, true);
    }

    private int leyenda(Graphics2D g, List<String> nombres, List<Color> colores, int x, int y, int ancho, boolean dibujar) {
        g.setFont(Estilo.PEQUENA);
        FontMetrics fm = g.getFontMetrics();
        int alto = fm.getHeight();
        int cx = x;
        int cy = y;
        for (int i = 0; i < nombres.size(); i++) {
            String nombre = nombres.get(i);
            int w = 16 + fm.stringWidth(nombre) + 18;
            if (cx + w > x + ancho && cx > x) {
                cx = x;
                cy += alto + 4;
            }
            if (dibujar) {
                g.setColor(colores.get(i));
                g.fillRoundRect(cx, cy + (alto - 10) / 2, 10, 10, 4, 4);
                g.setColor(Estilo.TEXTO);
                g.drawString(nombre, cx + 15, cy + fm.getAscent());
            }
            cx += w;
        }
        return cy - y + alto;
    }

    protected static Shape barraRedondeada(double x, double y, double ancho, double alto, double radio) {
        double r = Math.min(radio, Math.min(ancho / 2, alto));
        Path2D.Double p = new Path2D.Double();
        p.moveTo(x, y + alto);
        p.lineTo(x, y + r);
        p.quadTo(x, y, x + r, y);
        p.lineTo(x + ancho - r, y);
        p.quadTo(x + ancho, y, x + ancho, y + r);
        p.lineTo(x + ancho, y + alto);
        p.closePath();
        return p;
    }

    protected static String recortar(String texto, FontMetrics fm, int ancho) {
        if (texto == null) {
            return "";
        }
        if (fm.stringWidth(texto) <= ancho) {
            return texto;
        }
        String puntos = "…";
        int fin = texto.length();
        while (fin > 0 && fm.stringWidth(texto.substring(0, fin) + puntos) > ancho) {
            fin--;
        }
        return fin <= 0 ? "" : texto.substring(0, fin) + puntos;
    }

    protected static String html(String encabezado, String... lineas) {
        StringBuilder sb = new StringBuilder("<html><b>").append(escapar(encabezado)).append("</b>");
        for (String l : lineas) {
            sb.append("<br>").append(escapar(l));
        }
        return sb.append("</html>").toString();
    }

    private static String escapar(String texto) {
        return texto == null ? "" : texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static String porcentaje(double valor) {
        return Estilo.numero(valor) + " %";
    }

    public static String monedaCompacta(double valor) {
        double absoluto = Math.abs(valor);
        if (absoluto >= 1_000_000) {
            return "$" + Estilo.numero(Math.round(valor / 100_000.0) / 10.0) + " M";
        }
        if (absoluto >= 1_000) {
            return "$" + Estilo.numero(Math.round(valor / 1_000.0)) + " mil";
        }
        return "$" + Estilo.numero(Math.round(valor));
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
        repaint();
    }

    public void setSubtitulo(String subtitulo) {
        this.subtitulo = subtitulo;
        repaint();
    }

    public void setTitulosEjes(String ejeX, String ejeY) {
        this.tituloEjeX = ejeX;
        this.tituloEjeY = ejeY;
        repaint();
    }

    public String getTituloEjeX() {
        return tituloEjeX;
    }

    public String getTituloEjeY() {
        return tituloEjeY;
    }

    public void setMensajeVacio(String mensajeVacio) {
        this.mensajeVacio = mensajeVacio;
        repaint();
    }

    public String getTitulo() {
        return titulo;
    }

    private static final class Region {
        private final Shape forma;
        private final String texto;
        private final Object clave;

        private Region(Shape forma, String texto, Object clave) {
            this.forma = forma;
            this.texto = texto;
            this.clave = clave;
        }
    }
}
