package Usuarios;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import Competencias.Competencia;
import Competencias.EquipoExterno;
import Competencias.InscripcionCompetencia;
import DeporteConjunto.Categoria;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import DeporteIndividual.Reserva;
import Entrenamiento.SesionesEntrenamiento;
import Excepciones.CantidadInvalidaException;
import Excepciones.ClubException;
import Excepciones.UbicacionInvalidaException;
import Partidos.Partido;
import Partidos.PartidoCompetencia;
import Partidos.PartidoInterno;
import TiendaCafeteria.Articulo;
import TiendaCafeteria.TiendaDeportiva;
import TiendaCafeteria.Venta;
import club.Club;

public class Administrador extends Usuario {

    public static final int min_disponibles = 2;
    public static final double VALOR_MENSUALIDAD = 150000.0;
    public static final double IVA_MENSUALIDAD = 0.19;
    public static final String ENTRENADOR = "ENTRENADOR";
    public static final String FISIOTERAPEUTA = "FISIOTERAPEUTA";

    public Administrador(String login, String contrasena) throws ClubException {
        super(login, contrasena);
    }

    @Override
    public String getRol() {
        return "Administrador";
    }

    public Socio crearJugador(Club club, String login, String contrasena, int edad) throws ClubException {
        validarCredenciales(club, login, contrasena);
        Socio nuevo = new Socio(login.trim(), contrasena, edad);
        club.agregarUsuario(nuevo);
        return nuevo;
    }

    public Empleado registrarEmpleado(Club club, String tipo, String login, String contrasena, String codigo)
            throws ClubException {
        validarCredenciales(club, login, contrasena);
        if (codigo == null || codigo.isBlank()) {
            throw new ClubException("Todo empleado necesita un código de descuento.");
        }
        if (club.buscarEmpleadoPorCodigo(codigo) != null) {
            throw new ClubException("El código de descuento " + codigo.trim() + " ya está asignado a otro empleado.");
        }
        Empleado nuevo;
        if (ENTRENADOR.equalsIgnoreCase(tipo)) {
            nuevo = new Entrenador(login.trim(), contrasena, codigo.trim().toUpperCase());
        } else if (FISIOTERAPEUTA.equalsIgnoreCase(tipo)) {
            nuevo = new Fisioterapeuta(login.trim(), contrasena, codigo.trim().toUpperCase());
        } else {
            throw new ClubException("El tipo de empleado debe ser ENTRENADOR o FISIOTERAPEUTA.");
        }
        club.agregarUsuario(nuevo);
        return nuevo;
    }

    private void validarCredenciales(Club club, String login, String contrasena) {
        if (login == null || login.isBlank()) {
            throw new ClubException("El login no puede estar vacío.");
        }
        if (contrasena == null || contrasena.isBlank()) {
            throw new ClubException("La contraseña no puede estar vacía.");
        }
        if (login.contains(";") || contrasena.contains(";")) {
            throw new ClubException("El login y la contraseña no pueden contener ';'.");
        }
        if (club.existeLogin(login)) {
            throw new ClubException("Ya existe un usuario con el login '" + login.trim() + "'.");
        }
    }

    public void restablecerContrasena(Club club, Usuario usuario, String nueva) throws ClubException {
        if (usuario == null || club.buscarUsuario(usuario.getLogin()) != usuario) {
            throw new ClubException("Selecciona un usuario registrado en el club.");
        }
        if (nueva == null || nueva.isBlank()) {
            throw new ClubException("La nueva contraseña no puede estar vacía.");
        }
        if (nueva.contains(";")) {
            throw new ClubException("La contraseña no puede contener ';'.");
        }
        usuario.setContraseña(nueva);
    }

    public Equipo crearEquipo(Club club, String nombre, DeporteConjunto deporte, Categoria categoria, int cupoMaximo)
            throws ClubException {
        if (nombre != null && club.buscarEquipo(nombre.trim()) != null) {
            throw new ClubException("Ya existe un equipo llamado '" + nombre.trim() + "'.");
        }
        Equipo nuevo = new Equipo(nombre, deporte, categoria, cupoMaximo);
        club.agregarEquipo(nuevo);
        return nuevo;
    }

    public void darDeBajaEquipo(Club club, Equipo equipo) throws ClubException {
        if (equipo == null || club.buscarEquipo(equipo.getNombre()) != equipo) {
            throw new ClubException("No encontramos ese equipo entre los equipos del club.");
        }
        if (!equipo.isActivo()) {
            throw new ClubException("El equipo " + equipo.getNombre() + " ya estaba dado de baja.");
        }
        equipo.darDeBaja();
    }

    public void darDeBajaJugador(Club club, Socio jugador) throws ClubException {
        if (jugador == null || club.buscarSocio(jugador.getLogin()) != jugador) {
            throw new ClubException("No encontramos a ese jugador entre los jugadores del club.");
        }
        if (!jugador.isActivo()) {
            throw new ClubException(jugador.getLogin() + " ya estaba dado de baja.");
        }
        for (Equipo e : club.getEquipos()) {
            if (e.tieneJugador(jugador)) {
                e.retirarJugador(jugador);
            }
        }
        jugador.setActivo(false);
    }

    public PartidoInterno programarPartidoInterno(Club club, Equipo local, Equipo visitante, LocalDate fecha,
            int marcadorLocal, int marcadorVisitante) throws ClubException {
        if (local == null || visitante == null || local == visitante) {
            throw new ClubException("Elige dos equipos distintos para el partido.");
        }
        if (!local.isActivo() || !visitante.isActivo()) {
            throw new ClubException("Solo los equipos activos pueden jugar partidos.");
        }
        if (!local.getDeporte().equals(visitante.getDeporte())) {
            throw new ClubException(local.getNombre() + " y " + visitante.getNombre() + " no practican el mismo deporte.");
        }
        if (fecha == null) {
            throw new ClubException("Indica la fecha del partido.");
        }
        List<Equipo> equipos = new ArrayList<>();
        equipos.add(local);
        equipos.add(visitante);
        PartidoInterno partido = new PartidoInterno(aDate(fecha), local.getDeporte(), equipos);
        if (!partido.puedeJugarse(local)) {
            throw new ClubException("El partido no puede jugarse: algún equipo no completa el mínimo de "
                    + local.getDeporte().getNumeroMinimoJugadores() + " jugadores habilitados.");
        }
        partido.registrarMarcador(marcadorLocal, marcadorVisitante);
        List<Socio> participantes = new ArrayList<>();
        for (Equipo e : equipos) {
            for (Socio s : e.getJugadores()) {
                if (s.estaHabilitadoParaJugar(e.getDeporte())) {
                    participantes.add(s);
                }
            }
        }
        registrarParticipacion(club, partido, equipos, participantes);
        return partido;
    }

    public Competencia crearCompetencia(Club club, String nombre, String entidad, int temporada, String formato)
            throws ClubException {
        if (nombre != null && club.buscarCompetencia(nombre.trim()) != null) {
            throw new ClubException("Ya existe una competencia llamada '" + nombre.trim() + "'.");
        }
        Competencia competencia = new Competencia(nombre, entidad, temporada, formato);
        club.agregarCompetencia(competencia);
        return competencia;
    }

    public PartidoCompetencia registrarPartidoCompetencia(Club club, Competencia competencia, Equipo equipo,
            EquipoExterno rival, LocalDate fecha, boolean clubEsLocal, String escenario, int golesClub, int golesRival)
            throws ClubException {
        PartidoCompetencia partido = prepararPartidoCompetencia(competencia, equipo, rival, fecha, clubEsLocal, escenario,
                golesClub, golesRival);
        confirmarPartidoCompetencia(club, competencia, equipo, partido);
        return partido;
    }

    public PartidoCompetencia registrarPartidoCompetencia(Club club, Competencia competencia, Equipo equipo,
            String nombreRival, String clubRival, LocalDate fecha, boolean clubEsLocal, String escenario, int golesClub,
            int golesRival) throws ClubException {
        if (competencia == null) {
            throw new ClubException("Indica la competencia, el equipo del club, el rival y la fecha.");
        }
        EquipoExterno rival = competencia.buscarEquipoExterno(nombreRival);
        boolean nuevo = rival == null;
        if (nuevo) {
            rival = new EquipoExterno(nombreRival, clubRival);
        }
        PartidoCompetencia partido = prepararPartidoCompetencia(competencia, equipo, rival, fecha, clubEsLocal, escenario,
                golesClub, golesRival);
        if (nuevo) {
            competencia.agregarEquipoExterno(rival);
        }
        confirmarPartidoCompetencia(club, competencia, equipo, partido);
        return partido;
    }

    private PartidoCompetencia prepararPartidoCompetencia(Competencia competencia, Equipo equipo, EquipoExterno rival,
            LocalDate fecha, boolean clubEsLocal, String escenario, int golesClub, int golesRival) throws ClubException {
        if (competencia == null || equipo == null || rival == null || fecha == null) {
            throw new ClubException("Indica la competencia, el equipo del club, el rival y la fecha.");
        }
        InscripcionCompetencia inscripcion = competencia.getInscripcion(equipo);
        if (inscripcion == null) {
            throw new ClubException(equipo.getNombre() + " no está inscrito en " + competencia.getNombre() + ".");
        }
        int habilitados = inscripcion.getNominaHabilitada().size();
        if (!equipo.getDeporte().cumpleMinimo(habilitados)) {
            throw new ClubException("El partido no puede jugarse: " + equipo.getNombre() + " solo tiene "
                    + habilitados + " jugadores habilitados en la nómina.");
        }
        PartidoCompetencia partido = new PartidoCompetencia(aDate(fecha), equipo, rival, competencia, escenario, clubEsLocal);
        partido.registrarMarcadorClub(golesClub, golesRival);
        return partido;
    }

    private void confirmarPartidoCompetencia(Club club, Competencia competencia, Equipo equipo, PartidoCompetencia partido) {
        List<Equipo> equipos = new ArrayList<>();
        equipos.add(equipo);
        registrarParticipacion(club, partido, equipos, competencia.getInscripcion(equipo).getNominaHabilitada());
        competencia.registrarPartido(partido);
    }

    private void registrarParticipacion(Club club, Partido partido, List<Equipo> equipos, List<Socio> participantes) {
        for (Socio s : participantes) {
            partido.agregarParticipante(s);
            s.registrarPartido(partido);
        }
        for (Equipo e : equipos) {
            e.registrarPartidoJugado(partido);
        }
        club.agregarPartido(partido);
    }

    public Venta registrarMensualidad(Club club, Socio socio, LocalDate fecha) throws ClubException {
        if (socio == null || !socio.isActivo()) {
            throw new ClubException("Elige un socio activo para registrar la mensualidad.");
        }
        double impuesto = VALOR_MENSUALIDAD * IVA_MENSUALIDAD;
        Venta venta = new Venta(fecha == null ? LocalDate.now() : fecha, Venta.MENSUALIDAD, VALOR_MENSUALIDAD, 0.0,
                impuesto, 0.0, socio);
        socio.restaurarCompra(venta);
        club.agregarVenta(venta);
        return venta;
    }

    public List<Venta> consultarVentas(Club club, LocalDate desde, LocalDate hasta, String rubro) {
        List<Venta> resultado = new ArrayList<>();
        for (Venta v : club.getVentas()) {
            boolean enRango = (desde == null || !v.getFecha().isBefore(desde))
                    && (hasta == null || !v.getFecha().isAfter(hasta));
            boolean delRubro = rubro == null || rubro.isBlank() || v.esRubro(rubro);
            if (enRango && delRubro) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    public List<Reserva> consultarHistorialReservas(Club club) {
        return club.getReservas();
    }

    public List<Partido> consultarHistorialPartidos(Club club) {
        return new ArrayList<>(club.getPartidos());
    }

    public List<Partido> consultarPartidosPorDeporte(Club club, DeporteConjunto deporte) throws ClubException {
        if (deporte == null) {
            throw new ClubException("Elige el deporte del que quieres ver los marcadores.");
        }
        List<Partido> resultado = new ArrayList<>();
        for (Partido p : club.getPartidos()) {
            if (deporte.equals(p.getDeporte())) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public List<SesionesEntrenamiento> consultarHistorialEntrenamiento(Club club) {
        return new ArrayList<>(club.getSesiones());
    }

    public List<Articulo> consultarInventario(Club club) {
        TiendaDeportiva tienda = club.getTienda();
        return tienda == null ? new ArrayList<>() : tienda.getArticulosDisponibles();
    }

    public List<Articulo> consultarArticulosAgotados(Club club) {
        List<Articulo> resultado = new ArrayList<>();
        for (Articulo a : consultarInventario(club)) {
            if (a.estaAgotado()) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    public void restablecerArticulo(Articulo articulo, String ubicacion, int cantidad)
            throws ClubException, UbicacionInvalidaException, CantidadInvalidaException {
        if (articulo == null) {
            throw new ClubException("Elige el artículo que quieres restablecer.");
        }
        if (ubicacion != null && !ubicacion.isBlank() && !ubicacion.trim().equalsIgnoreCase(articulo.getUbicacion())) {
            articulo.mover(ubicacion);
        }
        articulo.abastecer(cantidad);
    }

    public void asignarTurno(Empleado empleado, Turno turno) throws ClubException {
        if (empleado == null) {
            throw new ClubException("Elige el empleado al que quieres asignar el turno.");
        }
        empleado.agregarTurno(turno);
    }

    public void gestionarCambioTurno(Empleado empleado, Turno turnoActual, boolean aprobar, List<Empleado> empleados)
            throws ClubException {
        if (empleado == null || turnoActual == null || turnoActual.getEmpleado() != empleado) {
            throw new ClubException("Ese turno no pertenece al empleado indicado.");
        }
        if (!turnoActual.estaPendiente()) {
            throw new ClubException("Ese turno no tiene una solicitud de cambio pendiente.");
        }
        if (!aprobar) {
            turnoActual.rechazarTurno();
            return;
        }
        if (empleados == null) {
            throw new ClubException("Necesitamos la lista de empleados para verificar la disponibilidad.");
        }
        int quedarian = contarEmpleadosEn(empleados, turnoActual.getDia(), turnoActual.getHora()) - 1;
        if (quedarian < min_disponibles) {
            throw new ClubException("No podemos aprobar el cambio: el " + turnoActual.getDia() + " a las "
                    + turnoActual.getHora() + " quedarían " + Math.max(quedarian, 0)
                    + " empleados y necesitamos al menos " + min_disponibles + ".");
        }
        turnoActual.aprobarTurno();
    }

    private int contarEmpleadosEn(List<Empleado> lista, DayOfWeek dia, LocalTime hora) {
        int total = 0;
        for (Empleado e : lista) {
            if (e.estaDisponibleEn(dia, hora)) {
                total++;
            }
        }
        return total;
    }

    public void gestionarSugerencia(Empleado empleado, String sugerencia, boolean aprobar) throws ClubException {
        if (empleado == null) {
            throw new ClubException("Elige el empleado que hizo la sugerencia.");
        }
        empleado.resolverSugerencia(sugerencia, aprobar);
    }

    private static Date aDate(LocalDate fecha) {
        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
