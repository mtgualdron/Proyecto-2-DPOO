package interfaz;

import java.awt.Component;
import java.time.LocalDate;

import Excepciones.PersistenciaException;
import Usuarios.Usuario;
import club.Club;
import interfaz.componentes.Dialogos;
import persistencias.PersistenciaClub;
import reportes.ReportesClub;

public class ContextoAplicacion {

    private final Club club;
    private final PersistenciaClub persistencia;
    private final ReportesClub reportes;
    private Usuario usuarioActual;

    public ContextoAplicacion(Club club, PersistenciaClub persistencia) {
        this.club = club;
        this.persistencia = persistencia;
        this.reportes = new ReportesClub(club);
    }

    public boolean guardar(Component padre) {
        try {
            persistencia.guardarClub(club);
            return true;
        } catch (PersistenciaException e) {
            Dialogos.error(padre, "Los cambios se aplicaron pero no se pudieron guardar en disco: " + e.getMessage());
            return false;
        }
    }

    public Club getClub() {
        return club;
    }

    public ReportesClub getReportes() {
        return reportes;
    }

    public PersistenciaClub getPersistencia() {
        return persistencia;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void setUsuarioActual(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
    }

    public LocalDate hoy() {
        return LocalDate.now();
    }
}
