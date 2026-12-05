package interfaz.socio;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.LayoutManager;

import javax.swing.JPanel;
import javax.swing.Scrollable;

import DeporteConjunto.ComposicionEquipo;
import DeporteIndividual.PartidoPractica;
import Partidos.ResultadoPartido;
import Usuarios.Socio;

final class UtilSocio {

    private UtilSocio() {
    }

    static String estado(ComposicionEquipo c) {
        if (!c.getJugador().isFisicoApto()) {
            return "No apto físicamente";
        }
        if (c.estaSuspendido()) {
            return "Suspendido";
        }
        return "Habilitado";
    }

    static javax.swing.JLabel nota(String texto, int ancho) {
        return interfaz.componentes.Estilo.etiquetaSecundaria("<html><div style='width:" + ancho + "px'>" + texto + "</div></html>");
    }

    static String resultado(PartidoPractica p, Socio s) {
        if (!p.isJugado()) {
            return "Pendiente";
        }
        return p.getGanador() == s ? "Ganado" : "Perdido";
    }

    static String resultado(ResultadoPartido r) {
        if (r == null) {
            return "Sin resultado";
        }
        switch (r) {
            case VICTORIA:
                return "Victoria";
            case DERROTA:
                return "Derrota";
            default:
                return "Empate";
        }
    }

    static class PanelDesplazable extends JPanel implements Scrollable {

        PanelDesplazable(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
            return Math.max(visible.height - 40, 40);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
