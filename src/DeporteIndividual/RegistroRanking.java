package DeporteIndividual;

import java.time.LocalDate;

public class RegistroRanking {

    private final LocalDate fecha;
    private final boolean gano;
    private final int eloResultante;

    public RegistroRanking(LocalDate fecha, boolean gano, int eloResultante) {
        this.fecha = fecha;
        this.gano = gano;
        this.eloResultante = eloResultante;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public boolean isGano() {
        return gano;
    }

    public int getEloResultante() {
        return eloResultante;
    }
}
