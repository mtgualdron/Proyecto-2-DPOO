package Usuarios;

import java.time.LocalDate;

import Excepciones.ClubException;

public class RegistroMedico {

    private final Socio socio;
    private final Fisioterapeuta fisioterapeuta;
    private final LocalDate fecha;
    private final boolean apto;
    private final String descripcion;

    public RegistroMedico(Socio socio, Fisioterapeuta fisioterapeuta, LocalDate fecha, boolean apto, String descripcion) {
        if (socio == null) {
            throw new ClubException("Necesito saber a qué jugador pertenece la evaluación física.");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new ClubException("La descripción de la valoración no puede quedar vacía.");
        }
        this.socio = socio;
        this.fisioterapeuta = fisioterapeuta;
        this.fecha = fecha == null ? LocalDate.now() : fecha;
        this.apto = apto;
        this.descripcion = descripcion.trim();
    }

    public Socio getSocio() {
        return socio;
    }

    public Fisioterapeuta getFisioterapeuta() {
        return fisioterapeuta;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public boolean isApto() {
        return apto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return fecha + " - " + (apto ? "APTO" : "NO APTO") + ": " + descripcion;
    }
}
