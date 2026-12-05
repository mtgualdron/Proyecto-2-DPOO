package interfaz.graficas;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.jupiter.api.Test;

import reportes.DatosGrafica;
import reportes.PuntoDispersion;

public class GraficasTest {

    private static void pintar(Grafica g) {
        g.setSize(640, 400);
        BufferedImage img = new BufferedImage(640, 400, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        assertDoesNotThrow(() -> g.paint(g2));
        g2.dispose();
    }

    private static DatosGrafica resultados(double v, double d, double e) {
        DatosGrafica datos = new DatosGrafica(List.of("Victorias", "Derrotas", "Empates"));
        datos.agregarSerie("Partidos", List.of(v, d, e));
        return datos;
    }

    @Test
    void pastelConYSinDatos() {
        GraficaPastel pastel = new GraficaPastel("Resultados");
        pintar(pastel);
        pastel.setDatos(resultados(0, 0, 0));
        pintar(pastel);
        assertEquals(0, pastel.modeloTabla().getRowCount());
        pastel.setDatos(resultados(5, 3, 2));
        pintar(pastel);
        assertEquals(3, pastel.modeloTabla().getRowCount());
        assertEquals("50 %", pastel.modeloTabla().getValueAt(0, 2));
    }

    @Test
    void barrasAgrupadas() {
        DatosGrafica datos = new DatosGrafica(List.of("01/11", "02/11", "03/11"));
        datos.agregarSerie("Tienda", List.of(1000.0, 0.0, 2500.0));
        datos.agregarSerie("Cafetería", List.of(300.0, 800.0, Double.NaN));
        GraficaBarras barras = new GraficaBarras(null);
        barras.setFormatos(Grafica::monedaCompacta, Grafica::monedaCompacta);
        barras.setDatos(datos);
        pintar(barras);
        assertEquals(3, barras.modeloTabla().getColumnCount());
        assertEquals("", barras.modeloTabla().getValueAt(2, 2));
    }

    @Test
    void lineasConHuecos() {
        DatosGrafica datos = new DatosGrafica(List.of("S1", "S2", "S3", "S4"));
        datos.agregarSerie("laura", List.of(Double.NaN, 1250.0, 1265.0, 1280.0));
        datos.agregarSerie("sofia", List.of(1000.0, Double.NaN, 985.0, 970.0));
        GraficaLineas lineas = new GraficaLineas("ELO");
        lineas.setDatos(datos);
        pintar(lineas);
        assertEquals("sin datos", lineas.modeloTabla().getValueAt(0, 1));
        DatosGrafica vacia = new DatosGrafica(List.of("S1"));
        vacia.agregarSerie("x", List.of(Double.NaN));
        lineas.setDatos(vacia);
        pintar(lineas);
        assertEquals(0, lineas.modeloTabla().getRowCount());
    }

    @Test
    void dispersionConPuntosSuperpuestos() {
        GraficaDispersion dispersion = new GraficaDispersion(null);
        dispersion.setPuntos(List.of(new PuntoDispersion("a1", 85, 0, 3), new PuntoDispersion("a3", 85, 0, 3),
                new PuntoDispersion("a5", 100, 0.6, 8)));
        dispersion.ajustarRangoX(0, 100, 10);
        pintar(dispersion);
        assertEquals(3, dispersion.modeloTabla().getRowCount());
    }

    @Test
    void escalasRedondeadas() {
        double[] t = Grafica.ticks(0, 7, 5, true);
        assertEquals(0, t[0]);
        assertTrue(t[t.length - 1] >= 7);
        for (int i = 1; i < t.length; i++) {
            assertEquals(Math.rint(t[i]), t[i]);
        }
        double[] elo = Grafica.ticks(860, 1560, 5, true);
        assertTrue(elo[0] <= 860 && elo[elo.length - 1] >= 1560);
        assertEquals("$1,2 M", Grafica.monedaCompacta(1_234_567));
        assertEquals("$45 mil", Grafica.monedaCompacta(45_000));
    }
}
