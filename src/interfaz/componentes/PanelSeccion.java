package interfaz.componentes;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import Usuarios.Usuario;
import club.Club;
import interfaz.ContextoAplicacion;

public abstract class PanelSeccion extends JPanel {

    @FunctionalInterface
    public interface AccionClub {
        void ejecutar() throws Exception;
    }

    protected final ContextoAplicacion ctx;
    private final JLabel subtitulo;

    protected PanelSeccion(ContextoAplicacion ctx, String titulo, String subtitulo) {
        super(new BorderLayout(0, 16));
        this.ctx = ctx;
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 2));
        encabezado.setOpaque(false);
        encabezado.add(Estilo.titulo(titulo));
        this.subtitulo = new JLabel(subtitulo == null ? " " : subtitulo);
        this.subtitulo.setFont(Estilo.SUBTITULO);
        this.subtitulo.setForeground(Estilo.TEXTO_SECUNDARIO);
        encabezado.add(this.subtitulo);
        add(encabezado, BorderLayout.NORTH);
    }

    public abstract void refrescar();

    protected void setContenido(JComponent contenido) {
        add(contenido, BorderLayout.CENTER);
    }

    protected void setContenidoDesplazable(JComponent contenido) {
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Estilo.FONDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    protected void setContenidoAjustable(JComponent contenido, int altoMinimo) {
        setContenidoDesplazable(new PanelAjustable(contenido, altoMinimo));
    }

    protected void setSubtitulo(String texto) {
        subtitulo.setText(texto);
    }

    protected Club club() {
        return ctx.getClub();
    }

    protected Usuario usuario() {
        return ctx.getUsuarioActual();
    }

    protected boolean ejecutar(String mensajeExito, AccionClub accion) {
        return ejecutar(mensajeExito, accion, mensaje -> Dialogos.error(this, mensaje));
    }

    protected boolean ejecutar(String mensajeExito, AccionClub accion, Consumer<String> alFallar) {
        try {
            accion.ejecutar();
        } catch (Exception e) {
            alFallar.accept(e.getMessage());
            return false;
        }
        ctx.guardar(this);
        refrescar();
        if (mensajeExito != null) {
            Dialogos.info(this, mensajeExito);
        }
        return true;
    }

    protected static JPanel fila(int columnas, int espacio, JComponent... componentes) {
        JPanel panel = new JPanel(new GridLayout(1, columnas, espacio, espacio));
        panel.setOpaque(false);
        for (JComponent c : componentes) {
            panel.add(c);
        }
        return panel;
    }

    protected static JPanel proporcion(JComponent izquierda, double pesoIzquierda, JComponent derecha, int espacio) {
        return repartir(true, izquierda, pesoIzquierda, derecha, espacio);
    }

    protected static JPanel proporcionVertical(JComponent arriba, double pesoArriba, JComponent abajo, int espacio) {
        return repartir(false, arriba, pesoArriba, abajo, espacio);
    }

    private static JPanel repartir(boolean horizontal, JComponent primero, double peso, JComponent segundo, int espacio) {
        JPanel panel = new JPanel(new DivisionProporcional(horizontal, peso, espacio));
        panel.setOpaque(false);
        panel.add(primero);
        panel.add(segundo);
        return panel;
    }

    protected static JPanel columna(int espacio, JComponent... componentes) {
        JPanel panel = new JPanel();
        panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        for (int i = 0; i < componentes.length; i++) {
            if (i > 0) {
                panel.add(javax.swing.Box.createVerticalStrut(espacio));
            }
            componentes[i].setAlignmentX(LEFT_ALIGNMENT);
            panel.add(componentes[i]);
        }
        return panel;
    }
}
