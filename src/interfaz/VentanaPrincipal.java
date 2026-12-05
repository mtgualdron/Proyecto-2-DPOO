package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import Usuarios.Administrador;
import Usuarios.Entrenador;
import Usuarios.Fisioterapeuta;
import Usuarios.Socio;
import Usuarios.Usuario;
import interfaz.componentes.Boton;
import interfaz.componentes.Estilo;
import interfaz.componentes.LogoClub;
import interfaz.componentes.PanelSeccion;

public abstract class VentanaPrincipal extends JFrame {

    protected final ContextoAplicacion ctx;
    private final CardLayout tarjetas;
    private final JPanel contenedor;
    private final JPanel menu;
    private final Map<String, PanelSeccion> secciones;
    private final Map<String, BotonMenu> botones;
    private String seccionActual;

    protected VentanaPrincipal(ContextoAplicacion ctx, String rol) {
        super("Club Deportivo Séneca - " + rol.toUpperCase());
        this.ctx = ctx;
        this.tarjetas = new CardLayout();
        this.contenedor = new JPanel(tarjetas);
        this.contenedor.setBackground(Estilo.FONDO);
        this.menu = new JPanel();
        this.menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        this.menu.setBackground(Estilo.MENU);
        this.menu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Estilo.BORDE),
                BorderFactory.createEmptyBorder(14, 10, 14, 10)));
        this.menu.setPreferredSize(new Dimension(220, 0));
        this.secciones = new LinkedHashMap<>();
        this.botones = new LinkedHashMap<>();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1320, 820);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(crearEncabezado(rol), BorderLayout.NORTH);
        raiz.add(menu, BorderLayout.WEST);
        raiz.add(contenedor, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    public static VentanaPrincipal crearPara(ContextoAplicacion ctx, Usuario usuario) {
        VentanaPrincipal ventana;
        if (usuario instanceof Administrador) {
            ventana = new VentanaAdministrador(ctx);
        } else if (usuario instanceof Entrenador) {
            ventana = new VentanaEntrenador(ctx);
        } else if (usuario instanceof Fisioterapeuta) {
            ventana = new VentanaFisioterapeuta(ctx);
        } else if (usuario instanceof Socio) {
            ventana = new VentanaSocio(ctx);
        } else {
            throw new IllegalArgumentException("No existe una ventana para el rol " + usuario.getRol());
        }
        ventana.inicializar();
        return ventana;
    }

    protected abstract void crearSecciones();

    private void inicializar() {
        crearSecciones();
        menu.add(Box.createVerticalGlue());
        if (!secciones.isEmpty()) {
            mostrarSeccion(secciones.keySet().iterator().next());
        }
    }

    protected void agregarSeccion(String nombre, PanelSeccion panel) {
        secciones.put(nombre, panel);
        contenedor.add(panel, nombre);
        BotonMenu boton = new BotonMenu(nombre);
        boton.addActionListener(e -> mostrarSeccion(nombre));
        botones.put(nombre, boton);
        menu.add(boton);
        menu.add(Box.createVerticalStrut(2));
    }

    public void mostrarSeccion(String nombre) {
        PanelSeccion panel = secciones.get(nombre);
        if (panel == null) {
            return;
        }
        panel.refrescar();
        tarjetas.show(contenedor, nombre);
        seccionActual = nombre;
        for (Map.Entry<String, BotonMenu> e : botones.entrySet()) {
            e.getValue().setSeleccionado(e.getKey().equals(nombre));
        }
    }

    public String getSeccionActual() {
        return seccionActual;
    }

    private JPanel crearEncabezado(String rol) {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(Estilo.PRIMARIO_OSCURO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        marca.setOpaque(false);
        marca.add(new LogoClub(38));
        JLabel nombre = new JLabel("CLUB DEPORTIVO SÉNECA");
        nombre.setFont(Estilo.fuente(java.awt.Font.BOLD, 16));
        nombre.setForeground(Color.WHITE);
        marca.add(nombre);
        encabezado.add(marca, BorderLayout.WEST);

        JPanel sesion = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        sesion.setOpaque(false);
        JLabel usuario = new JLabel(ctx.getUsuarioActual().getLogin() + "   |   Rol: " + rol);
        usuario.setFont(Estilo.NORMAL);
        usuario.setForeground(new Color(0xDCE6F2));
        sesion.add(usuario);
        sesion.add(Boton.claro("Salir", e -> cerrarSesion()));
        encabezado.add(sesion, BorderLayout.EAST);
        return encabezado;
    }

    private void cerrarSesion() {
        ctx.setUsuarioActual(null);
        VentanaLogin login = new VentanaLogin(ctx);
        login.setVisible(true);
        dispose();
    }

    private static class BotonMenu extends JButton {

        private boolean seleccionado;
        private boolean encima;

        BotonMenu(String texto) {
            super(texto);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(Estilo.NORMAL);
            setForeground(Estilo.TEXTO);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 10));
            setAlignmentX(LEFT_ALIGNMENT);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }
            });
        }

        void setSeleccionado(boolean valor) {
            seleccionado = valor;
            setFont(valor ? Estilo.NEGRITA : Estilo.NORMAL);
            setForeground(valor ? Estilo.PRIMARIO : Estilo.TEXTO);
            repaint();
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (seleccionado) {
                g2.setColor(Estilo.PRIMARIO_SUAVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Estilo.PRIMARIO);
                g2.fillRoundRect(0, 6, 4, getHeight() - 12, 4, 4);
            } else if (encima) {
                g2.setColor(new Color(0xE2E7EE));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
