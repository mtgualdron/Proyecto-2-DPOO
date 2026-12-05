package persistencias;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import Excepciones.ClubException;
import Excepciones.PersistenciaException;
import club.Club;

public class PersistenciaClub {

    public static final String CARPETA_DATOS = "datos";
    private final String carpeta;

    public PersistenciaClub() {
        this(CARPETA_DATOS);
    }

    public PersistenciaClub(String carpeta) {
        this.carpeta = carpeta;
    }

    public String getCarpeta() {
        return carpeta;
    }

    public Club cargarClub() throws PersistenciaException {
        if (!Files.isDirectory(Paths.get(carpeta))) {
            throw new PersistenciaException("No existe la carpeta de datos: " + Paths.get(carpeta).toAbsolutePath());
        }
        Club seneca = new Club();
        try {
            new PersistenciaUsuarios().cargarUsuarios(seneca, carpeta);
            new PersistenciaEmpleados().cargarEmpleados(seneca, carpeta);
            new PersistenciaDeportes().cargarDeportes(seneca, carpeta);
            new PersistenciaInstalaciones().cargarInstalaciones(seneca, carpeta);
            new PersistenciaDeporteIndividual().cargarDeporteIndividual(seneca, carpeta);
            new PersistenciaCompetencias().cargarCompetencias(seneca, carpeta);
            new PersistenciaPartidos().cargarPartidos(seneca, carpeta);
            new PersistenciaEntrenamiento().cargarEntrenamientos(seneca, carpeta);
            new PersistenciaTiendaCafeteria().cargarTiendaCafeteria(seneca, carpeta);
        } catch (IOException exc) {
            throw new PersistenciaException("No se pudieron cargar los datos. Error: " + exc);
        } catch (ClubException | IllegalArgumentException exc) {
            throw new PersistenciaException("Los datos tienen un error de formato o de reglas del club: " + exc.getMessage());
        }
        return seneca;
    }

    public void guardarClub(Club seneca) throws PersistenciaException {
        try {
            new PersistenciaUsuarios().guardarUsuarios(seneca, carpeta);
            new PersistenciaEmpleados().guardarEmpleados(seneca, carpeta);
            new PersistenciaDeportes().guardarDeportes(seneca, carpeta);
            new PersistenciaInstalaciones().guardarInstalaciones(seneca, carpeta);
            new PersistenciaDeporteIndividual().guardarDeporteIndividual(seneca, carpeta);
            new PersistenciaCompetencias().guardarCompetencias(seneca, carpeta);
            new PersistenciaPartidos().guardarPartidos(seneca, carpeta);
            new PersistenciaEntrenamiento().guardarEntrenamientos(seneca, carpeta);
            new PersistenciaTiendaCafeteria().guardarTiendaCafeteria(seneca, carpeta);
        } catch (IOException exc) {
            throw new PersistenciaException("No se pudieron guardar los datos. Error: " + exc);
        }
    }
}
