package interfaz.componentes;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.Border;

public final class Estilo {

    public static final Color PRIMARIO = new Color(0x1E5AA8);
    public static final Color PRIMARIO_OSCURO = new Color(0x0F2A44);
    public static final Color PRIMARIO_SUAVE = new Color(0xE3ECF7);
    public static final Color FONDO = new Color(0xF5F7FA);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color MENU = new Color(0xEEF1F5);
    public static final Color BORDE = new Color(0xDCE1E8);
    public static final Color TEXTO = new Color(0x1F2937);
    public static final Color TEXTO_SECUNDARIO = new Color(0x6B7280);
    public static final Color EXITO = new Color(0x1B7F4B);
    public static final Color ALERTA = new Color(0xB7791F);
    public static final Color ERROR = new Color(0xB00020);
    public static final Color FILA_ALTERNA = new Color(0xF8FAFC);
    public static final Color SELECCION = new Color(0xD6E4F5);

    private static final String FAMILIA = elegirFamilia();

    public static final Font TITULO = new Font(FAMILIA, Font.BOLD, 22);
    public static final Font SUBTITULO = new Font(FAMILIA, Font.PLAIN, 13);
    public static final Font TITULO_TARJETA = new Font(FAMILIA, Font.BOLD, 14);
    public static final Font NORMAL = new Font(FAMILIA, Font.PLAIN, 13);
    public static final Font NEGRITA = new Font(FAMILIA, Font.BOLD, 13);
    public static final Font PEQUENA = new Font(FAMILIA, Font.PLAIN, 11);
    public static final Font VALOR_GRANDE = new Font(FAMILIA, Font.BOLD, 26);

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Estilo() {
    }

    private static String elegirFamilia() {
        List<String> disponibles = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String candidata : new String[]{"Segoe UI", "Helvetica Neue", "Helvetica", "Arial"}) {
            if (disponibles.contains(candidata)) {
                return candidata;
            }
        }
        return Font.SANS_SERIF;
    }

    public static String getFamilia() {
        return FAMILIA;
    }

    public static Font fuente(int estilo, int tamano) {
        return new Font(FAMILIA, estilo, tamano);
    }

    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(NORMAL);
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel etiquetaSecundaria(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(PEQUENA);
        l.setForeground(TEXTO_SECUNDARIO);
        return l;
    }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(TITULO);
        l.setForeground(TEXTO);
        return l;
    }

    public static JTextField campoTexto(int columnas) {
        JTextField campo = new JTextField(columnas);
        estilizarCampo(campo);
        return campo;
    }

    public static JPasswordField campoContrasena(int columnas) {
        JPasswordField campo = new JPasswordField(columnas);
        estilizarCampo(campo);
        return campo;
    }

    public static void estilizarCampo(JTextField campo) {
        campo.setFont(NORMAL);
        campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    public static <T> JComboBox<T> combo(Collection<? extends T> elementos) {
        JComboBox<T> combo = new JComboBox<>();
        combo.setFont(NORMAL);
        for (T e : elementos) {
            combo.addItem(e);
        }
        return combo;
    }

    public static <T> void recargarCombo(JComboBox<T> combo, Collection<? extends T> elementos) {
        Object seleccionado = combo.getSelectedItem();
        combo.removeAllItems();
        for (T e : elementos) {
            combo.addItem(e);
        }
        if (seleccionado != null) {
            combo.setSelectedItem(seleccionado);
        }
    }

    public static Border bordeTarjeta() {
        return BorderFactory.createCompoundBorder(new BordeRedondeado(BORDE, 10), BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    public static String moneda(double valor) {
        NumberFormat f = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
        f.setMaximumFractionDigits(0);
        return f.format(valor);
    }

    public static String numero(double valor) {
        NumberFormat f = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO"));
        f.setMaximumFractionDigits(valor == Math.rint(valor) ? 0 : 1);
        return f.format(valor);
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(FORMATO_FECHA);
    }

    public static String fechaHora(LocalDateTime fecha) {
        return fecha == null ? "" : fecha.format(FORMATO_FECHA_HORA);
    }

    public static String siNo(boolean valor) {
        return valor ? "Sí" : "No";
    }
}
