package Partidos;

public enum ResultadoPartido {
    VICTORIA("Victorias"),
    DERROTA("Derrotas"),
    EMPATE("Empates");

    private final String plural;

    ResultadoPartido(String plural) {
        this.plural = plural;
    }

    public String getPlural() {
        return plural;
    }
}
