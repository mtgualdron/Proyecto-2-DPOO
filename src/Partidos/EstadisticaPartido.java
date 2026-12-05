package Partidos;

import java.util.List;

import DeporteConjunto.DeporteConjunto;
import Excepciones.ClubException;
import Usuarios.Socio;

public abstract class EstadisticaPartido {

    protected Socio socio;
    protected Partido partido;

    public EstadisticaPartido(Socio socio) {
        this(socio, null);
    }

    public EstadisticaPartido(Socio socio, Partido partido) {
        this.socio = socio;
        this.partido = partido;
    }

    public static List<String> nombresPara(DeporteConjunto deporte) {
        if (deporte == null) {
            return List.of();
        }
        String nombre = deporte.getNombre();
        if (nombre.equalsIgnoreCase(DeporteConjunto.BALONCESTO)) {
            return EstadisticaBaloncesto.NOMBRES;
        }
        if (nombre.equalsIgnoreCase(DeporteConjunto.VOLEIBOL)) {
            return EstadisticaVoleibol.NOMBRES;
        }
        return EstadisticaFutbol.NOMBRES;
    }

    public static EstadisticaPartido crearPara(Partido partido, Socio socio) {
        if (partido == null || partido.getDeporte() == null) {
            throw new ClubException("El partido no tiene un deporte definido.");
        }
        String nombre = partido.getDeporte().getNombre();
        if (nombre.equalsIgnoreCase(DeporteConjunto.BALONCESTO)) {
            return new EstadisticaBaloncesto(socio, partido, 0, 0);
        }
        if (nombre.equalsIgnoreCase(DeporteConjunto.VOLEIBOL)) {
            return new EstadisticaVoleibol(socio, 0, 0, partido);
        }
        return new EstadisticaFutbol(socio, 0, 0, 0, false, partido);
    }

    public abstract List<String> getNombresEstadisticas();

    public abstract int getValor(String estadistica);

    public abstract void registrarValor(String estadistica, int valor);

    protected ClubException estadisticaDesconocida(String estadistica) {
        return new ClubException("La estadística '" + estadistica + "' no existe para este deporte.");
    }

    protected int validarValor(int valor) {
        if (valor < 0) {
            throw new ClubException("Las estadísticas no pueden ser negativas.");
        }
        return valor;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }

    public Partido getPartido() {
        return partido;
    }

    public void setPartido(Partido partido) {
        this.partido = partido;
    }
}
