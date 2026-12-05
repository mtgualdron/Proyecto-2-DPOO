package interfaz.comun;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import Usuarios.Empleado;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Estilo;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;

public class PanelSugerencias extends PanelSeccion {

    private final JTextArea campoSugerencia;
    private final TablaObjetos<String> tablaPendientes;
    private final TablaObjetos<String> tablaAprobadas;

    public PanelSugerencias(ContextoAplicacion ctx) {
        super(ctx, "Sugerencias", "Propón productos para la tienda o la cafetería del club");
        campoSugerencia = new JTextArea(4, 40);
        campoSugerencia.setFont(Estilo.NORMAL);
        campoSugerencia.setLineWrap(true);
        campoSugerencia.setWrapStyleWord(true);
        campoSugerencia.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane scroll = new JScrollPane(campoSugerencia);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        scroll.setPreferredSize(new Dimension(0, 96));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        acciones.setOpaque(false);
        acciones.add(Boton.primario("Enviar sugerencia", e -> enviar()));
        acciones.add(javax.swing.Box.createHorizontalStrut(12));
        acciones.add(Estilo.etiquetaSecundaria("Describe el producto y por qué sería útil para los socios."));

        JPanel formulario = new JPanel(new BorderLayout(0, 10));
        formulario.setOpaque(false);
        formulario.add(scroll, BorderLayout.CENTER);
        formulario.add(acciones, BorderLayout.SOUTH);
        PanelTarjeta tarjetaNueva = new PanelTarjeta("Nueva sugerencia de producto", formulario);

        tablaPendientes = new TablaObjetos<>(new String[]{"Sugerencia"}, s -> new Object[]{s});
        tablaAprobadas = new TablaObjetos<>(new String[]{"Sugerencia"}, s -> new Object[]{s});
        PanelTarjeta tarjetaPendientes = new PanelTarjeta("Pendientes de aprobación", tablaPendientes);
        PanelTarjeta tarjetaAprobadas = new PanelTarjeta("Aprobadas por el administrador", tablaAprobadas);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetaNueva, BorderLayout.NORTH);
        cuerpo.add(fila(2, 16, tarjetaPendientes, tarjetaAprobadas), BorderLayout.CENTER);
        setContenido(cuerpo);
    }

    private Empleado empleado() {
        return (Empleado) usuario();
    }

    private void enviar() {
        String texto = campoSugerencia.getText();
        if (ejecutar("¡Gracias! Tu sugerencia quedó pendiente de aprobación.", () -> empleado().sugerirProducto(texto))) {
            campoSugerencia.setText("");
        }
    }

    @Override
    public void refrescar() {
        tablaPendientes.setDatos(empleado().getSugerenciasPendientes());
        tablaAprobadas.setDatos(empleado().getSugerenciasAprobadas());
    }
}
