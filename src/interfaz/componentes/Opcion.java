package interfaz.componentes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import javax.swing.JComboBox;

public final class Opcion<T> {

    private final String etiqueta;
    private final T valor;

    public Opcion(String etiqueta, T valor) {
        this.etiqueta = etiqueta;
        this.valor = valor;
    }

    public static <T> List<Opcion<T>> lista(String etiquetaTodos, Collection<? extends T> valores) {
        List<Opcion<T>> opciones = new ArrayList<>();
        if (etiquetaTodos != null) {
            opciones.add(new Opcion<>(etiquetaTodos, null));
        }
        for (T v : valores) {
            opciones.add(new Opcion<>(String.valueOf(v), v));
        }
        return opciones;
    }

    @SuppressWarnings("unchecked")
    public static <T> T valorDe(JComboBox<Opcion<T>> combo) {
        Object seleccionado = combo.getSelectedItem();
        return seleccionado == null ? null : ((Opcion<T>) seleccionado).getValor();
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public T getValor() {
        return valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Opcion)) {
            return false;
        }
        Opcion<?> otra = (Opcion<?>) o;
        return Objects.equals(etiqueta, otra.etiqueta) && Objects.equals(valor, otra.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(etiqueta, valor);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
