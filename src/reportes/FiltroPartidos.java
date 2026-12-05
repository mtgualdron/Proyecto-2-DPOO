package reportes;

import java.time.LocalDate;

import Competencias.Competencia;
import Partidos.Partido;
import Partidos.PartidoCompetencia;
import Partidos.PartidoInterno;

public class FiltroPartidos {

    private TipoCompetencia tipo;
    private Competencia competencia;
    private LocalDate desde;
    private LocalDate hasta;

    public FiltroPartidos() {
        this.tipo = TipoCompetencia.TODOS;
    }

    public static FiltroPartidos todos() {
        return new FiltroPartidos();
    }

    public FiltroPartidos conTipo(TipoCompetencia tipo) {
        this.tipo = tipo == null ? TipoCompetencia.TODOS : tipo;
        return this;
    }

    public FiltroPartidos conCompetencia(Competencia competencia) {
        this.competencia = competencia;
        if (competencia != null) {
            this.tipo = TipoCompetencia.COMPETENCIAS;
        }
        return this;
    }

    public FiltroPartidos entre(LocalDate desde, LocalDate hasta) {
        this.desde = desde;
        this.hasta = hasta;
        return this;
    }

    public boolean acepta(Partido p) {
        if (p == null) {
            return false;
        }
        if (tipo == TipoCompetencia.INTERNOS && !(p instanceof PartidoInterno)) {
            return false;
        }
        if (tipo == TipoCompetencia.COMPETENCIAS) {
            if (!(p instanceof PartidoCompetencia)) {
                return false;
            }
            if (competencia != null && ((PartidoCompetencia) p).getCompetencia() != competencia) {
                return false;
            }
        }
        return aceptaFecha(p.getFechaLocal());
    }

    public boolean aceptaFecha(LocalDate fecha) {
        if (fecha == null) {
            return desde == null && hasta == null;
        }
        if (desde != null && fecha.isBefore(desde)) {
            return false;
        }
        return hasta == null || !fecha.isAfter(hasta);
    }

    public TipoCompetencia getTipo() {
        return tipo;
    }

    public Competencia getCompetencia() {
        return competencia;
    }

    public LocalDate getDesde() {
        return desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }
}
