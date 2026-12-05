package Partidos;

import java.util.Date;
import java.util.List;

import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;

public class PartidoInterno extends Partido {

    public static final String TIPO = "INTERNO";

    public PartidoInterno(Date fecha, DeporteConjunto deporte, List<Equipo> equiposParticipantes) {
        super(fecha, deporte);
        this.equiposParticipantes = equiposParticipantes;
    }

    public Equipo getLocal() {
        return equiposParticipantes.get(0);
    }

    public Equipo getVisitante() {
        return equiposParticipantes.get(1);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public boolean juegaDeLocal(Equipo equipo) {
        return !equiposParticipantes.isEmpty() && equiposParticipantes.get(0) == equipo;
    }

    @Override
    public String getNombreLocal() {
        return getLocal().getNombre();
    }

    @Override
    public String getNombreVisitante() {
        return getVisitante().getNombre();
    }
}
