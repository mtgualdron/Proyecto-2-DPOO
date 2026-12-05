package interfaz.componentes;

import java.awt.BorderLayout;
import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public final class Dialogos {

    private Dialogos() {
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje == null ? "Ocurrió un error inesperado." : mensaje,
                "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Club Deportivo Séneca", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static boolean formulario(Component padre, String titulo, JComponent contenido) {
        JPanel envoltura = new JPanel(new BorderLayout());
        envoltura.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        envoltura.add(contenido, BorderLayout.CENTER);
        return JOptionPane.showConfirmDialog(padre, envoltura, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    public static int entero(String texto, String nombreCampo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new Excepciones.ClubException("El campo '" + nombreCampo + "' debe ser un número entero.");
        }
    }

    public static double decimal(String texto, String nombreCampo) {
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new Excepciones.ClubException("El campo '" + nombreCampo + "' debe ser un número.");
        }
    }

    public static <T> T requerido(T valor, String nombreCampo) {
        if (valor == null) {
            throw new Excepciones.ClubException("Selecciona " + nombreCampo + ".");
        }
        return valor;
    }
}
