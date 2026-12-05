package Competencias;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import DeporteConjunto.Equipo;
import Usuarios.Socio;

public class InscripcionCompetencia {

    private final Equipo equipo;
    private final List<Socio> nomina;

    public InscripcionCompetencia(Equipo equipo, List<Socio> nomina) {
        this.equipo = equipo;
        this.nomina = new ArrayList<>(nomina);
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public List<Socio> getNomina() {
        return Collections.unmodifiableList(nomina);
    }

    public boolean estaEnNomina(Socio jugador) {
        return nomina.contains(jugador);
    }

    public List<Socio> getNominaHabilitada() {
        List<Socio> habilitados = new ArrayList<>();
        for (Socio s : nomina) {
            if (s.estaHabilitadoParaJugar(equipo.getDeporte())) {
                habilitados.add(s);
            }
        }
        return habilitados;
    }
}
