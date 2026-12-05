package interfaz.componentes;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanelTarjeta extends JPanel {

    private final JPanel encabezado;
    private final JPanel acciones;
    private final JLabel etiquetaTitulo;
    private JPanel pie;

    public PanelTarjeta(String titulo) {
        super(new BorderLayout(0, 10));
        setBackground(Estilo.SUPERFICIE);
        setBorder(Estilo.bordeTarjeta());
        encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        etiquetaTitulo = new JLabel(titulo == null ? "" : titulo);
        etiquetaTitulo.setFont(Estilo.TITULO_TARJETA);
        etiquetaTitulo.setForeground(Estilo.TEXTO);
        etiquetaTitulo.setVisible(titulo != null);
        encabezado.add(etiquetaTitulo, BorderLayout.WEST);
        encabezado.add(acciones, BorderLayout.EAST);
        super.add(encabezado, BorderLayout.NORTH);
    }

    public PanelTarjeta(String titulo, JComponent contenido) {
        this(titulo);
        setContenido(contenido);
    }

    public void setContenido(Component contenido) {
        super.add(contenido, BorderLayout.CENTER);
    }

    public void setTitulo(String titulo) {
        etiquetaTitulo.setText(titulo);
        etiquetaTitulo.setVisible(titulo != null);
    }

    public void setPie(Component pie) {
        super.add(pie, BorderLayout.SOUTH);
    }

    public void agregarAccion(JComponent accion) {
        acciones.add(accion);
    }

    public void agregarBotonPie(JComponent boton) {
        if (pie == null) {
            pie = new JPanel(new FilaPie(8));
            pie.setOpaque(false);
            super.add(pie, BorderLayout.SOUTH);
        }
        pie.add(boton);
    }

    public static JPanel transparente(java.awt.LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder());
        return p;
    }

    private static final class FilaPie implements LayoutManager {

        private final int espacio;

        FilaPie(int espacio) {
            this.espacio = espacio;
        }

        @Override
        public void addLayoutComponent(String nombre, Component componente) {
        }

        @Override
        public void removeLayoutComponent(Component componente) {
        }

        @Override
        public Dimension preferredLayoutSize(Container destino) {
            return medir(destino, anchoDisponible(destino));
        }

        @Override
        public Dimension minimumLayoutSize(Container destino) {
            Dimension preferido = preferredLayoutSize(destino);
            int ancho = 0;
            for (Component c : destino.getComponents()) {
                if (c.isVisible()) {
                    ancho = Math.max(ancho, c.getPreferredSize().width);
                }
            }
            Insets insets = destino.getInsets();
            return new Dimension(ancho + insets.left + insets.right, preferido.height);
        }

        private static int anchoDisponible(Container destino) {
            Insets propios = destino.getInsets();
            Container padre = destino.getParent();
            if (padre != null && padre.getWidth() > 0) {
                Insets insets = padre.getInsets();
                return padre.getWidth() - insets.left - insets.right - propios.left - propios.right;
            }
            if (destino.getWidth() > 0) {
                return destino.getWidth() - propios.left - propios.right;
            }
            return Integer.MAX_VALUE;
        }

        private Dimension medir(Container destino, int disponible) {
            synchronized (destino.getTreeLock()) {
                int ancho = 0;
                int alto = 0;
                int anchoFila = 0;
                int altoFila = 0;
                for (Component c : destino.getComponents()) {
                    if (!c.isVisible()) {
                        continue;
                    }
                    Dimension d = c.getPreferredSize();
                    if (anchoFila > 0 && anchoFila + espacio + d.width > disponible) {
                        ancho = Math.max(ancho, anchoFila);
                        alto += altoFila + espacio;
                        anchoFila = 0;
                        altoFila = 0;
                    }
                    anchoFila += (anchoFila > 0 ? espacio : 0) + d.width;
                    altoFila = Math.max(altoFila, d.height);
                }
                ancho = Math.max(ancho, anchoFila);
                alto += altoFila;
                Insets insets = destino.getInsets();
                return new Dimension(ancho + insets.left + insets.right, alto + insets.top + insets.bottom);
            }
        }

        @Override
        public void layoutContainer(Container destino) {
            synchronized (destino.getTreeLock()) {
                Insets insets = destino.getInsets();
                int disponible = destino.getWidth() - insets.left - insets.right;
                int x = 0;
                int y = 0;
                int altoFila = 0;
                for (Component c : destino.getComponents()) {
                    if (!c.isVisible()) {
                        continue;
                    }
                    Dimension d = c.getPreferredSize();
                    if (x > 0 && x + espacio + d.width > disponible) {
                        x = 0;
                        y += altoFila + espacio;
                        altoFila = 0;
                    }
                    if (x > 0) {
                        x += espacio;
                    }
                    c.setBounds(insets.left + x, insets.top + y, d.width, d.height);
                    x += d.width;
                    altoFila = Math.max(altoFila, d.height);
                }
            }
        }
    }
}
