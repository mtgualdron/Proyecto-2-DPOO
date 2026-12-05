package interfaz;

import interfaz.admin.PanelCompetencias;
import interfaz.admin.PanelDashboard;
import interfaz.admin.PanelEntrenamientos;
import interfaz.admin.PanelEquipos;
import interfaz.admin.PanelEstadisticas;
import interfaz.admin.PanelInicioAdmin;
import interfaz.admin.PanelPartidos;
import interfaz.admin.PanelReservas;
import interfaz.admin.PanelTiendaAdmin;
import interfaz.admin.PanelTurnosSugerencias;
import interfaz.admin.PanelUsuarios;

public class VentanaAdministrador extends VentanaPrincipal {

    public VentanaAdministrador(ContextoAplicacion ctx) {
        super(ctx, "Administrador");
    }

    @Override
    protected void crearSecciones() {
        agregarSeccion("Inicio", new PanelInicioAdmin(ctx));
        agregarSeccion("Usuarios", new PanelUsuarios(ctx));
        agregarSeccion("Equipos", new PanelEquipos(ctx));
        agregarSeccion("Competencias", new PanelCompetencias(ctx));
        agregarSeccion("Partidos", new PanelPartidos(ctx));
        agregarSeccion("Estadísticas", new PanelEstadisticas(ctx));
        agregarSeccion("Entrenamientos", new PanelEntrenamientos(ctx));
        agregarSeccion("Reservas", new PanelReservas(ctx));
        agregarSeccion("Tienda y cafetería", new PanelTiendaAdmin(ctx));
        agregarSeccion("Turnos y sugerencias", new PanelTurnosSugerencias(ctx));
        agregarSeccion("Dashboard", new PanelDashboard(ctx));
    }
}
