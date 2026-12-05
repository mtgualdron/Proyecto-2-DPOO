package Competencias;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import DeporteConjunto.Equipo;
import Excepciones.ClubException;
import Partidos.PartidoCompetencia;
import Usuarios.Socio;

public class Competencia {

    public static final String LIGA = "LIGA";
    public static final String ELIMINACION = "ELIMINACION";
    public static final List<String> FORMATOS = List.of(LIGA, ELIMINACION);

    private final String nombre;
    private final String entidad;
    private final int temporada;
    private final String formatoJuego;
    private final List<EquipoExterno> equiposParticipantes;
    private final List<InscripcionCompetencia> inscripciones;
    private final List<PartidoCompetencia> partidos;

    public Competencia(String nombre, String entidad, int temporada, String formatoJuego) {
        if (nombre == null || nombre.isBlank()) {
            throw new ClubException("Toda competencia necesita un nombre.");
        }
        if (formatoJuego == null || !FORMATOS.contains(formatoJuego.trim().toUpperCase())) {
            throw new ClubException("El formato de juego debe ser uno de " + FORMATOS + ".");
        }
        this.nombre = nombre.trim();
        this.entidad = entidad == null ? "" : entidad.trim();
        this.temporada = temporada;
        this.formatoJuego = formatoJuego.trim().toUpperCase();
        this.equiposParticipantes = new ArrayList<>();
        this.inscripciones = new ArrayList<>();
        this.partidos = new ArrayList<>();
    }

    public EquipoExterno agregarEquipoExterno(String nombreEquipo, String club) {
        return agregarEquipoExterno(new EquipoExterno(nombreEquipo, club));
    }

    public EquipoExterno agregarEquipoExterno(EquipoExterno externo) {
        if (externo == null) {
            throw new ClubException("Indica el equipo externo.");
        }
        if (buscarEquipoExterno(externo.getNombre()) != null) {
            throw new ClubException("El equipo " + externo.getNombre() + " ya participa en " + nombre + ".");
        }
        equiposParticipantes.add(externo);
        return externo;
    }

    public EquipoExterno buscarEquipoExterno(String nombreEquipo) {
        for (EquipoExterno e : equiposParticipantes) {
            if (e.getNombre().equalsIgnoreCase(nombreEquipo == null ? "" : nombreEquipo.trim())) {
                return e;
            }
        }
        return null;
    }

    public InscripcionCompetencia inscribirEquipo(Equipo equipo, List<Socio> nomina) {
        if (getInscripcion(equipo) != null) {
            throw new ClubException(equipo.getNombre() + " ya está inscrito en " + nombre + ".");
        }
        if (!cumpleRequisitos(equipo, nomina)) {
            throw new ClubException("La nómina de " + equipo.getNombre()
                    + " no cumple los requisitos: todos deben pertenecer al equipo y completar el mínimo de "
                    + equipo.getDeporte().getNumeroMinimoJugadores() + " jugadores.");
        }
        InscripcionCompetencia inscripcion = new InscripcionCompetencia(equipo, nomina);
        inscripciones.add(inscripcion);
        return inscripcion;
    }

    public boolean cumpleRequisitos(Equipo equipo, List<Socio> nomina) {
        if (equipo == null || nomina == null || nomina.isEmpty()) {
            return false;
        }
        for (Socio s : nomina) {
            if (!equipo.tieneJugador(s)) {
                return false;
            }
        }
        return equipo.getDeporte().cumpleMinimo(nomina.size());
    }

    public InscripcionCompetencia getInscripcion(Equipo equipo) {
        for (InscripcionCompetencia i : inscripciones) {
            if (i.getEquipo() == equipo) {
                return i;
            }
        }
        return null;
    }

    public void registrarPartido(PartidoCompetencia p) {
        if (p == null || p.getCompetencia() != this) {
            throw new ClubException("Ese partido no pertenece a la competencia " + nombre + ".");
        }
        if (!partidos.contains(p)) {
            partidos.add(p);
        }
    }

    public boolean esLiga() {
        return LIGA.equals(formatoJuego);
    }

    public String getNombre() {
        return nombre;
    }

    public String getEntidad() {
        return entidad;
    }

    public int getTemporada() {
        return temporada;
    }

    public String getFormatoJuego() {
        return formatoJuego;
    }

    public List<EquipoExterno> getEquiposParticipantes() {
        return Collections.unmodifiableList(equiposParticipantes);
    }

    public List<InscripcionCompetencia> getInscripciones() {
        return Collections.unmodifiableList(inscripciones);
    }

    public List<PartidoCompetencia> getPartidos() {
        return Collections.unmodifiableList(partidos);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
