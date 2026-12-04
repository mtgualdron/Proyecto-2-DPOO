package persistencias;

import java.io.IOException;

import Excepciones.PersistenciaException;
import club.Club;

public class PersistenciaClub {

    private static final String CARPETA_DATOS = "datos";
    private final String carpeta;

    public PersistenciaClub(String carpeta) {
        this.carpeta = carpeta;
    }

    public Club cargarClub() throws PersistenciaException{
        Club seneca = new Club();
        try{
            new PersistenciaUsuarios().cargarUsuarios(seneca, carpeta);
            new PersistenciaDeportes().cargarDeportes(seneca, carpeta);
            new PersistenciaInstalaciones().cargarInstalaciones(seneca, carpeta);
            new PersistenciaPartidos().cargarPartidos(seneca, carpeta);
            new PersistenciaEntrenamiento().cargarEntrenamientos(seneca, carpeta);
            new PersistenciaTiendaCafeteria().cargarTiendaCafeteria(seneca, carpeta);
        } catch (IOException exc){
            throw new PersistenciaException("No se pudieron cargar los datos. Error: " + exc);
        }

        return seneca;
    }

    public void guardarClub(Club seneca) throws PersistenciaException{
        try{
            new PersistenciaUsuarios().guardarUsuarios(seneca, carpeta);
            new PersistenciaDeportes().guardarDeportes(seneca, carpeta);
            new PersistenciaInstalaciones().guardarInstalaciones(seneca, carpeta);
            new PersistenciaPartidos().guardarPartidos(seneca, carpeta);
            new PersistenciaEntrenamiento().guardarEntrenamientos(seneca, carpeta);
            new PersistenciaTiendaCafeteria().guardarTiendaCafeteria(seneca, carpeta);
        } catch (IOException exc){
            throw new PersistenciaException("No se pudieron guardar los datos. Error: "+ exc);
        }

    }

    


}
