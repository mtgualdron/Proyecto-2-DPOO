package reportes;

public enum TipoCompetencia {
    TODOS("Todos los partidos"),
    INTERNOS("Solo partidos internos"),
    COMPETENCIAS("Solo competencias oficiales");

    private final String descripcion;

    TipoCompetencia(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
