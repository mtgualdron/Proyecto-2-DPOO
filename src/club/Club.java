package club;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Competencias.Competencia;
import DeporteConjunto.Categoria;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.Instalacion;
import DeporteIndividual.PartidoPractica;
import DeporteIndividual.Reserva;
import Entrenamiento.SesionesEntrenamiento;
import Excepciones.ClubException;
import Partidos.Partido;
import TiendaCafeteria.Articulo;
import TiendaCafeteria.Bebida;
import TiendaCafeteria.Cafeteria;
import TiendaCafeteria.Snack;
import TiendaCafeteria.TiendaDeportiva;
import TiendaCafeteria.Venta;
import Usuarios.Administrador;
import Usuarios.Empleado;
import Usuarios.Entrenador;
import Usuarios.Fisioterapeuta;
import Usuarios.RegistroMedico;
import Usuarios.Socio;
import Usuarios.Turno;
import Usuarios.Usuario;

public class Club {

    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final Map<String, DeporteConjunto> deportes = new LinkedHashMap<>();
    private final Map<String, Categoria> categorias = new LinkedHashMap<>();
    private final Map<String, Equipo> equipos = new LinkedHashMap<>();
    private final Map<String, Competencia> competencias = new LinkedHashMap<>();
    private final Map<String, DisciplinaIndividual> disciplinas = new LinkedHashMap<>();
    private final Map<String, Instalacion> instalaciones = new LinkedHashMap<>();

    private final List<Partido> partidos = new ArrayList<>();
    private final List<PartidoPractica> practicas = new ArrayList<>();
    private final List<SesionesEntrenamiento> sesiones = new ArrayList<>();
    private final List<Venta> ventas = new ArrayList<>();

    private TiendaDeportiva tienda;
    private Cafeteria cafeteria;

    public Club() {
    }

    public void agregarUsuario(Usuario u) {
        agregarSinRepetir(usuarios, u.getLogin(), u, "usuario");
    }

    public Usuario buscarUsuario(String login) {
        return usuarios.get(login);
    }

    public boolean existeLogin(String login) {
        if (login == null) {
            return false;
        }
        for (String existente : usuarios.keySet()) {
            if (existente.equalsIgnoreCase(login.trim())) {
                return true;
            }
        }
        return false;
    }

    public Usuario autenticar(String login, String contrasena) {
        Usuario u = usuarios.get(login);
        if (u == null || !u.verificar(login, contrasena)) {
            return null;
        }
        if (u instanceof Socio && !((Socio) u).isActivo()) {
            return null;
        }
        return u;
    }

    public Collection<Usuario> getUsuarios() {
        return Collections.unmodifiableCollection(usuarios.values());
    }

    public Socio buscarSocio(String login) {
        Usuario u = usuarios.get(login);
        return (u instanceof Socio) ? (Socio) u : null;
    }

    public List<Socio> getSocios() {
        return filtrarUsuarios(Socio.class);
    }

    public List<Socio> getSociosActivos() {
        List<Socio> activos = new ArrayList<>();
        for (Socio s : getSocios()) {
            if (s.isActivo()) {
                activos.add(s);
            }
        }
        return activos;
    }

    public List<Empleado> getEmpleados() {
        return filtrarUsuarios(Empleado.class);
    }

    public List<Entrenador> getEntrenadores() {
        return filtrarUsuarios(Entrenador.class);
    }

    public List<Fisioterapeuta> getFisioterapeutas() {
        return filtrarUsuarios(Fisioterapeuta.class);
    }

    public List<Administrador> getAdministradores() {
        return filtrarUsuarios(Administrador.class);
    }

    public Empleado buscarEmpleadoPorCodigo(String codigo) {
        for (Empleado e : getEmpleados()) {
            if (e.esCodigoEmpleado(codigo)) {
                return e;
            }
        }
        return null;
    }

    public List<Turno> getSolicitudesTurnoPendientes() {
        List<Turno> pendientes = new ArrayList<>();
        for (Empleado e : getEmpleados()) {
            pendientes.addAll(e.getSolicitudesPendientes());
        }
        return pendientes;
    }

    public List<RegistroMedico> getRegistrosMedicos() {
        List<RegistroMedico> registros = new ArrayList<>();
        for (Fisioterapeuta f : getFisioterapeutas()) {
            registros.addAll(f.getRegistros());
        }
        registros.sort(Comparator.comparing(RegistroMedico::getFecha).reversed());
        return registros;
    }

    public void agregarDeporte(DeporteConjunto d) {
        agregarSinRepetir(deportes, d.getNombre(), d, "deporte");
    }

    public DeporteConjunto buscarDeporte(String nombre) {
        return deportes.get(nombre);
    }

    public Collection<DeporteConjunto> getDeportes() {
        return Collections.unmodifiableCollection(deportes.values());
    }

    public void agregarCategoria(Categoria c) {
        agregarSinRepetir(categorias, c.getNombre(), c, "categoría");
    }

    public Categoria buscarCategoria(String nombre) {
        return categorias.get(nombre);
    }

    public Collection<Categoria> getCategorias() {
        return Collections.unmodifiableCollection(categorias.values());
    }

    public void agregarEquipo(Equipo e) {
        agregarSinRepetir(equipos, e.getNombre(), e, "equipo");
    }

    public Equipo buscarEquipo(String nombre) {
        return equipos.get(nombre);
    }

    public Collection<Equipo> getEquipos() {
        return Collections.unmodifiableCollection(equipos.values());
    }

    public List<Equipo> getEquiposActivos() {
        List<Equipo> activos = new ArrayList<>();
        for (Equipo e : equipos.values()) {
            if (e.isActivo()) {
                activos.add(e);
            }
        }
        return activos;
    }

    public void agregarCompetencia(Competencia c) {
        agregarSinRepetir(competencias, c.getNombre(), c, "competencia");
    }

    public Competencia buscarCompetencia(String nombre) {
        return competencias.get(nombre);
    }

    public Collection<Competencia> getCompetencias() {
        return Collections.unmodifiableCollection(competencias.values());
    }

    public void agregarDisciplina(DisciplinaIndividual d) {
        agregarSinRepetir(disciplinas, d.getNombre(), d, "disciplina");
    }

    public DisciplinaIndividual buscarDisciplina(String nombre) {
        return disciplinas.get(nombre);
    }

    public Collection<DisciplinaIndividual> getDisciplinas() {
        return Collections.unmodifiableCollection(disciplinas.values());
    }

    public void agregarInstalacion(Instalacion i) {
        agregarSinRepetir(instalaciones, i.getNombre(), i, "instalación");
    }

    public Instalacion buscarInstalacion(String nombre) {
        return instalaciones.get(nombre);
    }

    public Collection<Instalacion> getInstalaciones() {
        return Collections.unmodifiableCollection(instalaciones.values());
    }

    public List<Reserva> getReservas() {
        List<Reserva> todas = new ArrayList<>();
        for (Instalacion i : instalaciones.values()) {
            todas.addAll(i.getReservas());
        }
        todas.sort(Comparator.comparing(Reserva::getInicio));
        return todas;
    }

    public void agregarPartido(Partido p) {
        partidos.add(p);
    }

    public List<Partido> getPartidos() {
        return Collections.unmodifiableList(partidos);
    }

    public List<Partido> getPartidosDe(Equipo equipo) {
        List<Partido> resultado = new ArrayList<>();
        for (Partido p : partidos) {
            if (p.participa(equipo)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public void agregarPractica(PartidoPractica p) {
        if (p != null && !practicas.contains(p)) {
            practicas.add(p);
        }
    }

    public List<PartidoPractica> getPracticas() {
        return Collections.unmodifiableList(practicas);
    }

    public List<PartidoPractica> getPracticasDe(Socio socio) {
        List<PartidoPractica> resultado = new ArrayList<>();
        for (PartidoPractica p : practicas) {
            if (p.participa(socio)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public void agregarSesion(SesionesEntrenamiento s) {
        sesiones.add(s);
    }

    public List<SesionesEntrenamiento> getSesiones() {
        return Collections.unmodifiableList(sesiones);
    }

    public void agregarVenta(Venta v) {
        ventas.add(v);
    }

    public List<Venta> getVentas() {
        return Collections.unmodifiableList(ventas);
    }

    public Venta venderEnTienda(Usuario comprador, Map<Articulo, Integer> articulos, String codigo, int puntos) {
        if (tienda == null) {
            throw new ClubException("La tienda del club no está disponible.");
        }
        Venta venta = tienda.vender(comprador, articulos, codigo, puntos, getEmpleados());
        ventas.add(venta);
        return venta;
    }

    public Venta venderEnCafeteria(Usuario comprador, List<Bebida> bebidas, List<Snack> snacks, double propina) {
        if (cafeteria == null) {
            throw new ClubException("La cafetería del club no está disponible.");
        }
        Venta venta = cafeteria.vender(comprador, bebidas, snacks, propina);
        ventas.add(venta);
        return venta;
    }

    public TiendaDeportiva getTienda() {
        return tienda;
    }

    public void setTienda(TiendaDeportiva tienda) {
        this.tienda = tienda;
    }

    public Cafeteria getCafeteria() {
        return cafeteria;
    }

    public void setCafeteria(Cafeteria cafeteria) {
        this.cafeteria = cafeteria;
    }

    private <T> void agregarSinRepetir(Map<String, T> mapa, String id, T objeto, String tipo) {
        if (mapa.containsKey(id)) {
            throw new IllegalArgumentException("Ya existe un(a) " + tipo + " con identificador: " + id);
        }
        mapa.put(id, objeto);
    }

    private <T> List<T> filtrarUsuarios(Class<T> tipo) {
        List<T> resultado = new ArrayList<>();
        for (Usuario u : usuarios.values()) {
            if (tipo.isInstance(u)) {
                resultado.add(tipo.cast(u));
            }
        }
        return resultado;
    }
}
