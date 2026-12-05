package interfaz.admin;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import Usuarios.Administrador;
import Usuarios.Empleado;
import Usuarios.Socio;
import Usuarios.Usuario;
import TiendaCafeteria.Venta;
import interfaz.ContextoAplicacion;
import interfaz.componentes.Boton;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import interfaz.componentes.Formulario;
import interfaz.componentes.PanelTarjeta;
import interfaz.componentes.TablaObjetos;

public class PanelUsuarios extends PanelAdmin {

    private static final String TODOS = "Todos los roles";

    private final TablaObjetos<Usuario> tabla;
    private final JTextField buscar;
    private final JComboBox<String> rol;
    private final JTextField loginSocio;
    private final JPasswordField contrasenaSocio;
    private final JTextField edadSocio;
    private final JComboBox<String> tipoEmpleado;
    private final JTextField loginEmpleado;
    private final JPasswordField contrasenaEmpleado;
    private final JTextField codigoEmpleado;

    public PanelUsuarios(ContextoAplicacion ctx) {
        super(ctx, "Gestión de usuarios", "Crea socios y empleados, cobra mensualidades y da de baja jugadores");
        tabla = new TablaObjetos<>(new String[]{"Login", "Rol", "Edad", "Apto", "Puntos", "Código desc.", "Estado"}, this::fila);
        tabla.setAnchoColumna(0, 120);
        buscar = Estilo.campoTexto(14);
        buscar.setToolTipText("Filtra por login");
        rol = Estilo.combo(List.of(TODOS, "Socio", "Entrenador", "Fisioterapeuta", "Administrador"));
        alEscribir(buscar, this::filtrar);
        rol.addActionListener(e -> filtrar());

        JPanel filtros = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(Estilo.etiqueta("Buscar:"));
        filtros.add(buscar);
        filtros.add(Estilo.etiqueta("Rol:"));
        filtros.add(rol);

        PanelTarjeta tarjetaTabla = new PanelTarjeta("Usuarios registrados");
        JPanel cuerpo = new JPanel(new BorderLayout(0, 10));
        cuerpo.setOpaque(false);
        cuerpo.add(filtros, BorderLayout.NORTH);
        cuerpo.add(tabla, BorderLayout.CENTER);
        tarjetaTabla.setContenido(cuerpo);
        tarjetaTabla.agregarBotonPie(Boton.secundario("Restablecer contraseña", e -> restablecerContrasena()));
        tarjetaTabla.agregarBotonPie(Boton.secundario("Registrar mensualidad", e -> registrarMensualidad()));
        tarjetaTabla.agregarBotonPie(Boton.peligro("Dar de baja jugador", e -> darDeBaja()));

        loginSocio = Estilo.campoTexto(14);
        contrasenaSocio = Estilo.campoContrasena(14);
        edadSocio = Estilo.campoTexto(5);
        Formulario formSocio = new Formulario()
                .agregar("Login", loginSocio)
                .agregar("Contraseña", contrasenaSocio)
                .agregar("Edad", edadSocio)
                .agregarBotones(Boton.primario("Crear socio", e -> crearSocio()));

        tipoEmpleado = Estilo.combo(List.of(Administrador.ENTRENADOR, Administrador.FISIOTERAPEUTA));
        loginEmpleado = Estilo.campoTexto(14);
        contrasenaEmpleado = Estilo.campoContrasena(14);
        codigoEmpleado = Estilo.campoTexto(10);
        Formulario formEmpleado = new Formulario()
                .agregar("Tipo", tipoEmpleado)
                .agregar("Login", loginEmpleado)
                .agregar("Contraseña", contrasenaEmpleado)
                .agregar("Código desc.", codigoEmpleado)
                .agregarBotones(Boton.primario("Registrar empleado", e -> registrarEmpleado()));

        JPanel lateral = columna(16, new PanelTarjeta("Nuevo socio", formSocio), new PanelTarjeta("Nuevo empleado", formEmpleado));
        JPanel envoltura = new JPanel(new BorderLayout());
        envoltura.setOpaque(false);
        envoltura.add(lateral, BorderLayout.NORTH);
        setContenido(conLateral(tarjetaTabla, envoltura, 330));
    }

    private Object[] fila(Usuario u) {
        if (u instanceof Socio) {
            Socio s = (Socio) u;
            return new Object[]{s.getLogin(), s.getRol(), s.getEdad(), Estilo.siNo(s.isFisicoApto()), s.getPuntosFidelidad(), "",
                    s.isActivo() ? "Activo" : "Dado de baja"};
        }
        String codigo = u instanceof Empleado ? ((Empleado) u).getCodigoDescuento() : "";
        return new Object[]{u.getLogin(), u.getRol(), "", "", u.getPuntosFidelidad(), codigo, "Activo"};
    }

    @Override
    public void refrescar() {
        filtrar();
    }

    private void filtrar() {
        String texto = buscar.getText().trim().toLowerCase(Locale.ROOT);
        String rolElegido = (String) rol.getSelectedItem();
        List<Usuario> lista = new ArrayList<>();
        for (Usuario u : club().getUsuarios()) {
            boolean coincideTexto = texto.isEmpty() || u.getLogin().toLowerCase(Locale.ROOT).contains(texto);
            boolean coincideRol = rolElegido == null || TODOS.equals(rolElegido) || rolElegido.equals(u.getRol());
            if (coincideTexto && coincideRol) {
                lista.add(u);
            }
        }
        lista.sort(Comparator.comparing(Usuario::getRol).thenComparing(Usuario::getLogin));
        tabla.setDatos(lista);
    }

    private Socio socioSeleccionado() {
        Usuario u = tabla.getSeleccionado();
        if (!(u instanceof Socio)) {
            throw new Excepciones.ClubException("Selecciona un socio en la tabla de usuarios.");
        }
        return (Socio) u;
    }

    private void crearSocio() {
        ejecutar("Socio creado correctamente.", () -> {
            int edad = Dialogos.entero(edadSocio.getText(), "Edad");
            admin().crearJugador(club(), loginSocio.getText().trim(), new String(contrasenaSocio.getPassword()), edad);
            loginSocio.setText("");
            contrasenaSocio.setText("");
            edadSocio.setText("");
        });
    }

    private void restablecerContrasena() {
        Usuario usuario = tabla.getSeleccionado();
        if (usuario == null) {
            Dialogos.error(this, "Selecciona un usuario en la tabla.");
            return;
        }
        JPasswordField nueva = Estilo.campoContrasena(14);
        JPasswordField confirmacion = Estilo.campoContrasena(14);
        Formulario formulario = new Formulario()
                .agregar("Nueva contraseña", nueva)
                .agregar("Confirmar", confirmacion);
        if (!Dialogos.formulario(this, "Restablecer contraseña de " + usuario.getLogin(), formulario)) {
            return;
        }
        ejecutar("La contraseña de " + usuario.getLogin() + " fue restablecida.", () -> {
            String clave = new String(nueva.getPassword());
            if (!clave.equals(new String(confirmacion.getPassword()))) {
                throw new Excepciones.ClubException("Las contraseñas no coinciden.");
            }
            admin().restablecerContrasena(club(), usuario, clave);
        });
    }

    private void registrarEmpleado() {
        ejecutar("Empleado registrado correctamente.", () -> {
            admin().registrarEmpleado(club(), (String) tipoEmpleado.getSelectedItem(), loginEmpleado.getText().trim(),
                    new String(contrasenaEmpleado.getPassword()), codigoEmpleado.getText());
            loginEmpleado.setText("");
            contrasenaEmpleado.setText("");
            codigoEmpleado.setText("");
        });
    }

    private void darDeBaja() {
        Socio socio;
        try {
            socio = socioSeleccionado();
        } catch (Excepciones.ClubException e) {
            Dialogos.error(this, e.getMessage());
            return;
        }
        if (!Dialogos.confirmar(this, "¿Dar de baja a " + socio.getLogin() + "? Saldrá de todos sus equipos y no podrá iniciar sesión.")) {
            return;
        }
        ejecutar(socio.getLogin() + " fue dado de baja.", () -> admin().darDeBajaJugador(club(), socio));
    }

    private void registrarMensualidad() {
        ejecutar(null, () -> {
            Socio socio = socioSeleccionado();
            Venta venta = admin().registrarMensualidad(club(), socio, ctx.hoy());
            Dialogos.info(this, "Mensualidad registrada para " + socio.getLogin() + ": " + Estilo.moneda(venta.calcularTotal())
                    + " (incluye IVA de " + Estilo.moneda(venta.getImpuesto()) + ").");
        });
    }
}
