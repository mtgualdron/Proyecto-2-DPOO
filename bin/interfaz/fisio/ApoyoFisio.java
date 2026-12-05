package interfaz.fisio;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import Usuarios.RegistroMedico;
import Usuarios.Socio;
import club.Club;

final class ApoyoFisio {

    private ApoyoFisio() {
    }

    static String estadoFisico(Socio s) {
        return s.isFisicoApto() ? "Apto" : "No apto";
    }

    static String apto(boolean apto) {
        return apto ? "Apto" : "No apto";
    }

    static List<Socio> sociosOrdenados(Club club) {
        List<Socio> socios = new ArrayList<>(club.getSociosActivos());
        socios.sort(Comparator.comparing(Socio::getLogin));
        return socios;
    }

    static List<RegistroMedico> historialDe(Club club, Socio socio) {
        List<RegistroMedico> historial = new ArrayList<>();
        for (RegistroMedico r : club.getRegistrosMedicos()) {
            if (r.getSocio() == socio) {
                historial.add(r);
            }
        }
        return historial;
    }

    static RegistroMedico ultimoDe(Club club, Socio socio) {
        List<RegistroMedico> historial = historialDe(club, socio);
        return historial.isEmpty() ? null : historial.get(0);
    }

    static String equiposDe(Socio s) {
        StringBuilder sb = new StringBuilder();
        s.getEquipos().forEach(e -> {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(e.getNombre());
        });
        return sb.length() == 0 ? "Sin equipo" : sb.toString();
    }
}
