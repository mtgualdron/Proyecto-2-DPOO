package interfaz.componentes;

import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Formulario extends JPanel {

    private int fila;

    public Formulario() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    public Formulario agregar(String etiqueta, JComponent campo) {
        GridBagConstraints e = new GridBagConstraints();
        e.gridx = 0;
        e.gridy = fila;
        e.anchor = GridBagConstraints.WEST;
        e.insets = new Insets(4, 0, 4, 12);
        JLabel l = Estilo.etiqueta(etiqueta);
        l.setLabelFor(campo);
        add(l, e);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = fila;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        add(campo, c);
        fila++;
        return this;
    }

    public Formulario agregarFila(JComponent componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila++;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        add(componente, c);
        return this;
    }

    public Formulario agregarBotones(JComponent... botones) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setOpaque(false);
        for (int i = 0; i < botones.length; i++) {
            if (i > 0) {
                panel.add(javax.swing.Box.createHorizontalStrut(8));
            }
            panel.add(botones[i]);
        }
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila++;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(10, 0, 0, 0);
        add(panel, c);
        return this;
    }

    public Formulario agregarEspacioFinal() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila++;
        c.weighty = 1;
        add(new JLabel(), c);
        return this;
    }
}
