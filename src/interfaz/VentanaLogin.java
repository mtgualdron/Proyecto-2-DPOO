package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import Usuarios.Usuario;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.LogoClub;

public class VentanaLogin extends JFrame {

    private final ContextoAplicacion ctx;
    private final JTextField campoLogin;
    private final JPasswordField campoContrasena;
    private final JLabel mensajeError;

    public VentanaLogin(ContextoAplicacion ctx) {
        super("Club Deportivo Séneca - Inicio de sesión");
        this.ctx = ctx;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(820, 500);
        setMinimumSize(new Dimension(720, 460));
        setLocationRelativeTo(null);

        campoLogin = Estilo.campoTexto(20);
        campoContrasena = Estilo.campoContrasena(20);
        mensajeError = new JLabel(" ");
        mensajeError.setFont(Estilo.NORMAL);
        mensajeError.setForeground(Estilo.ERROR);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(crearPanelMarca(), BorderLayout.WEST);
        raiz.add(crearPanelFormulario(), BorderLayout.CENTER);
        raiz.add(crearPie(), BorderLayout.SOUTH);
        setContentPane(raiz);

        campoLogin.addActionListener(e -> campoContrasena.requestFocusInWindow());
        campoContrasena.addActionListener(e -> ingresar());
    }

    private JPanel crearPanelMarca() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Estilo.PRIMARIO_OSCURO);
        panel.setPreferredSize(new Dimension(320, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(0, 24, 18, 24);
        panel.add(new LogoClub(130), c);
        JLabel nombre = new JLabel("CLUB DEPORTIVO SÉNECA", SwingConstants.CENTER);
        nombre.setFont(Estilo.fuente(java.awt.Font.BOLD, 19));
        nombre.setForeground(Color.WHITE);
        c.gridy = 1;
        c.insets = new Insets(0, 24, 8, 24);
        panel.add(nombre, c);
        JLabel lema = new JLabel("<html><div style='text-align:center'>Sistema de gestión deportiva<br>y administrativa</div></html>", SwingConstants.CENTER);
        lema.setFont(Estilo.NORMAL);
        lema.setForeground(new Color(0xC7D5E8));
        c.gridy = 2;
        panel.add(lema, c);
        return panel;
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        JPanel contenido = new JPanel(new GridBagLayout());
        contenido.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 1;

        c.gridy = 0;
        c.insets = new Insets(0, 0, 4, 0);
        contenido.add(Estilo.titulo("Iniciar sesión"), c);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 22, 0);
        JLabel indicacion = Estilo.etiqueta("Ingrese sus credenciales para acceder al sistema.");
        indicacion.setForeground(Estilo.TEXTO_SECUNDARIO);
        contenido.add(indicacion, c);
        c.gridy = 2;
        c.insets = new Insets(0, 0, 4, 0);
        contenido.add(Estilo.etiqueta("Usuario (login):"), c);
        c.gridy = 3;
        c.insets = new Insets(0, 0, 14, 0);
        contenido.add(campoLogin, c);
        c.gridy = 4;
        c.insets = new Insets(0, 0, 4, 0);
        contenido.add(Estilo.etiqueta("Contraseña:"), c);
        c.gridy = 5;
        c.insets = new Insets(0, 0, 8, 0);
        contenido.add(campoContrasena, c);
        c.gridy = 6;
        c.insets = new Insets(0, 0, 14, 0);
        contenido.add(mensajeError, c);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botones.setOpaque(false);
        Boton ingresar = Boton.primario("Ingresar", e -> ingresar());
        ingresar.setPreferredSize(new Dimension(130, 36));
        Boton salir = Boton.secundario("Salir", e -> System.exit(0));
        salir.setPreferredSize(new Dimension(110, 36));
        botones.add(ingresar);
        botones.add(javax.swing.Box.createHorizontalStrut(10));
        botones.add(salir);
        c.gridy = 7;
        c.insets = new Insets(0, 0, 0, 0);
        contenido.add(botones, c);

        JButton recuperar = new JButton("Recuperar contraseña");
        recuperar.setFont(Estilo.NORMAL);
        recuperar.setForeground(Estilo.PRIMARIO);
        recuperar.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        recuperar.setContentAreaFilled(false);
        recuperar.setFocusPainted(false);
        recuperar.setHorizontalAlignment(SwingConstants.LEFT);
        recuperar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        recuperar.addActionListener(e -> recuperarContrasena());
        c.gridy = 8;
        c.insets = new Insets(14, 0, 0, 0);
        contenido.add(recuperar, c);

        contenido.setPreferredSize(new Dimension(330, 365));
        panel.add(contenido);
        return panel;
    }

    private JPanel crearPie() {
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
        pie.setBackground(Estilo.MENU);
        pie.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.BORDE));
        String carpeta = ctx.getPersistencia().CARPETA_DATOS;
        pie.add(Estilo.etiquetaSecundaria("Datos cargados desde /" + carpeta + "   |   Versión Proyecto 3"));
        return pie;
    }

    private void ingresar() {
        String login = campoLogin.getText().trim();
        String contrasena = new String(campoContrasena.getPassword());
        if (login.isEmpty() || contrasena.isEmpty()) {
            mensajeError.setText("Ingrese usuario y contraseña.");
            return;
        }
        Usuario usuario = ctx.getClub().autenticar(login, contrasena);
        if (usuario == null) {
            mensajeError.setText("Usuario o contraseña incorrectos.");
            campoContrasena.setText("");
            campoContrasena.requestFocusInWindow();
            return;
        }
        ctx.setUsuarioActual(usuario);
        VentanaPrincipal ventana = VentanaPrincipal.crearPara(ctx, usuario);
        ventana.setVisible(true);
        dispose();
    }

    private void recuperarContrasena() {
        String login = campoLogin.getText().trim();
        String quien = login.isEmpty() ? "tu usuario" : "el usuario '" + login + "'";
        Dialogos.info(this, "<html><body style='width:330px'>Por seguridad, las contraseñas no se envían por correo ni se muestran "
                + "en pantalla.<br><br>Pide al administrador del club que restablezca la contraseña de " + quien
                + " desde <b>Usuarios → Restablecer contraseña</b>. Luego podrás ingresar con la nueva clave.</body></html>");
    }

    public void limpiar() {
        campoLogin.setText("");
        campoContrasena.setText("");
        mensajeError.setText(" ");
    }
}
