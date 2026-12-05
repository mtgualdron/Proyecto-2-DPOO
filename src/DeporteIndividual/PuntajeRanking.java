package DeporteIndividual;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import Excepciones.ClubException;
import Usuarios.Socio;

public class PuntajeRanking {

    public static final int cambio_por_partid = 15;

    private int elo;
    private int eloInicial;
    private LocalDate fechaInicio;
    private final Socio socio;
    private final DisciplinaIndividual disciplina;
    private final List<RegistroRanking> historial;

    public PuntajeRanking(Socio socio, DisciplinaIndividual disciplina, int elo) throws ClubException {
        if (socio == null || disciplina == null) {
            throw new ClubException("Para llevar un ranking necesitamos al socio y la disciplina.");
        }
        if (elo < 0) {
            throw new ClubException("El puntaje ELO no puede ser negativo.");
        }
        this.socio = socio;
        this.disciplina = disciplina;
        this.elo = elo;
        this.eloInicial = elo;
        this.fechaInicio = LocalDate.now();
        this.historial = new ArrayList<>();
    }

    public void establecerInicio(int eloInicial, LocalDate fecha) {
        if (eloInicial < 0) {
            throw new ClubException("El puntaje ELO no puede ser negativo.");
        }
        this.eloInicial = eloInicial;
        this.elo = eloInicial;
        this.fechaInicio = fecha == null ? LocalDate.now() : fecha;
        this.historial.clear();
        InscripcionIndividual ins = disciplina.getInscripcion(socio);
        if (ins != null) {
            ins.actualizarNivelPorElo(eloInicial);
        }
    }

    public void actualizar(boolean gano) {
        actualizar(gano, LocalDate.now());
    }

    public void actualizar(boolean gano, LocalDate fecha) {
        elo = Math.max(0, elo + (gano ? cambio_por_partid : -cambio_por_partid));
        historial.add(new RegistroRanking(fecha == null ? LocalDate.now() : fecha, gano, elo));
        InscripcionIndividual ins = disciplina.getInscripcion(socio);
        if (ins != null) {
            ins.actualizarNivelPorElo(elo);
        }
    }

    public List<RegistroRanking> getEvolucion() {
        List<RegistroRanking> ordenado = new ArrayList<>(historial);
        ordenado.sort(Comparator.comparing(RegistroRanking::getFecha));
        List<RegistroRanking> evolucion = new ArrayList<>();
        int actual = eloInicial;
        for (RegistroRanking r : ordenado) {
            actual = Math.max(0, actual + (r.isGano() ? cambio_por_partid : -cambio_por_partid));
            evolucion.add(new RegistroRanking(r.getFecha(), r.isGano(), actual));
        }
        return evolucion;
    }

    public int eloEn(LocalDate fecha) {
        int valor = eloInicial;
        for (RegistroRanking r : getEvolucion()) {
            if (r.getFecha().isAfter(fecha)) {
                break;
            }
            valor = r.getEloResultante();
        }
        return valor;
    }

    public int getElo() {
        return elo;
    }

    public int getEloInicial() {
        return eloInicial;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public Socio getSocio() {
        return socio;
    }

    public DisciplinaIndividual getDisciplina() {
        return disciplina;
    }
}
