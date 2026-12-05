package interfaz;

import interfaz.comun.PanelTiendaCafeteria;
import interfaz.socio.PanelDisciplinas;
import interfaz.socio.PanelInicioSocio;
import interfaz.socio.PanelMisEquipos;
import interfaz.socio.PanelMisEstadisticas;
import interfaz.socio.PanelReservasSocio;

public class VentanaSocio extends VentanaPrincipal {

    public VentanaSocio(ContextoAplicacion ctx) {
        super(ctx, "Socio");
    }

    @Override
    protected void crearSecciones() {
        agregarSeccion("Inicio", new PanelInicioSocio(ctx));
        agregarSeccion("Mis equipos", new PanelMisEquipos(ctx));
        agregarSeccion("Mis estadísticas", new PanelMisEstadisticas(ctx));
        agregarSeccion("Disciplinas", new PanelDisciplinas(ctx));
        agregarSeccion("Reservas", new PanelReservasSocio(ctx));
        agregarSeccion("Tienda y cafetería", new PanelTiendaCafeteria(ctx));
    }
}
