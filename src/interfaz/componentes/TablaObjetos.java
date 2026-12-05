package interfaz.componentes;

import java.awt.Color;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

public class TablaObjetos<T> extends JScrollPane {

    public interface EdicionCelda<T> {
        void editar(T objeto, int columna, Object valor);
    }

    private final Function<T, Object[]> mapeador;
    private final List<T> datos;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final Map<Integer, Class<?>> editables;
    private boolean edicionHabilitada;
    private boolean cargando;
    private EdicionCelda<T> alEditar;

    public TablaObjetos(String[] columnas, Function<T, Object[]> mapeador) {
        this.mapeador = mapeador;
        this.datos = new ArrayList<>();
        this.editables = new HashMap<>();
        this.edicionHabilitada = true;
        this.modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return edicionHabilitada && editables.containsKey(columna);
            }

            @Override
            public Class<?> getColumnClass(int columna) {
                if (editables.containsKey(columna)) {
                    return editables.get(columna);
                }
                for (int f = 0; f < getRowCount(); f++) {
                    Object v = getValueAt(f, columna);
                    if (v != null) {
                        return v instanceof Number ? Number.class : v instanceof Boolean ? Boolean.class : Object.class;
                    }
                }
                return Object.class;
            }
        };
        this.tabla = new JTable(modelo);
        configurar();
        modelo.addTableModelListener(e -> {
            if (cargando || alEditar == null || e.getType() != TableModelEvent.UPDATE) {
                return;
            }
            int fila = e.getFirstRow();
            int columna = e.getColumn();
            if (fila >= 0 && fila < datos.size() && columna >= 0) {
                alEditar.editar(datos.get(fila), columna, modelo.getValueAt(fila, columna));
            }
        });
        setViewportView(tabla);
        setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        getViewport().setBackground(Estilo.SUPERFICIE);
    }

    private void configurar() {
        tabla.setFont(Estilo.NORMAL);
        tabla.setRowHeight(28);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(0xEDF0F4));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(Estilo.SELECCION);
        tabla.setSelectionForeground(Estilo.TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(true);
        tabla.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setReorderingAllowed(false);
        encabezado.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, f, c);
                l.setFont(Estilo.NEGRITA);
                l.setBackground(new Color(0xF1F4F8));
                l.setForeground(Estilo.TEXTO);
                l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.BORDE),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));
                return l;
            }
        });
        DefaultTableCellRenderer celdas = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, f, c);
                l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                l.setHorizontalAlignment(v instanceof Number ? JLabel.RIGHT : JLabel.LEFT);
                if (v instanceof Number) {
                    l.setText(Estilo.numero(((Number) v).doubleValue()));
                }
                if (!sel) {
                    l.setBackground(f % 2 == 0 ? Estilo.SUPERFICIE : Estilo.FILA_ALTERNA);
                }
                boolean editable = t.isCellEditable(f, c) && !(v instanceof Boolean);
                l.setForeground(editable && !sel ? Estilo.PRIMARIO_OSCURO : Estilo.TEXTO);
                return l;
            }
        };
        tabla.setDefaultRenderer(Object.class, celdas);
        tabla.setDefaultRenderer(Number.class, celdas);
        tabla.setDefaultRenderer(Boolean.class, new RenderCasilla());
    }

    private static final class RenderCasilla extends JCheckBox implements TableCellRenderer {
        private RenderCasilla() {
            setHorizontalAlignment(JCheckBox.CENTER);
            setBorderPainted(false);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
            setSelected(Boolean.TRUE.equals(v));
            setEnabled(t.isCellEditable(f, c));
            setBackground(sel ? Estilo.SELECCION : f % 2 == 0 ? Estilo.SUPERFICIE : Estilo.FILA_ALTERNA);
            return this;
        }
    }

    public void setDatos(Collection<? extends T> nuevos) {
        terminarEdicion();
        cargando = true;
        datos.clear();
        modelo.setRowCount(0);
        for (T t : nuevos) {
            datos.add(t);
            modelo.addRow(mapeador.apply(t));
        }
        cargando = false;
    }

    public List<T> getDatos() {
        return new ArrayList<>(datos);
    }

    public T getSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        return datos.get(tabla.convertRowIndexToModel(fila));
    }

    public void alSeleccionar(Consumer<T> accion) {
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                accion.accept(getSeleccionado());
            }
        });
    }

    public void setColumnaEditable(int columna, Class<?> tipo) {
        editables.put(columna, tipo);
    }

    public void setOpcionesColumna(int columna, Object[] opciones) {
        editables.put(columna, Object.class);
        JComboBox<Object> combo = new JComboBox<>(opciones);
        combo.setFont(Estilo.NORMAL);
        tabla.getColumnModel().getColumn(columna).setCellEditor(new DefaultCellEditor(combo));
    }

    public void setEdicionHabilitada(boolean habilitada) {
        terminarEdicion();
        edicionHabilitada = habilitada;
        tabla.repaint();
    }

    public void alEditar(EdicionCelda<T> accion) {
        this.alEditar = accion;
    }

    public void terminarEdicion() {
        if (tabla.isEditing() && !tabla.getCellEditor().stopCellEditing()) {
            tabla.getCellEditor().cancelCellEditing();
        }
    }

    public void setAnchoColumna(int columna, int ancho) {
        tabla.getColumnModel().getColumn(columna).setPreferredWidth(ancho);
    }

    public JTable getTabla() {
        return tabla;
    }

    public int getCantidad() {
        return datos.size();
    }
}
