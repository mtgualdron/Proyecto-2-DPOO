package Partidos;

import java.util.List;

import Usuarios.Socio;

public class EstadisticaVoleibol extends EstadisticaPartido {

    public static final String ACES = "Aces";
    public static final String BLOQUEOS = "Bloqueos";
    public static final List<String> NOMBRES = List.of(ACES, BLOQUEOS);

    private int aces;
    private int bloques;

    public EstadisticaVoleibol(Socio socio, int aces, int bloques, Partido partido) {
        super(socio, partido);
        this.aces = aces;
        this.bloques = bloques;
    }

    @Override
    public List<String> getNombresEstadisticas() {
        return NOMBRES;
    }

    @Override
    public int getValor(String estadistica) {
        if (ACES.equalsIgnoreCase(estadistica)) {
            return aces;
        }
        if (BLOQUEOS.equalsIgnoreCase(estadistica)) {
            return bloques;
        }
        throw estadisticaDesconocida(estadistica);
    }

    @Override
    public void registrarValor(String estadistica, int valor) {
        validarValor(valor);
        if (ACES.equalsIgnoreCase(estadistica)) {
            aces = valor;
        } else if (BLOQUEOS.equalsIgnoreCase(estadistica)) {
            bloques = valor;
        } else {
            throw estadisticaDesconocida(estadistica);
        }
    }

    public int getAces() {
        return aces;
    }

    public void setAces(int aces) {
        this.aces = aces;
    }

    public int getBloques() {
        return bloques;
    }

    public void setBloques(int bloques) {
        this.bloques = bloques;
    }
}
