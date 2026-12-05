package Partidos;

import java.util.ArrayList;
import java.util.Date;

import Competencias.Competencia;
import Competencias.EquipoExterno;
import DeporteConjunto.Equipo;
import Excepciones.ClubException;

public class PartidoCompetencia extends Partido {

    public static final String TIPO = "COMPETENCIA";

    private final Equipo equipoClub;
    private final EquipoExterno equipoExterno;
    private final Competencia competencia;
    private String escenario;
    private final boolean clubEsLocal;

    public PartidoCompetencia(Date fecha, Equipo equipoClub, EquipoExterno equipoExterno, Competencia competencia,
            String escenario, boolean clubEsLocal) {
        super(fecha, equipoClub == null ? null : equipoClub.getDeporte());
        if (equipoClub == null || equipoExterno == null || competencia == null) {
            throw new ClubException("Para el partido de competencia se necesita el equipo del club, el rival y la competencia.");
        }
        this.equipoClub = equipoClub;
        this.equipoExterno = equipoExterno;
        this.competencia = competencia;
        this.escenario = escenario == null ? "" : escenario.trim();
        this.clubEsLocal = clubEsLocal;
        this.equiposParticipantes = new ArrayList<>();
        this.equiposParticipantes.add(equipoClub);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public boolean juegaDeLocal(Equipo equipo) {
        return equipo == equipoClub ? clubEsLocal : !clubEsLocal;
    }

    @Override
    public String getNombreLocal() {
        return clubEsLocal ? equipoClub.getNombre() : equipoExterno.getNombre();
    }

    @Override
    public String getNombreVisitante() {
        return clubEsLocal ? equipoExterno.getNombre() : equipoClub.getNombre();
    }

    public void registrarMarcadorClub(int golesClub, int golesRival) {
        if (clubEsLocal) {
            registrarMarcador(golesClub, golesRival);
        } else {
            registrarMarcador(golesRival, golesClub);
        }
    }

    public Equipo getEquipoClub() {
        return equipoClub;
    }

    public EquipoExterno getEquipoExterno() {
        return equipoExterno;
    }

    public String getInstitucionRival() {
        return equipoExterno.getClub();
    }

    public Competencia getCompetencia() {
        return competencia;
    }

    public String getEscenario() {
        return escenario;
    }

    public void setEscenario(String escenario) {
        this.escenario = escenario;
    }

    public boolean isClubEsLocal() {
        return clubEsLocal;
    }
}
