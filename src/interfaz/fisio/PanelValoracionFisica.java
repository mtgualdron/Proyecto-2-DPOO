package interfaz.fisio;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import Excepciones.ClubException;
import Usuarios.Fisioterapeuta;
import Usuarios.RegistroMedico;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.Formulario;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.SelectorFecha;
import interfaz.componentes.TablaObjetos;

public class PanelValoracionFisica extends PanelSeccion {

    private final JComboBox<Socio> socio;
    private final JRadioButton opcionApto;
    private final JRadioButton opcionNoApto;
    private final SelectorFecha fecha;
    private final JTextArea descripcion;
    private final TablaObjetos<Socio> tablaSocios;
    private boolean cargando;

    public PanelValoracionFisica(ContextoAplicacion ctx) {
        super(ctx, "Valoración física", "Registra la evaluación física de un socio y actualiza su aptitud para jugar");
        socio = Estilo.combo(new ArrayList<Socio>());
        opcionApto = new JRadioButton("Apto", true);
        opcionNoApto = new JRadioButton("No apto");
        opcionApto.setOpaque(false);
        opcionApto.setFont(Estilo.NORMAL);
        opcionNoApto.setFont(Estilo.NORMAL);
        opcionNoApto.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(opcionApto);
        grupo.add(opcionNoApto);
        fecha = new SelectorFecha(LocalDate.now());
        descripcion = new JTextArea(6, 28);
        descripcion.setFont(Estilo.NORMAL);
        descripcion.setLineWrap(true);
        descripcion.setWrapStyleWord(true);
        descripcion.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        tablaSocios = new TablaObjetos<>(new String[]{"Socio", "Edad", "Equipos", "Estado físico", "Última valoración"},
                s -> {
                    RegistroMedico ultimo = ApoyoFisio.ultimoDe(club(), s);
                    return new Object[]{s.getLogin(), s.getEdad(), ApoyoFisio.equiposDe(s), ApoyoFisio.estadoFisico(s),
                            ultimo == null ? "Sin registro" : Estilo.fecha(ultimo.getFecha())};
                });
        tablaSocios.alSeleccionar(s -> {
            if (s != null && !cargando) {
                socio.setSelectedItem(s);
            }
        });

        JPanel resultado = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        resultado.setOpaque(false);
        resultado.add(opcionApto);
        resultado.add(javax.swing.Box.createHorizontalStrut(14));
        resultado.add(opcionNoApto);
        JScrollPane scrollDescripcion = new JScrollPane(descripcion);
        scrollDescripcion.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        scrollDescripcion.setPreferredSize(new Dimension(0, 130));

        Formulario formulario = new Formulario();
        formulario.agregar("Socio:", socio);
        formulario.agregar("Resultado:", resultado);
        formulario.agregar("Fecha:", fecha);
        formulario.agregarFila(Estilo.etiqueta("Descripción de la valoración:"));
        formulario.agregarFila(scrollDescripcion);
        formulario.agregarBotones(Boton.primario("Registrar valoración", e -> registrar()));
        formulario.agregarFila(Estilo.etiquetaSecundaria("<html>Un socio marcado como no apto queda inhabilitado<br>para jugar en su equipo hasta una nueva valoración.</html>"));
        formulario.agregarEspacioFinal();
        PanelTarjeta tarjetaFormulario = new PanelTarjeta("Registrar valoración", formulario);
        tarjetaFormulario.setPreferredSize(new Dimension(400, 0));

        JPanel cuerpo = new JPanel(new BorderLayout(16, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetaFormulario, BorderLayout.WEST);
        cuerpo.add(new PanelTarjeta("Estado físico de los socios", tablaSocios), BorderLayout.CENTER);
        setContenido(cuerpo);
    }

    private Fisioterapeuta fisio() {
        return (Fisioterapeuta) usuario();
    }

    private void registrar() {
        Socio elegido = (Socio) socio.getSelectedItem();
        boolean apto = opcionApto.isSelected();
        LocalDate dia = fecha.getFecha();
        String texto = descripcion.getText().trim();
        boolean exito = ejecutar("Valoración registrada: " + (elegido == null ? "" : elegido.getLogin()) + " quedó "
                + (apto ? "apto" : "no apto") + " para jugar.", () -> {
            Dialogos.requerido(elegido, "el socio valorado");
            if (texto.isEmpty()) {
                throw new ClubException("Describe la valoración física realizada.");
            }
            if (dia.isAfter(LocalDate.now())) {
                throw new ClubException("La fecha de la valoración no puede estar en el futuro.");
            }
            fisio().registrarEvaluacionFisica(elegido, texto, apto, dia);
        });
        if (exito) {
            descripcion.setText("");
            socio.setSelectedItem(elegido);
        }
    }

    @Override
    public void refrescar() {
        cargando = true;
        List<Socio> socios = ApoyoFisio.sociosOrdenados(club());
        Estilo.recargarCombo(socio, socios);
        tablaSocios.setDatos(socios);
        cargando = false;
    }
}
