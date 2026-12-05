package Partidos;

import java.util.List;

import Excepciones.ClubException;
import Usuarios.Socio;

public class EstadisticaFutbol extends EstadisticaPartido {

    public static final String GOLES = "Goles";
    public static final String ASISTENCIAS = "Asistencias";
    public static final String AMARILLAS = "Tarjetas amarillas";
    public static final String ROJAS = "Tarjetas rojas";
    public static final List<String> NOMBRES = List.of(GOLES, ASISTENCIAS, AMARILLAS, ROJAS);
    public static final int MAXIMO_AMARILLAS = 2;

    private int goles;
    private int asistencias;
    private int tarjetasAmarillas;
    private boolean tarjetasRojas;

    public EstadisticaFutbol(Socio socio, int goles, int asistencias, int tarjetasAmarillas, boolean tarjetasRojas, Partido partido) {
        super(socio, partido);
        this.goles = goles;
        this.asistencias = asistencias;
        this.tarjetasAmarillas = tarjetasAmarillas;
        this.tarjetasRojas = tarjetasRojas;
    }

    public void registrarAmarilla() {
        validarAmarillas(tarjetasAmarillas + 1);
        this.tarjetasAmarillas++;
    }

    public void registrarRoja() {
        this.tarjetasRojas = true;
    }

    public boolean generaSuspension() {
        return this.tarjetasRojas || (this.tarjetasAmarillas >= 2);
    }

    @Override
    public List<String> getNombresEstadisticas() {
        return NOMBRES;
    }

    @Override
    public int getValor(String estadistica) {
        if (GOLES.equalsIgnoreCase(estadistica)) {
            return goles;
        }
        if (ASISTENCIAS.equalsIgnoreCase(estadistica)) {
            return asistencias;
        }
        if (AMARILLAS.equalsIgnoreCase(estadistica)) {
            return tarjetasAmarillas;
        }
        if (ROJAS.equalsIgnoreCase(estadistica)) {
            return tarjetasRojas ? 1 : 0;
        }
        throw estadisticaDesconocida(estadistica);
    }

    @Override
    public void registrarValor(String estadistica, int valor) {
        validarValor(valor);
        if (GOLES.equalsIgnoreCase(estadistica)) {
            goles = valor;
        } else if (ASISTENCIAS.equalsIgnoreCase(estadistica)) {
            asistencias = valor;
        } else if (AMARILLAS.equalsIgnoreCase(estadistica)) {
            tarjetasAmarillas = validarAmarillas(valor);
        } else if (ROJAS.equalsIgnoreCase(estadistica)) {
            tarjetasRojas = valor > 0;
        } else {
            throw estadisticaDesconocida(estadistica);
        }
    }

    private int validarAmarillas(int valor) {
        if (valor > MAXIMO_AMARILLAS) {
            throw new ClubException("Un jugador recibe como máximo " + MAXIMO_AMARILLAS
                    + " tarjetas amarillas por partido; la segunda ya implica su expulsión.");
        }
        return valor;
    }

    public int getGoles() {
        return goles;
    }

    public void setGoles(int goles) {
        this.goles = goles;
    }

    public int getAsistencias() {
        return asistencias;
    }

    public void setAsistencias(int asistencias) {
        this.asistencias = asistencias;
    }

    public int getTarjetasAmarillas() {
        return tarjetasAmarillas;
    }

    public void setTarjetasAmarillas(int tarjetasAmarillas) {
        this.tarjetasAmarillas = tarjetasAmarillas;
    }

    public boolean isTarjetasRojas() {
        return tarjetasRojas;
    }

    public void setTarjetasRojas(boolean tarjetasRojas) {
        this.tarjetasRojas = tarjetasRojas;
    }
}
