package persistencias;

import java.util.ArrayList;
import java.util.List;

import Competencias.Competencia;
import Competencias.EquipoExterno;
import Competencias.InscripcionCompetencia;
import DeporteConjunto.Equipo;
import Excepciones.ClubException;
import Excepciones.PersistenciaException;
import Usuarios.Socio;
import club.Club;

public class PersistenciaCompetencias {

    private static final String ARCHIVO_COMPETENCIAS = "competencias.txt";
    private static final String ARCHIVO_EXTERNOS = "equipos_externos.txt";
    private static final String ARCHIVO_INSCRIPCIONES = "inscripciones_competencia.txt";
    private static final String SEPARADOR_NOMINA = ",";

    public void cargarCompetencias(Club seneca, String carpeta) throws PersistenciaException {
        try {
            for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_COMPETENCIAS)) {
                seneca.agregarCompetencia(new Competencia(p[0], p[1], Integer.parseInt(p[2]), p[3]));
            }
            for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_EXTERNOS)) {
                buscarCompetencia(seneca, p[0], ARCHIVO_EXTERNOS).agregarEquipoExterno(p[1], p[2]);
            }
            for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_INSCRIPCIONES)) {
                Competencia competencia = buscarCompetencia(seneca, p[0], ARCHIVO_INSCRIPCIONES);
                Equipo equipo = seneca.buscarEquipo(p[1]);
                if (equipo == null) {
                    throw new PersistenciaException(ARCHIVO_INSCRIPCIONES + ": no existe el equipo " + p[1]);
                }
                List<Socio> nomina = new ArrayList<>();
                for (String login : p[2].split(SEPARADOR_NOMINA)) {
                    Socio s = seneca.buscarSocio(login.trim());
                    if (s == null) {
                        throw new PersistenciaException(ARCHIVO_INSCRIPCIONES + ": no existe el socio " + login);
                    }
                    nomina.add(s);
                }
                competencia.inscribirEquipo(equipo, nomina);
            }
        } catch (ClubException | IllegalArgumentException e) {
            throw new PersistenciaException("Competencias: " + e.getMessage());
        }
    }

    private Competencia buscarCompetencia(Club seneca, String nombre, String archivo) throws PersistenciaException {
        Competencia c = seneca.buscarCompetencia(nombre);
        if (c == null) {
            throw new PersistenciaException(archivo + ": no existe la competencia " + nombre);
        }
        return c;
    }

    public void guardarCompetencias(Club seneca, String carpeta) throws PersistenciaException {
        List<String> competencias = new ArrayList<>();
        List<String> externos = new ArrayList<>();
        List<String> inscripciones = new ArrayList<>();
        for (Competencia c : seneca.getCompetencias()) {
            competencias.add(ArchivoTexto.unir(c.getNombre(), c.getEntidad(), c.getTemporada(), c.getFormatoJuego()));
            for (EquipoExterno e : c.getEquiposParticipantes()) {
                externos.add(ArchivoTexto.unir(c.getNombre(), e.getNombre(), e.getClub()));
            }
            for (InscripcionCompetencia i : c.getInscripciones()) {
                StringBuilder nomina = new StringBuilder();
                for (Socio s : i.getNomina()) {
                    if (nomina.length() > 0) {
                        nomina.append(SEPARADOR_NOMINA);
                    }
                    nomina.append(s.getLogin());
                }
                inscripciones.add(ArchivoTexto.unir(c.getNombre(), i.getEquipo().getNombre(), nomina));
            }
        }
        ArchivoTexto.escribir(carpeta, ARCHIVO_COMPETENCIAS, "# nombre;entidad;temporada;formato(LIGA/ELIMINACION)", competencias);
        ArchivoTexto.escribir(carpeta, ARCHIVO_EXTERNOS, "# competencia;nombreEquipo;clubOInstitucion", externos);
        ArchivoTexto.escribir(carpeta, ARCHIVO_INSCRIPCIONES, "# competencia;equipoClub;loginsNomina(separados por coma)", inscripciones);
    }
}
