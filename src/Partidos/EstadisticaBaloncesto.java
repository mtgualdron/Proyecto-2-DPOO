package Partidos;

import java.util.List;

import Usuarios.Socio;

public class EstadisticaBaloncesto extends EstadisticaPartido {

    public static final String PUNTOS = "Puntos";
    public static final String REBOTES = "Rebotes";
    public static final List<String> NOMBRES = List.of(PUNTOS, REBOTES);

    private int puntos;
    private int rebotes;

    public EstadisticaBaloncesto(Socio socio, Partido partido, int puntos, int rebotes) {
        super(socio, partido);
        this.puntos = puntos;
        this.rebotes = rebotes;
    }

    public void sumarPuntos(int cantidad) {
        if (cantidad > 0) {
            this.puntos += cantidad;
        }
    }

    @Override
    public List<String> getNombresEstadisticas() {
        return NOMBRES;
    }

    @Override
    public int getValor(String estadistica) {
        if (PUNTOS.equalsIgnoreCase(estadistica)) {
            return puntos;
        }
        if (REBOTES.equalsIgnoreCase(estadistica)) {
            return rebotes;
        }
        throw estadisticaDesconocida(estadistica);
    }

    @Override
    public void registrarValor(String estadistica, int valor) {
        validarValor(valor);
        if (PUNTOS.equalsIgnoreCase(estadistica)) {
            puntos = valor;
        } else if (REBOTES.equalsIgnoreCase(estadistica)) {
            rebotes = valor;
        } else {
            throw estadisticaDesconocida(estadistica);
        }
    }

    public int getPuntos() {
        return puntos;
    }

    public void setPuntos(int puntos) {
        this.puntos = puntos;
    }

    public int getRebotes() {
        return rebotes;
    }

    public void setRebotes(int rebotes) {
        this.rebotes = rebotes;
    }
}
