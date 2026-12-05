package interfaz.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

public class DivisionProporcional implements LayoutManager {

    private final boolean horizontal;
    private final double peso;
    private final int espacio;

    public DivisionProporcional(boolean horizontal, double peso, int espacio) {
        this.horizontal = horizontal;
        this.peso = peso;
        this.espacio = espacio;
    }

    @Override
    public void addLayoutComponent(String nombre, Component componente) {
    }

    @Override
    public void removeLayoutComponent(Component componente) {
    }

    @Override
    public Dimension preferredLayoutSize(Container padre) {
        return medir(padre, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container padre) {
        return medir(padre, false);
    }

    private Dimension medir(Container padre, boolean preferido) {
        int principal = 0;
        int cruzado = 0;
        Component[] hijos = padre.getComponents();
        for (Component c : hijos) {
            Dimension d = preferido ? c.getPreferredSize() : c.getMinimumSize();
            principal += horizontal ? d.width : d.height;
            cruzado = Math.max(cruzado, horizontal ? d.height : d.width);
        }
        principal += Math.max(0, hijos.length - 1) * espacio;
        Insets in = padre.getInsets();
        return horizontal
                ? new Dimension(principal + in.left + in.right, cruzado + in.top + in.bottom)
                : new Dimension(cruzado + in.left + in.right, principal + in.top + in.bottom);
    }

    @Override
    public void layoutContainer(Container padre) {
        Component[] hijos = padre.getComponents();
        if (hijos.length == 0) {
            return;
        }
        Insets in = padre.getInsets();
        int ancho = padre.getWidth() - in.left - in.right;
        int alto = padre.getHeight() - in.top - in.bottom;
        if (hijos.length == 1) {
            hijos[0].setBounds(in.left, in.top, ancho, alto);
            return;
        }
        int total = (horizontal ? ancho : alto) - espacio;
        int primero = (int) Math.round(total * peso);
        if (horizontal) {
            hijos[0].setBounds(in.left, in.top, primero, alto);
            hijos[1].setBounds(in.left + primero + espacio, in.top, total - primero, alto);
        } else {
            hijos[0].setBounds(in.left, in.top, ancho, primero);
            hijos[1].setBounds(in.left, in.top + primero + espacio, ancho, total - primero);
        }
    }
}
