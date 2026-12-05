package interfaz;

import interfaz.comun.PanelMisTurnos;
import interfaz.comun.PanelSugerencias;
import interfaz.comun.PanelTiendaCafeteria;
import interfaz.entrenador.PanelAsistencia;
import interfaz.entrenador.PanelEstadisticasTarjetas;
import interfaz.entrenador.PanelInicioEntrenador;
import interfaz.entrenador.PanelSesiones;

public class VentanaEntrenador extends VentanaPrincipal {

    public VentanaEntrenador(ContextoAplicacion ctx) {
        super(ctx, "Entrenador");
    }

    @Override
    protected void crearSecciones() {
        agregarSeccion("Inicio", new PanelInicioEntrenador(ctx));
        agregarSeccion("Sesiones", new PanelSesiones(ctx));
        agregarSeccion("Asistencia", new PanelAsistencia(ctx));
        agregarSeccion("Estadísticas y tarjetas", new PanelEstadisticasTarjetas(ctx));
        agregarSeccion("Mis turnos", new PanelMisTurnos(ctx));
        agregarSeccion("Sugerencias", new PanelSugerencias(ctx));
        agregarSeccion("Tienda y cafetería", new PanelTiendaCafeteria(ctx));
    }
}
