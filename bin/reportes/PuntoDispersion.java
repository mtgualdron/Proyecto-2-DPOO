package reportes;

public class PuntoDispersion {

    private final String etiqueta;
    private final double x;
    private final double y;
    private final int tamano;

    public PuntoDispersion(String etiqueta, double x, double y, int tamano) {
        this.etiqueta = etiqueta;
        this.x = x;
        this.y = y;
        this.tamano = tamano;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getTamano() {
        return tamano;
    }
}
