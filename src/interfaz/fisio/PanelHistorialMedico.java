package interfaz.fisio;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import Usuarios.RegistroMedico;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Estilo;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;

public class PanelHistorialMedico extends PanelSeccion {

    private final JTextField filtro;
    private final TablaObjetos<Socio> tablaSocios;
    private final TablaObjetos<RegistroMedico> tablaHistorial;
    private final JLabel encabezadoHistorial;
    private final JTextArea detalle;
    private List<Socio> socios;

    public PanelHistorialMedico(ContextoAplicacion ctx) {
        super(ctx, "Historial médico", "Consulta las valoraciones físicas registradas para cada socio");
        socios = new ArrayList<>();
        filtro = Estilo.campoTexto(16);
        filtro.setToolTipText("Escribe parte del login del socio");
        tablaSocios = new TablaObjetos<>(new String[]{"Socio", "Edad", "Estado físico", "Registros"},
                s -> new Object[]{s.getLogin(), s.getEdad(), ApoyoFisio.estadoFisico(s), ApoyoFisio.historialDe(club(), s).size()});
        tablaHistorial = new TablaObjetos<>(new String[]{"Fecha", "Fisioterapeuta", "Resultado", "Descripción"},
                r -> new Object[]{Estilo.fecha(r.getFecha()), r.getFisioterapeuta().getLogin(), ApoyoFisio.apto(r.isApto()), r.getDescripcion()});
        tablaHistorial.setAnchoColumna(0, 100);
        tablaHistorial.setAnchoColumna(1, 110);
        tablaHistorial.setAnchoColumna(2, 80);
        tablaHistorial.setAnchoColumna(3, 380);
        encabezadoHistorial = Estilo.etiqueta("Selecciona un socio para ver su historial.");
        encabezadoHistorial.setFont(Estilo.NEGRITA);
        detalle = new JTextArea(4, 30);
        detalle.setFont(Estilo.NORMAL);
        detalle.setEditable(false);
        detalle.setLineWrap(true);
        detalle.setWrapStyleWord(true);
        detalle.setBackground(Estilo.FILA_ALTERNA);
        detalle.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        filtro.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrar();
            }
        });
        tablaSocios.alSeleccionar(this::mostrarHistorial);
        tablaHistorial.alSeleccionar(r -> detalle.setText(r == null ? "" : Estilo.fecha(r.getFecha()) + " · "
                + ApoyoFisio.apto(r.isApto()) + " · registrado por " + r.getFisioterapeuta().getLogin() + "\n\n" + r.getDescripcion()));

        JPanel buscador = new JPanel(new BorderLayout(8, 0));
        buscador.setOpaque(false);
        buscador.add(Estilo.etiqueta("Buscar:"), BorderLayout.WEST);
        buscador.add(filtro, BorderLayout.CENTER);
        JPanel contenidoSocios = new JPanel(new BorderLayout(0, 10));
        contenidoSocios.setOpaque(false);
        contenidoSocios.add(buscador, BorderLayout.NORTH);
        contenidoSocios.add(tablaSocios, BorderLayout.CENTER);
        PanelTarjeta tarjetaSocios = new PanelTarjeta("Socios", contenidoSocios);
        tarjetaSocios.setPreferredSize(new Dimension(380, 0));

        JScrollPane scrollDetalle = new JScrollPane(detalle);
        scrollDetalle.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        scrollDetalle.setPreferredSize(new Dimension(0, 110));
        JPanel contenidoHistorial = new JPanel(new BorderLayout(0, 10));
        contenidoHistorial.setOpaque(false);
        contenidoHistorial.add(encabezadoHistorial, BorderLayout.NORTH);
        contenidoHistorial.add(tablaHistorial, BorderLayout.CENTER);
        contenidoHistorial.add(scrollDetalle, BorderLayout.SOUTH);
        PanelTarjeta tarjetaHistorial = new PanelTarjeta("Historial médico", contenidoHistorial);

        JPanel cuerpo = new JPanel(new BorderLayout(16, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetaSocios, BorderLayout.WEST);
        cuerpo.add(tarjetaHistorial, BorderLayout.CENTER);
        setContenido(cuerpo);
    }

    private void filtrar() {
        String texto = filtro.getText().trim().toLowerCase();
        List<Socio> visibles = new ArrayList<>();
        for (Socio s : socios) {
            if (texto.isEmpty() || s.getLogin().toLowerCase().contains(texto)) {
                visibles.add(s);
            }
        }
        tablaSocios.setDatos(visibles);
    }

    private void mostrarHistorial(Socio socio) {
        detalle.setText("");
        if (socio == null) {
            encabezadoHistorial.setText("Selecciona un socio para ver su historial.");
            tablaHistorial.setDatos(new ArrayList<>());
            return;
        }
        List<RegistroMedico> historial = ApoyoFisio.historialDe(club(), socio);
        encabezadoHistorial.setText(socio.getLogin() + " · " + socio.getEdad() + " años · estado actual: "
                + ApoyoFisio.estadoFisico(socio) + " · " + historial.size() + " registro(s)");
        tablaHistorial.setDatos(historial);
    }

    @Override
    public void refrescar() {
        socios = ApoyoFisio.sociosOrdenados(club());
        filtrar();
        mostrarHistorial(null);
    }
}
