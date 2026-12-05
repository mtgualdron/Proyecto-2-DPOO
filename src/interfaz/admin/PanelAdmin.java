package interfaz.admin;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import Usuarios.Administrador;
import interfaz.ContextoAplicacion;
import interfaz.componentes.PanelSeccion;

public abstract class PanelAdmin extends PanelSeccion {

    protected PanelAdmin(ContextoAplicacion ctx, String titulo, String subtitulo) {
        super(ctx, titulo, subtitulo);
    }

    protected Administrador admin() {
        return (Administrador) usuario();
    }

    protected static void alEscribir(JTextField campo, Runnable accion) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                accion.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                accion.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                accion.run();
            }
        });
    }

    protected static JPanel conLateral(JComponent principal, JComponent lateral, int anchoLateral) {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setOpaque(false);
        lateral.setPreferredSize(new Dimension(anchoLateral, lateral.getPreferredSize().height));
        panel.add(principal, BorderLayout.CENTER);
        panel.add(lateral, BorderLayout.EAST);
        return panel;
    }

    protected static <T extends JComponent> T ancho(T componente, int ancho) {
        componente.setPreferredSize(new Dimension(ancho, componente.getPreferredSize().height));
        return componente;
    }
}
