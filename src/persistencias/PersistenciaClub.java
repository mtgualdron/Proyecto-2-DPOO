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
        } catch (IOException exc){
            throw new PersistenciaException("No se pudieron cargar los datos. Error: " + exc);
        }

        return seneca;
    }

    public void guardarClub(Club seneca) throws PersistenciaException{
        try{
            new PersistenciaUsuarios().guardarUsuarios(seneca, carpeta);
        } catch (IOException exc){
            throw new PersistenciaException("No se pudieron guardar los datos. Error: "+ exc);
        }

    }

    


}
