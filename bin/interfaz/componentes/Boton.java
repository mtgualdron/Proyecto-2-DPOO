package interfaz.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;

public class Boton extends JButton {

    public enum Tipo { PRIMARIO, SECUNDARIO, PELIGRO, CLARO }

    private final Tipo tipo;
    private boolean encima;

    public Boton(String texto, Tipo tipo) {
        super(texto);
        this.tipo = tipo;
        setFont(Estilo.NEGRITA);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setForeground(colorTexto());
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                encima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                encima = false;
                repaint();
            }
        });
    }

    public static Boton primario(String texto, ActionListener accion) {
        return crear(texto, Tipo.PRIMARIO, accion);
    }

    public static Boton secundario(String texto, ActionListener accion) {
        return crear(texto, Tipo.SECUNDARIO, accion);
    }

    public static Boton peligro(String texto, ActionListener accion) {
        return crear(texto, Tipo.PELIGRO, accion);
    }

    public static Boton claro(String texto, ActionListener accion) {
        return crear(texto, Tipo.CLARO, accion);
    }

    private static Boton crear(String texto, Tipo tipo, ActionListener accion) {
        Boton b = new Boton(texto, tipo);
        if (accion != null) {
            b.addActionListener(accion);
        }
        return b;
    }

    private Color colorTexto() {
        switch (tipo) {
            case SECUNDARIO:
                return Estilo.PRIMARIO;
            case CLARO:
                return Color.WHITE;
            default:
                return Color.WHITE;
        }
    }

    private Color colorFondo() {
        switch (tipo) {
            case PELIGRO:
                return encima ? Estilo.ERROR.darker() : Estilo.ERROR;
            case SECUNDARIO:
                return encima ? Estilo.PRIMARIO_SUAVE : Color.WHITE;
            case CLARO:
                return encima ? new Color(255, 255, 255, 50) : new Color(255, 255, 255, 0);
            default:
                return encima ? Estilo.PRIMARIO.darker() : Estilo.PRIMARIO;
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 90), Math.max(d.height, 34));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fondo = isEnabled() ? colorFondo() : new Color(0xC9CED6);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        if (tipo == Tipo.SECUNDARIO) {
            g2.setColor(Estilo.PRIMARIO);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        } else if (tipo == Tipo.CLARO) {
            g2.setColor(new Color(255, 255, 255, 180));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
