package interfaz.componentes;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class TarjetaResumen extends JPanel {

    private final JLabel valor;
    private final JLabel detalle;
    private final Color acento;

    public TarjetaResumen(String titulo, Color acento) {
        super(new BorderLayout(0, 2));
        this.acento = acento;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 14));
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setFont(Estilo.fuente(java.awt.Font.PLAIN, 12));
        etiqueta.setForeground(Estilo.TEXTO_SECUNDARIO);
        valor = new JLabel("-");
        valor.setFont(Estilo.VALOR_GRANDE);
        valor.setForeground(Estilo.TEXTO);
        detalle = new JLabel(" ");
        detalle.setFont(Estilo.PEQUENA);
        detalle.setForeground(Estilo.TEXTO_SECUNDARIO);
        add(etiqueta, BorderLayout.NORTH);
        add(valor, BorderLayout.CENTER);
        add(detalle, BorderLayout.SOUTH);
    }

    public TarjetaResumen(String titulo) {
        this(titulo, Estilo.PRIMARIO);
    }

    public void setValor(String texto) {
        valor.setText(texto);
    }

    public void setValor(int numero) {
        valor.setText(String.valueOf(numero));
    }

    public void setDetalle(String texto) {
        detalle.setText(texto == null || texto.isEmpty() ? " " : texto);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 170), Math.max(d.height, 92));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Estilo.SUPERFICIE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.setColor(Estilo.BORDE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.setColor(acento);
        g2.fillRoundRect(0, 10, 5, getHeight() - 20, 4, 4);
        g2.dispose();
        super.paintComponent(g);
    }
}
