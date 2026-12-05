package interfaz.graficas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

import interfaz.componentes.Boton;
import interfaz.componentes.Estilo;
import interfaz.componentes.FlujoAjustable;
import interfaz.componentes.PanelTarjeta;

public class PanelGrafica extends PanelTarjeta {

    private final Grafica grafica;
    private final String titulo;
    private final JPanel filtros;

    public PanelGrafica(String titulo, Grafica grafica) {
        super(titulo);
        this.grafica = grafica;
        this.titulo = titulo;
        this.filtros = new JPanel(new FlujoAjustable(FlowLayout.LEFT, 12, 4));
        this.filtros.setOpaque(false);
        JPanel cuerpo = new JPanel(new BorderLayout(0, 8));
        cuerpo.setOpaque(false);
        cuerpo.add(filtros, BorderLayout.NORTH);
        cuerpo.add(grafica, BorderLayout.CENTER);
        setContenido(cuerpo);
        Boton verDatos = Boton.secundario("Ver datos", e -> mostrarTabla());
        verDatos.setToolTipText("Muestra los valores de la gráfica en una tabla");
        agregarAccion(verDatos);
    }

    public JPanel agregarFiltro(String etiqueta, JComponent control) {
        JPanel par = new JPanel(new BorderLayout(6, 0));
        par.setOpaque(false);
        if (etiqueta != null) {
            par.add(Estilo.etiqueta(etiqueta), BorderLayout.WEST);
        }
        par.add(control, BorderLayout.CENTER);
        filtros.add(par);
        return par;
    }

    public Grafica getGrafica() {
        return grafica;
    }

    private void mostrarTabla() {
        Window ventana = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(ventana, "Datos: " + titulo);
        JTable tabla = new JTable(grafica.modeloTabla());
        tabla.setRowHeight(26);
        tabla.setFont(Estilo.NORMAL);
        tabla.getTableHeader().setFont(Estilo.NEGRITA);
        tabla.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dialogo.add(scroll);
        dialogo.setSize(new Dimension(520, 360));
        dialogo.setLocationRelativeTo(this);
        dialogo.setModal(true);
        dialogo.setVisible(true);
    }
}
