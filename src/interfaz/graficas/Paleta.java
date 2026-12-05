package interfaz.graficas;

import java.awt.Color;

public final class Paleta {

    private static final Color[] CATEGORICA = {
            new Color(0x257DE0),
            new Color(0xF47230),
            new Color(0x00B894),
            new Color(0xF2A600),
            new Color(0xEE7FAC),
            new Color(0x008A17),
            new Color(0x6A4CE2),
            new Color(0xEC4647)
    };

    public static final Color OTROS = new Color(0x9AA5B1);
    public static final Color VICTORIA = new Color(0x008A17);
    public static final Color DERROTA = new Color(0xDC3C3D);
    public static final Color EMPATE = new Color(0x9AA5B1);
    public static final Color GRILLA = new Color(0xEDF0F3);
    public static final Color EJE = new Color(0xC3C9D2);
    public static final Color GUIA = new Color(0x8A94A3);

    private Paleta() {
    }

    public static int maximoSeries() {
        return CATEGORICA.length;
    }

    public static Color serie(int indice) {
        return indice >= 0 && indice < CATEGORICA.length ? CATEGORICA[indice] : OTROS;
    }

    public static Color atenuado(Color c) {
        int r = (c.getRed() + 255 * 2) / 3;
        int g = (c.getGreen() + 255 * 2) / 3;
        int b = (c.getBlue() + 255 * 2) / 3;
        return new Color(r, g, b);
    }
}
