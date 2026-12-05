package interfaz.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

import javax.swing.JComponent;

public class LogoClub extends JComponent {

    private final int tamano;

    public LogoClub(int tamano) {
        this.tamano = tamano;
        setPreferredSize(new Dimension(tamano, tamano));
        setMinimumSize(new Dimension(tamano, tamano));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        double s = Math.min(getWidth(), getHeight());
        double x0 = (getWidth() - s) / 2.0;
        double y0 = (getHeight() - s) / 2.0;
        Path2D escudo = new Path2D.Double();
        escudo.moveTo(x0 + s * 0.5, y0 + s * 0.04);
        escudo.lineTo(x0 + s * 0.9, y0 + s * 0.18);
        escudo.curveTo(x0 + s * 0.9, y0 + s * 0.62, x0 + s * 0.72, y0 + s * 0.84, x0 + s * 0.5, y0 + s * 0.96);
        escudo.curveTo(x0 + s * 0.28, y0 + s * 0.84, x0 + s * 0.1, y0 + s * 0.62, x0 + s * 0.1, y0 + s * 0.18);
        escudo.closePath();
        g2.setPaint(new GradientPaint(0, (float) y0, Estilo.PRIMARIO, 0, (float) (y0 + s), Estilo.PRIMARIO_OSCURO));
        g2.fill(escudo);
        g2.setColor(new Color(0xF2B705));
        g2.setStroke(new BasicStroke((float) Math.max(2, s * 0.035)));
        g2.draw(escudo);
        g2.setColor(new Color(255, 255, 255, 60));
        g2.fillRect((int) (x0 + s * 0.12), (int) (y0 + s * 0.30), (int) (s * 0.76), (int) (s * 0.06));
        g2.setColor(Color.WHITE);
        Font f = new Font(Estilo.getFamilia(), Font.BOLD, (int) (s * 0.42));
        g2.setFont(f);
        FontMetrics fm = g2.getFontMetrics();
        String letra = "S";
        int tx = (int) (x0 + (s - fm.stringWidth(letra)) / 2);
        int ty = (int) (y0 + s * 0.70);
        g2.drawString(letra, tx, ty);
        g2.dispose();
    }

    public int getTamano() {
        return tamano;
    }
}
