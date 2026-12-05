package interfaz.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.Box;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import Competencias.Competencia;
import Competencias.EquipoExterno;
import Competencias.InscripcionCompetencia;
import DeporteConjunto.ComposicionEquipo;
import DeporteConjunto.Equipo;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.Formulario;
import interfaz.componentes.FormularioEnLinea;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;

public class PanelCompetencias extends PanelAdmin {

    private final Set<Socio> marcados = new HashSet<>();
    private final TablaObjetos<Competencia> competencias;
    private final TablaObjetos<EquipoExterno> externos;
    private final TablaObjetos<Socio> nomina;
    private final PanelTarjeta tarjetaExternos;
    private final PanelTarjeta tarjetaInscripcion;
    private final JLabel estadoInscripcion;

    private final JTextField nombre;
    private final JTextField entidad;
    private final JTextField temporada;
    private final JComboBox<String> formato;
    private final JComboBox<Equipo> equipoInscribir;

    public PanelCompetencias(ContextoAplicacion ctx) {
        super(ctx, "Gestión de competencias", "Competencias oficiales, equipos externos participantes e inscripción con nómina");
        nombre = Estilo.campoTexto(14);
        entidad = Estilo.campoTexto(14);
        temporada = Estilo.campoTexto(6);
        temporada.setText(String.valueOf(ctx.hoy().getYear()));
        formato = Estilo.combo(Competencia.FORMATOS);
        FormularioEnLinea formulario = new FormularioEnLinea()
                .agregar("Nombre", nombre, 1.4)
                .agregar("Entidad", entidad, 1.2)
                .agregar("Temporada", temporada, 0.4)
                .agregar("Formato", formato, 0.6)
                .agregarBotones(Boton.primario("Crear competencia", e -> crearCompetencia()));

        competencias = new TablaObjetos<>(new String[]{"Competencia", "Entidad", "Temporada", "Formato", "Inscritos"},
                c -> new Object[]{c.getNombre(), c.getEntidad(), String.valueOf(c.getTemporada()), c.getFormatoJuego(),
                        c.getInscripciones().size()});
        competencias.setAnchoColumna(0, 200);
        competencias.setAnchoColumna(1, 150);
        competencias.setAnchoColumna(2, 80);
        competencias.setAnchoColumna(3, 90);
        competencias.setAnchoColumna(4, 70);
        competencias.alSeleccionar(c -> mostrarDetalle());

        externos = new TablaObjetos<>(new String[]{"Equipo externo", "Club"}, r -> new Object[]{r.getNombre(), r.getClub()});
        tarjetaExternos = new PanelTarjeta("Equipos externos participantes", externos);
        tarjetaExternos.agregarBotonPie(Boton.secundario("Agregar equipo externo", e -> agregarExterno()));

        equipoInscribir = Estilo.combo(new ArrayList<Equipo>());
        equipoInscribir.addActionListener(e -> cargarNomina());
        estadoInscripcion = Estilo.etiquetaSecundaria(" ");
        nomina = new TablaObjetos<>(new String[]{"Sel.", "Jugador", "Posición", "Habilitado"},
                s -> new Object[]{marcados.contains(s), s.getLogin(), posicion(s), Estilo.siNo(habilitado(s))});
        nomina.setColumnaEditable(0, Boolean.class);
        nomina.getTabla().getColumnModel().getColumn(0).setMaxWidth(56);
        nomina.setAnchoColumna(1, 220);
        nomina.setAnchoColumna(2, 220);
        nomina.alEditar((s, columna, valor) -> {
            if (Boolean.TRUE.equals(valor)) {
                marcados.add(s);
            } else {
                marcados.remove(s);
            }
        });
        JPanel selector = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        selector.setOpaque(false);
        selector.add(Estilo.etiqueta("Equipo del club"));
        selector.add(Box.createHorizontalStrut(10));
        selector.add(ancho(equipoInscribir, 240));
        selector.add(Box.createHorizontalStrut(14));
        selector.add(estadoInscripcion);
        JPanel cuerpoInscripcion = new JPanel(new BorderLayout(0, 10));
        cuerpoInscripcion.setOpaque(false);
        cuerpoInscripcion.add(selector, BorderLayout.NORTH);
        cuerpoInscripcion.add(nomina, BorderLayout.CENTER);
        tarjetaInscripcion = new PanelTarjeta("Inscribir equipo", cuerpoInscripcion);
        tarjetaInscripcion.agregarBotonPie(Boton.primario("Inscribir", e -> inscribir()));

        JPanel cuerpo = proporcionVertical(proporcion(new PanelTarjeta("Competencias", competencias), 0.6, tarjetaExternos, 16),
                0.42, tarjetaInscripcion, 16);

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setOpaque(false);
        contenido.add(new PanelTarjeta("Nueva competencia", formulario), BorderLayout.NORTH);
        contenido.add(cuerpo, BorderLayout.CENTER);
        setContenidoAjustable(contenido, 600);
    }

    private ComposicionEquipo composicion(Socio s) {
        Equipo equipo = (Equipo) equipoInscribir.getSelectedItem();
        return equipo == null ? null : equipo.getComposicion(s);
    }

    private String posicion(Socio s) {
        ComposicionEquipo c = composicion(s);
        return c == null ? "" : c.getPosicion();
    }

    private boolean habilitado(Socio s) {
        ComposicionEquipo c = composicion(s);
        return c != null && c.estaHabilitado();
    }

    @Override
    public void refrescar() {
        Competencia seleccionada = competencias.getSeleccionado();
        List<Competencia> lista = new ArrayList<>(club().getCompetencias());
        lista.sort(Comparator.comparing(Competencia::getTemporada).reversed().thenComparing(Competencia::getNombre));
        competencias.setDatos(lista);
        int indice = seleccionada == null ? (lista.isEmpty() ? -1 : 0) : lista.indexOf(seleccionada);
        if (indice >= 0) {
            int vista = competencias.getTabla().convertRowIndexToView(indice);
            competencias.getTabla().setRowSelectionInterval(vista, vista);
        }
        Estilo.recargarCombo(equipoInscribir, club().getEquiposActivos());
        mostrarDetalle();
    }

    private void mostrarDetalle() {
        Competencia c = competencias.getSeleccionado();
        if (c == null) {
            tarjetaExternos.setTitulo("Equipos externos participantes");
            tarjetaInscripcion.setTitulo("Inscribir equipo");
            externos.setDatos(new ArrayList<>());
        } else {
            tarjetaExternos.setTitulo("Equipos externos en " + c.getNombre());
            tarjetaInscripcion.setTitulo("Inscribir equipo en " + c.getNombre());
            externos.setDatos(c.getEquiposParticipantes());
        }
        cargarNomina();
    }

    private void cargarNomina() {
        marcados.clear();
        Equipo equipo = (Equipo) equipoInscribir.getSelectedItem();
        if (equipo == null) {
            nomina.setDatos(new ArrayList<>());
            estadoInscripcion.setText(" ");
            return;
        }
        Competencia c = competencias.getSeleccionado();
        InscripcionCompetencia inscripcion = c == null ? null : c.getInscripcion(equipo);
        if (inscripcion != null) {
            marcados.addAll(inscripcion.getNomina());
            estadoInscripcion.setText("Ya inscrito con " + inscripcion.getNomina().size() + " jugadores en nómina ("
                    + inscripcion.getNominaHabilitada().size() + " habilitados).");
        } else {
            for (Socio s : equipo.getJugadores()) {
                if (equipo.getComposicion(s).estaHabilitado()) {
                    marcados.add(s);
                }
            }
            estadoInscripcion.setText("Mínimo " + equipo.getDeporte().getNumeroMinimoJugadores()
                    + " jugadores. Se preseleccionan los habilitados.");
        }
        nomina.setDatos(equipo.getJugadores());
        nomina.setEdicionHabilitada(inscripcion == null);
    }

    private Competencia seleccionada() {
        return Dialogos.requerido(competencias.getSeleccionado(), "una competencia en la tabla");
    }

    private void crearCompetencia() {
        ejecutar("Competencia creada.", () -> {
            int anio = Dialogos.entero(temporada.getText(), "Temporada");
            admin().crearCompetencia(club(), nombre.getText().trim(), entidad.getText().trim(), anio, (String) formato.getSelectedItem());
            nombre.setText("");
            entidad.setText("");
        });
    }

    private void agregarExterno() {
        Competencia c = competencias.getSeleccionado();
        if (c == null) {
            Dialogos.error(this, "Selecciona una competencia en la tabla.");
            return;
        }
        JTextField equipo = Estilo.campoTexto(16);
        JTextField institucion = Estilo.campoTexto(16);
        Formulario formulario = new Formulario()
                .agregar("Equipo externo", equipo)
                .agregar("Club", institucion);
        if (Dialogos.formulario(this, "Agregar equipo externo a " + c.getNombre(), formulario)) {
            ejecutar("Equipo externo agregado.", () -> c.agregarEquipoExterno(equipo.getText().trim(), institucion.getText().trim()));
        }
    }

    private void inscribir() {
        nomina.terminarEdicion();
        ejecutar("Equipo inscrito en la competencia.", () -> {
            Competencia c = seleccionada();
            Equipo equipo = (Equipo) Dialogos.requerido(equipoInscribir.getSelectedItem(), "el equipo a inscribir");
            List<Socio> seleccion = new ArrayList<>();
            for (Socio s : equipo.getJugadores()) {
                if (marcados.contains(s)) {
                    seleccion.add(s);
                }
            }
            c.inscribirEquipo(equipo, seleccion);
        });
    }
}
