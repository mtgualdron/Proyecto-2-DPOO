package interfaz.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;

import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

public class FlujoAjustable extends FlowLayout {

    public FlujoAjustable(int alineacion, int espacioH, int espacioV) {
        super(alineacion, espacioH, espacioV);
    }

    @Override
    public Dimension preferredLayoutSize(Container destino) {
        return calcular(destino, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container destino) {
        Dimension minimo = calcular(destino, false);
        minimo.width -= getHgap() + 1;
        return minimo;
    }

    private Dimension calcular(Container destino, boolean preferido) {
        synchronized (destino.getTreeLock()) {
            int anchoDisponible = destino.getSize().width;
            Container actual = destino;
            while (actual.getSize().width == 0 && actual.getParent() != null) {
                actual = actual.getParent();
            }
            anchoDisponible = actual.getSize().width;
            if (anchoDisponible == 0) {
                anchoDisponible = Integer.MAX_VALUE;
            }
            Insets bordes = destino.getInsets();
            int maximo = anchoDisponible - (bordes.left + bordes.right + getHgap() * 2);
            Dimension total = new Dimension(0, 0);
            int anchoFila = 0;
            int altoFila = 0;
            for (int i = 0; i < destino.getComponentCount(); i++) {
                Component c = destino.getComponent(i);
                if (!c.isVisible()) {
                    continue;
                }
                Dimension d = preferido ? c.getPreferredSize() : c.getMinimumSize();
                if (anchoFila + d.width > maximo) {
                    agregarFila(total, anchoFila, altoFila);
                    anchoFila = 0;
                    altoFila = 0;
                }
                if (anchoFila != 0) {
                    anchoFila += getHgap();
                }
                anchoFila += d.width;
                altoFila = Math.max(altoFila, d.height);
            }
            agregarFila(total, anchoFila, altoFila);
            total.width += bordes.left + bordes.right + getHgap() * 2;
            total.height += bordes.top + bordes.bottom + getVgap() * 2;
            Container scroll = (Container) SwingUtilities.getAncestorOfClass(JScrollPane.class, destino);
            if (scroll != null && destino.isValid()) {
                total.width -= getHgap() + 1;
            }
            return total;
        }
    }

    private void agregarFila(Dimension total, int anchoFila, int altoFila) {
        total.width = Math.max(total.width, anchoFila);
        if (total.height > 0) {
            total.height += getVgap();
        }
        total.height += altoFila;
    }
}
