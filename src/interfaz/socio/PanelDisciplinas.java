package interfaz.socio;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.EstadisticaDisciplina;
import DeporteIndividual.EstadisticaTenisMesa;
import DeporteIndividual.EstadisticaTenisPadel;
import DeporteIndividual.InscripcionIndividual;
import DeporteIndividual.PartidoPractica;
import DeporteIndividual.PuntajeRanking;
import Excepciones.ClubException;
import Usuarios.Socio;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.Formulario;
import interfaz.componentes.Opcion;
import interfaz.componentes.PanelSeccion;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.SelectorFecha;
import interfaz.componentes.TablaObjetos;

public class PanelDisciplinas extends PanelSeccion {

    private final TablaObjetos<InscripcionIndividual> tablaInscripciones;
    private final JComboBox<Opcion<DisciplinaIndividual>> comboNuevaDisciplina;
    private final JComboBox<String> comboNivel;

    private final TablaObjetos<PartidoPractica> tablaPracticas;
    private final JComboBox<Opcion<DisciplinaIndividual>> comboDisciplinaPractica;
    private final JComboBox<Opcion<Socio>> comboRival;
    private final SelectorFecha selectorFechaPractica;
    private final JLabel practicaElegida;
    private final JComboBox<Opcion<Socio>> comboGanador;
    private final JTextField campoSets;
    private final JTextField campoGames;
    private final JTextField campoAces;
    private final JTextField campoErrores;
    private final JTextField campoPuntos;
    private final Formulario formularioResultado;

    private final JComboBox<DisciplinaIndividual> comboRanking;
    private final TablaObjetos<PuntajeRanking> tablaRanking;
    private final List<PuntajeRanking> ordenRanking;

    private boolean cargando;

    public PanelDisciplinas(ContextoAplicacion ctx) {
        super(ctx, "Disciplinas individuales", "Inscripciones, partidos de práctica y ranking ELO");

        tablaInscripciones = new TablaObjetos<>(new String[]{"Disciplina", "Nivel", "ELO actual", "Prácticas jugadas", "Victorias", "Derrotas"},
                i -> {
                    int[] vd = victoriasDerrotas(i.getDisciplina());
                    return new Object[]{i.getDisciplina().getNombre(), i.getNivel(), elo(i.getDisciplina()), vd[0] + vd[1], vd[0], vd[1]};
                });
        comboNuevaDisciplina = new JComboBox<>();
        comboNuevaDisciplina.setFont(Estilo.NORMAL);
        comboNivel = new JComboBox<>(InscripcionIndividual.NIVELES.toArray(new String[0]));
        comboNivel.setFont(Estilo.NORMAL);
        Formulario formInscripcion = new Formulario()
                .agregar("Disciplina:", comboNuevaDisciplina)
                .agregar("Nivel inicial:", comboNivel)
                .agregarBotones(Boton.primario("Inscribirme", e -> inscribirme()))
                .agregarEspacioFinal();
        PanelTarjeta tarjetaInscripcion = new PanelTarjeta("Nueva inscripción", formInscripcion);
        tarjetaInscripcion.setPie(UtilSocio.nota("Tu puntaje ELO inicial depende del nivel: principiante 1000, "
                + "intermedio 1250 y avanzado 1500.", 230));
        tarjetaInscripcion.setPreferredSize(new Dimension(330, 0));
        JPanel pestanaInscripciones = dividir(new PanelTarjeta("Mis disciplinas", tablaInscripciones), tarjetaInscripcion);

        tablaPracticas = new TablaObjetos<>(new String[]{"Fecha", "Disciplina", "Rival", "Resultado", "Mis estadísticas"},
                p -> new Object[]{Estilo.fecha(p.getFecha()), p.getDisciplina().getNombre(), p.getRival(socio()).getLogin(),
                        UtilSocio.resultado(p, socio()), describir(p.getEstadistica(socio()))});
        tablaPracticas.setAnchoColumna(0, 95);
        tablaPracticas.setAnchoColumna(1, 95);
        tablaPracticas.setAnchoColumna(2, 80);
        tablaPracticas.setAnchoColumna(3, 80);
        tablaPracticas.setAnchoColumna(4, 250);
        tablaPracticas.alSeleccionar(p -> mostrarPractica(p));

        comboDisciplinaPractica = new JComboBox<>();
        comboDisciplinaPractica.setFont(Estilo.NORMAL);
        comboDisciplinaPractica.addActionListener(e -> {
            if (!cargando) {
                recargarRivales();
            }
        });
        comboRival = new JComboBox<>();
        comboRival.setFont(Estilo.NORMAL);
        selectorFechaPractica = new SelectorFecha(LocalDate.now());
        Formulario formProgramar = new Formulario()
                .agregar("Disciplina:", comboDisciplinaPractica)
                .agregar("Rival:", comboRival)
                .agregar("Fecha:", selectorFechaPractica)
                .agregarBotones(Boton.primario("Programar práctica", e -> programar()));
        PanelTarjeta tarjetaProgramar = new PanelTarjeta("Programar práctica", formProgramar);

        practicaElegida = Estilo.etiqueta("Selecciona una práctica pendiente");
        practicaElegida.setFont(Estilo.NEGRITA);
        comboGanador = new JComboBox<>();
        comboGanador.setFont(Estilo.NORMAL);
        campoSets = Estilo.campoTexto(5);
        campoGames = Estilo.campoTexto(5);
        campoAces = Estilo.campoTexto(5);
        campoErrores = Estilo.campoTexto(5);
        campoPuntos = Estilo.campoTexto(5);
        formularioResultado = new Formulario()
                .agregar("Práctica:", practicaElegida)
                .agregar("Ganador:", comboGanador)
                .agregar("Mis sets ganados:", campoSets)
                .agregar("Games:", campoGames)
                .agregar("Aces:", campoAces)
                .agregar("Errores no forzados:", campoErrores)
                .agregar("Puntos totales:", campoPuntos);
        mostrarFila(campoPuntos, false);
        formularioResultado.agregarBotones(Boton.primario("Registrar resultado", e -> registrarResultado()));
        PanelTarjeta tarjetaResultado = new PanelTarjeta("Registrar resultado", formularioResultado);
        tarjetaResultado.setPie(UtilSocio.nota("Tus estadísticas son opcionales: deja los sets vacíos para "
                + "registrar solo el ganador.", 280));

        JPanel formularios = columna(16, tarjetaProgramar, tarjetaResultado);
        UtilSocio.PanelDesplazable contenedor = new UtilSocio.PanelDesplazable(new BorderLayout());
        contenedor.add(formularios, BorderLayout.NORTH);
        javax.swing.JScrollPane contenedorFormularios = new javax.swing.JScrollPane(contenedor,
                javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        contenedorFormularios.setBorder(BorderFactory.createEmptyBorder());
        contenedorFormularios.getViewport().setBackground(Estilo.FONDO);
        contenedorFormularios.getVerticalScrollBar().setUnitIncrement(16);
        contenedorFormularios.setPreferredSize(new Dimension(400, 0));
        JPanel pestanaPracticas = dividir(new PanelTarjeta("Mis partidos de práctica", tablaPracticas), contenedorFormularios);

        ordenRanking = new ArrayList<>();
        comboRanking = new JComboBox<>();
        comboRanking.setFont(Estilo.NORMAL);
        comboRanking.addActionListener(e -> {
            if (!cargando) {
                actualizarRanking();
            }
        });
        tablaRanking = new TablaObjetos<>(new String[]{"Posición", "Jugador", "Nivel", "ELO", "Variación"},
                r -> {
                    InscripcionIndividual ins = r.getDisciplina().getInscripcion(r.getSocio());
                    String nombre = r.getSocio().getLogin() + (r.getSocio() == socio() ? " (tú)" : "");
                    int variacion = r.getElo() - r.getEloInicial();
                    return new Object[]{ordenRanking.indexOf(r) + 1, nombre, ins == null ? "" : ins.getNivel(), r.getElo(),
                            (variacion > 0 ? "+" : "") + variacion};
                });
        tablaRanking.setAnchoColumna(0, 70);
        tablaRanking.setAnchoColumna(1, 200);
        PanelTarjeta tarjetaRanking = new PanelTarjeta("Ranking de la disciplina", tablaRanking);
        JPanel selector = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        selector.setOpaque(false);
        selector.add(Estilo.etiqueta("Disciplina:"));
        selector.add(comboRanking);
        tarjetaRanking.agregarAccion(selector);
        JPanel pestanaRanking = envolver(tarjetaRanking);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilo.NEGRITA);
        pestanas.addTab("Mis disciplinas", pestanaInscripciones);
        pestanas.addTab("Partidos de práctica", pestanaPracticas);
        pestanas.addTab("Ranking", pestanaRanking);
        setContenido(pestanas);
    }

    private Socio socio() {
        return (Socio) usuario();
    }

    private static JPanel dividir(JComponent centro, JComponent derecha) {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(Estilo.FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        panel.add(centro, BorderLayout.CENTER);
        panel.add(derecha, BorderLayout.EAST);
        return panel;
    }

    private static JPanel envolver(JComponent contenido) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Estilo.FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        panel.add(contenido, BorderLayout.CENTER);
        return panel;
    }

    private int elo(DisciplinaIndividual d) {
        for (PuntajeRanking r : socio().getRankings()) {
            if (r.getDisciplina() == d) {
                return r.getElo();
            }
        }
        return 0;
    }

    private int[] victoriasDerrotas(DisciplinaIndividual d) {
        int[] vd = new int[2];
        for (PartidoPractica p : club().getPracticasDe(socio())) {
            if (p.getDisciplina() == d && p.isJugado()) {
                vd[p.getGanador() == socio() ? 0 : 1]++;
            }
        }
        return vd;
    }

    private static boolean esTenisDeMesa(DisciplinaIndividual d) {
        return d != null && d.getNombre().toLowerCase().contains("mesa");
    }

    private static String describir(EstadisticaDisciplina e) {
        if (e instanceof EstadisticaTenisPadel) {
            EstadisticaTenisPadel t = (EstadisticaTenisPadel) e;
            return "Sets " + t.getSets() + " · Games " + t.getGames() + " · Aces " + t.getAces() + " · Errores " + t.getErroresNoForzados();
        }
        if (e instanceof EstadisticaTenisMesa) {
            EstadisticaTenisMesa m = (EstadisticaTenisMesa) e;
            return "Sets " + m.getSets() + " · Puntos " + m.getPuntosTotales();
        }
        return "";
    }

    private void inscribirme() {
        ejecutar("Inscripción registrada. ¡Ya puedes reservar y programar prácticas!", () -> {
            DisciplinaIndividual d = Dialogos.requerido(Opcion.valorDe(comboNuevaDisciplina), "la disciplina");
            socio().inscribirseEnDisciplina(d, (String) comboNivel.getSelectedItem());
        });
    }

    private void programar() {
        ejecutar("Práctica programada.", () -> {
            DisciplinaIndividual d = Dialogos.requerido(Opcion.valorDe(comboDisciplinaPractica), "la disciplina");
            Socio rival = Dialogos.requerido(Opcion.valorDe(comboRival), "el rival");
            PartidoPractica p = socio().programarPartidoParactica(rival, d, selectorFechaPractica.getFecha());
            club().agregarPractica(p);
        });
    }

    private void mostrarFila(JComponent campo, boolean visible) {
        for (java.awt.Component c : formularioResultado.getComponents()) {
            if (c == campo || (c instanceof JLabel && ((JLabel) c).getLabelFor() == campo)) {
                c.setVisible(visible);
            }
        }
    }

    private void mostrarPractica(PartidoPractica p) {
        List<Opcion<Socio>> opciones = new ArrayList<>();
        if (p == null) {
            practicaElegida.setText("Selecciona una práctica pendiente");
        } else {
            Socio rival = p.getRival(socio());
            practicaElegida.setText(p.getDisciplina().getNombre() + " vs " + rival.getLogin() + " (" + Estilo.fecha(p.getFecha()) + ")");
            opciones.add(new Opcion<>("Yo (" + socio().getLogin() + ")", socio()));
            opciones.add(new Opcion<>(rival.getLogin(), rival));
            boolean mesa = esTenisDeMesa(p.getDisciplina());
            mostrarFila(campoGames, !mesa);
            mostrarFila(campoAces, !mesa);
            mostrarFila(campoErrores, !mesa);
            mostrarFila(campoPuntos, mesa);
        }
        comboGanador.removeAllItems();
        for (Opcion<Socio> o : opciones) {
            comboGanador.addItem(o);
        }
        revalidate();
        repaint();
    }

    private void registrarResultado() {
        ejecutar("Resultado registrado y ranking actualizado.", () -> {
            PartidoPractica p = Dialogos.requerido(tablaPracticas.getSeleccionado(), "una práctica de la tabla");
            if (p.isJugado()) {
                throw new ClubException("Esa práctica ya tiene resultado registrado.");
            }
            if (p.getFecha().isAfter(LocalDate.now())) {
                throw new ClubException("La práctica está programada para el " + Estilo.fecha(p.getFecha())
                        + "; registra el resultado cuando se haya jugado.");
            }
            Socio ganador = Dialogos.requerido(Opcion.valorDe(comboGanador), "el ganador");
            EstadisticaDisciplina estadistica = null;
            if (!campoSets.getText().isBlank()) {
                int sets = noNegativo(campoSets, "Mis sets ganados");
                if (esTenisDeMesa(p.getDisciplina())) {
                    estadistica = new EstadisticaTenisMesa(sets, socio(), opcional(campoPuntos, "Puntos totales"));
                } else {
                    estadistica = new EstadisticaTenisPadel(sets, socio(), opcional(campoGames, "Games"),
                            opcional(campoAces, "Aces"), opcional(campoErrores, "Errores no forzados"));
                }
            }
            if (estadistica != null) {
                p.agregarEstadistica(estadistica);
            }
            p.actualizarRanking(ganador);
            for (JTextField campo : new JTextField[]{campoSets, campoGames, campoAces, campoErrores, campoPuntos}) {
                campo.setText("");
            }
        });
    }

    private static int noNegativo(JTextField campo, String nombre) {
        int valor = Dialogos.entero(campo.getText(), nombre);
        if (valor < 0) {
            throw new ClubException("El campo '" + nombre + "' no puede ser negativo.");
        }
        return valor;
    }

    private static int opcional(JTextField campo, String nombre) {
        return campo.getText().isBlank() ? 0 : noNegativo(campo, nombre);
    }

    private void recargarRivales() {
        DisciplinaIndividual d = Opcion.valorDe(comboDisciplinaPractica);
        List<Opcion<Socio>> rivales = new ArrayList<>();
        if (d != null) {
            List<InscripcionIndividual> inscripciones = new ArrayList<>(d.getInscripciones());
            inscripciones.sort(Comparator.comparing(i -> i.getSocio().getLogin()));
            for (InscripcionIndividual i : inscripciones) {
                if (i.getSocio() != socio() && i.getSocio().isActivo()) {
                    rivales.add(new Opcion<>(i.getSocio().getLogin() + " (" + i.getNivel().toLowerCase() + ")", i.getSocio()));
                }
            }
        }
        Estilo.recargarCombo(comboRival, rivales);
        if (comboRival.getSelectedIndex() < 0 && comboRival.getItemCount() > 0) {
            comboRival.setSelectedIndex(0);
        }
    }

    private void actualizarRanking() {
        DisciplinaIndividual d = (DisciplinaIndividual) comboRanking.getSelectedItem();
        ordenRanking.clear();
        if (d != null) {
            for (InscripcionIndividual i : d.getInscripciones()) {
                for (PuntajeRanking r : i.getSocio().getRankings()) {
                    if (r.getDisciplina() == d) {
                        ordenRanking.add(r);
                    }
                }
            }
            ordenRanking.sort(Comparator.comparingInt(PuntajeRanking::getElo).reversed());
        }
        tablaRanking.setDatos(ordenRanking);
    }

    @Override
    public void refrescar() {
        cargando = true;
        Socio s = socio();
        tablaInscripciones.setDatos(s.getInscripciones());
        List<DisciplinaIndividual> disponibles = new ArrayList<>();
        List<DisciplinaIndividual> mias = new ArrayList<>();
        for (DisciplinaIndividual d : club().getDisciplinas()) {
            if (s.getInscripcion(d) == null) {
                disponibles.add(d);
            } else {
                mias.add(d);
            }
        }
        Estilo.recargarCombo(comboNuevaDisciplina, Opcion.lista(null, disponibles));
        Estilo.recargarCombo(comboDisciplinaPractica, Opcion.lista(null, mias));
        if (comboDisciplinaPractica.getSelectedIndex() < 0 && comboDisciplinaPractica.getItemCount() > 0) {
            comboDisciplinaPractica.setSelectedIndex(0);
        }
        recargarRivales();
        List<PartidoPractica> practicas = club().getPracticasDe(s);
        practicas.sort(Comparator.comparing(PartidoPractica::isJugado).thenComparing(PartidoPractica::getFecha, Comparator.reverseOrder()));
        tablaPracticas.setDatos(practicas);
        mostrarPractica(null);
        Estilo.recargarCombo(comboRanking, new ArrayList<>(club().getDisciplinas()));
        if (comboRanking.getSelectedIndex() < 0 && comboRanking.getItemCount() > 0) {
            comboRanking.setSelectedIndex(0);
        }
        cargando = false;
        actualizarRanking();
        long pendientes = practicas.stream().filter(p -> !p.isJugado()).count();
        setSubtitulo("Inscrito en " + mias.size() + " disciplina(s) · " + pendientes + " práctica(s) pendiente(s) de resultado");
    }
}
