package interfaz;

import interfaz.comun.PanelMisTurnos;
import interfaz.comun.PanelSugerencias;
import interfaz.comun.PanelTiendaCafeteria;
import interfaz.fisio.PanelHistorialMedico;
import interfaz.fisio.PanelInicioFisio;
import interfaz.fisio.PanelValoracionFisica;

public class VentanaFisioterapeuta extends VentanaPrincipal {

    public VentanaFisioterapeuta(ContextoAplicacion ctx) {
        super(ctx, "Fisioterapeuta");
    }

    @Override
    protected void crearSecciones() {
        agregarSeccion("Inicio", new PanelInicioFisio(ctx));
        agregarSeccion("Valoración física", new PanelValoracionFisica(ctx));
        agregarSeccion("Historial médico", new PanelHistorialMedico(ctx));
        agregarSeccion("Mis turnos", new PanelMisTurnos(ctx));
        agregarSeccion("Sugerencias", new PanelSugerencias(ctx));
        agregarSeccion("Tienda y cafetería", new PanelTiendaCafeteria(ctx));
    }
}
