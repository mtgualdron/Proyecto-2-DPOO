package interfaz.componentes;

import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class FormularioEnLinea extends JPanel {

    private int fila;
    private int columna;

    public FormularioEnLinea() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    public FormularioEnLinea agregar(String etiqueta, JComponent campo) {
        return agregar(etiqueta, campo, 1);
    }

    public FormularioEnLinea agregar(String etiqueta, JComponent campo, double peso) {
        JLabel l = Estilo.etiqueta(etiqueta);
        l.setLabelFor(campo);
        GridBagConstraints e = restricciones(fila * 2);
        e.anchor = GridBagConstraints.SOUTHWEST;
        e.insets = new Insets(0, 0, 4, 14);
        add(l, e);
        GridBagConstraints c = restricciones(fila * 2 + 1);
        c.weightx = peso;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 14);
        add(campo, c);
        columna++;
        return this;
    }

    public FormularioEnLinea agregarComponente(JComponent componente) {
        GridBagConstraints c = restricciones(fila * 2 + 1);
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 10, 14);
        add(componente, c);
        columna++;
        return this;
    }

    public FormularioEnLinea agregarEspacio() {
        GridBagConstraints c = restricciones(fila * 2 + 1);
        c.weightx = 1;
        add(Box.createHorizontalGlue(), c);
        columna++;
        return this;
    }

    public FormularioEnLinea agregarBotones(JComponent... botones) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panel.setOpaque(false);
        for (int i = 0; i < botones.length; i++) {
            if (i > 0) {
                panel.add(Box.createHorizontalStrut(8));
            }
            panel.add(botones[i]);
        }
        GridBagConstraints c = restricciones(fila * 2 + 1);
        c.anchor = GridBagConstraints.EAST;
        c.insets = new Insets(0, 0, 10, 0);
        c.gridwidth = GridBagConstraints.REMAINDER;
        add(panel, c);
        columna++;
        return this;
    }

    public JLabel etiquetaDe(JComponent campo) {
        for (java.awt.Component c : getComponents()) {
            if (c instanceof JLabel && ((JLabel) c).getLabelFor() == campo) {
                return (JLabel) c;
            }
        }
        return null;
    }

    public FormularioEnLinea nuevaFila() {
        fila++;
        columna = 0;
        return this;
    }

    private GridBagConstraints restricciones(int filaGrilla) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = columna;
        c.gridy = filaGrilla;
        return c;
    }
}
