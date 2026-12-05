package Competencias;

import Excepciones.ClubException;

public class EquipoExterno {

    private final String nombre;
    private final String club;

    public EquipoExterno(String nombre, String club) {
        if (nombre == null || nombre.isBlank()) {
            throw new ClubException("El equipo rival necesita un nombre.");
        }
        this.nombre = nombre.trim();
        this.club = club == null ? "" : club.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public String getClub() {
        return club;
    }

    @Override
    public String toString() {
        return club.isEmpty() ? nombre : nombre + " (" + club + ")";
    }
}
