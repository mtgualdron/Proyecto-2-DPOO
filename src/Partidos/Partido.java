package Partidos;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import Excepciones.ClubException;
import Usuarios.Socio;

public abstract class Partido {

    private Date fecha;
    private int marcadorLocal;
    private int marcadorVisitante;
    private DeporteConjunto deporte;
    private List<EstadisticaPartido> estadisticas;
    private List<Socio> participantes;
    protected List<Equipo> equiposParticipantes;

    public Partido(Date fecha, DeporteConjunto deporte) {
        this.fecha = fecha;
        this.deporte = deporte;
        this.marcadorLocal = 0;
        this.marcadorVisitante = 0;
        this.estadisticas = new ArrayList<EstadisticaPartido>();
        this.participantes = new ArrayList<Socio>();
    }

    public abstract String getTipo();

    public abstract boolean juegaDeLocal(Equipo equipo);

    public abstract String getNombreLocal();

    public abstract String getNombreVisitante();

    public Date getFecha() {
        return fecha;
    }

    public LocalDate getFechaLocal() {
        return fecha == null ? null : fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public int getMarcadorLocal() {
        return marcadorLocal;
    }

    public int getMarcadorVisitante() {
        return marcadorVisitante;
    }

    public String getMarcador() {
        return marcadorLocal + " - " + marcadorVisitante;
    }

    public DeporteConjunto getDeporte() {
        return deporte;
    }

    public void setDeporte(DeporteConjunto deporte) {
        this.deporte = deporte;
    }

    public List<Socio> getParticipantes() {
        return participantes;
    }

    public void agregarParticipante(Socio socio) {
        if (socio != null && !participantes.contains(socio)) {
            this.participantes.add(socio);
        }
    }

    public List<Equipo> getEquiposParticipantes() {
        if (equiposParticipantes == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(equiposParticipantes);
    }

    public boolean participa(Equipo equipo) {
        return equiposParticipantes != null && equiposParticipantes.contains(equipo);
    }

    public boolean puedeJugarse(Equipo equipo) {
        if (equiposParticipantes == null || equiposParticipantes.isEmpty()) {
            return false;
        }
        for (Equipo e : equiposParticipantes) {
            if (e != null && !e.cumpleMinimoJugadores()) {
                return false;
            }
        }
        return true;
    }

    public void registrarMarcador(int local, int visitante) {
        if (local < 0 || visitante < 0) {
            throw new ClubException("El marcador no puede tener valores negativos.");
        }
        if (local == visitante && deporte != null && !deporte.permiteEmpate()) {
            throw new ClubException("Un partido de " + deporte.getNombre() + " no puede terminar en empate.");
        }
        this.marcadorLocal = local;
        this.marcadorVisitante = visitante;
    }

    public boolean hayEmpate() {
        return this.marcadorLocal == this.marcadorVisitante;
    }

    public int golesAFavor(Equipo equipo) {
        return juegaDeLocal(equipo) ? marcadorLocal : marcadorVisitante;
    }

    public int golesEnContra(Equipo equipo) {
        return juegaDeLocal(equipo) ? marcadorVisitante : marcadorLocal;
    }

    public ResultadoPartido resultadoPara(Equipo equipo) {
        if (!participa(equipo)) {
            return null;
        }
        int favor = golesAFavor(equipo);
        int contra = golesEnContra(equipo);
        if (favor > contra) {
            return ResultadoPartido.VICTORIA;
        }
        if (favor < contra) {
            return ResultadoPartido.DERROTA;
        }
        return ResultadoPartido.EMPATE;
    }

    public EstadisticaPartido getEstadistica(Socio socio) {
        for (EstadisticaPartido estadistica : estadisticas) {
            if (estadistica.getSocio().equals(socio)) {
                return estadistica;
            }
        }
        return null;
    }

    public List<EstadisticaPartido> getEstadisticas() {
        return Collections.unmodifiableList(estadisticas);
    }

    public boolean corresponde(EstadisticaPartido estadistica) {
        if (estadistica == null || this.deporte == null) {
            return false;
        }
        String nombreDeporte = this.deporte.getNombre();
        if (nombreDeporte.equalsIgnoreCase(DeporteConjunto.FUTBOL) && estadistica instanceof EstadisticaFutbol) {
            return true;
        }
        if (nombreDeporte.equalsIgnoreCase(DeporteConjunto.BALONCESTO) && estadistica instanceof EstadisticaBaloncesto) {
            return true;
        }
        if (nombreDeporte.equalsIgnoreCase(DeporteConjunto.VOLEIBOL) && estadistica instanceof EstadisticaVoleibol) {
            return true;
        }
        return false;
    }

    public void registrarEstadistica(EstadisticaPartido estadistica) {
        if (estadistica == null) {
            throw new IllegalArgumentException("La estadística es obligatoria");
        }
        if (!participantes.contains(estadistica.getSocio())) {
            throw new IllegalArgumentException("El jugador no participó en el partido");
        }
        if (getEstadistica(estadistica.getSocio()) != null) {
            throw new IllegalArgumentException("El jugador ya tiene estadística en este partido");
        }
        if (!corresponde(estadistica)) {
            throw new IllegalArgumentException("La estadística no corresponde al deporte");
        }
        estadistica.setPartido(this);
        this.estadisticas.add(estadistica);
    }

    public EstadisticaPartido obtenerOCrearEstadistica(Socio socio) {
        EstadisticaPartido existente = getEstadistica(socio);
        if (existente != null) {
            return existente;
        }
        EstadisticaPartido nueva = EstadisticaPartido.crearPara(this, socio);
        registrarEstadistica(nueva);
        return nueva;
    }

    public String getDescripcion() {
        return getNombreLocal() + " vs " + getNombreVisitante();
    }

    @Override
    public String toString() {
        LocalDate f = getFechaLocal();
        return (f == null ? "" : f + " · ") + getDescripcion() + " (" + getMarcador() + ")";
    }
}
