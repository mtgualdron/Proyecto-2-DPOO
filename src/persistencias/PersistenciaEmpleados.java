package persistencias;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import Excepciones.ClubException;
import Excepciones.PersistenciaException;
import Usuarios.Empleado;
import Usuarios.EstadoSolicitud;
import Usuarios.Fisioterapeuta;
import Usuarios.RegistroMedico;
import Usuarios.Socio;
import Usuarios.Turno;
import Usuarios.Usuario;
import club.Club;

public class PersistenciaEmpleados {

    private static final String ARCHIVO_TURNOS = "turnos.txt";
    private static final String ARCHIVO_SUGERENCIAS = "sugerencias.txt";
    private static final String ARCHIVO_REGISTROS = "registros_medicos.txt";
    private static final String APROBADA = "APROBADA";
    private static final String PENDIENTE = "PENDIENTE";

    public void cargarEmpleados(Club seneca, String carpeta) throws PersistenciaException {
        cargarTurnos(seneca, carpeta);
        cargarSugerencias(seneca, carpeta);
        cargarRegistrosMedicos(seneca, carpeta);
    }

    private void cargarTurnos(Club seneca, String carpeta) throws PersistenciaException {
        for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_TURNOS)) {
            Empleado empleado = buscarEmpleado(seneca, p[0], ARCHIVO_TURNOS);
            try {
                Turno turno = new Turno(empleado, Turno.diaDesdeTexto(p[1]), LocalTime.parse(p[2]));
                empleado.agregarTurno(turno);
                EstadoSolicitud estado = EstadoSolicitud.valueOf(ArchivoTexto.columna(p, 3, "NINGUNA"));
                if (estado == EstadoSolicitud.PENDIENTE) {
                    Turno nuevo = new Turno(empleado, Turno.diaDesdeTexto(p[4]), LocalTime.parse(p[5]));
                    turno.solicitarCambio(nuevo);
                } else {
                    turno.setEstado(estado);
                }
            } catch (ClubException | IllegalArgumentException e) {
                throw new PersistenciaException(ARCHIVO_TURNOS + ": " + e.getMessage());
            }
        }
    }

    private void cargarSugerencias(Club seneca, String carpeta) throws PersistenciaException {
        for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_SUGERENCIAS)) {
            Empleado empleado = buscarEmpleado(seneca, p[0], ARCHIVO_SUGERENCIAS);
            empleado.restaurarSugerencia(p[2], APROBADA.equalsIgnoreCase(p[1]));
        }
    }

    private void cargarRegistrosMedicos(Club seneca, String carpeta) throws PersistenciaException {
        for (String[] p : ArchivoTexto.leer(carpeta, ARCHIVO_REGISTROS)) {
            Empleado empleado = buscarEmpleado(seneca, p[0], ARCHIVO_REGISTROS);
            if (!(empleado instanceof Fisioterapeuta)) {
                throw new PersistenciaException(ARCHIVO_REGISTROS + ": " + p[0] + " no es fisioterapeuta");
            }
            Socio socio = seneca.buscarSocio(p[1]);
            if (socio == null) {
                throw new PersistenciaException(ARCHIVO_REGISTROS + ": no existe el socio " + p[1]);
            }
            Fisioterapeuta fisio = (Fisioterapeuta) empleado;
            fisio.restaurarRegistro(new RegistroMedico(socio, fisio, LocalDate.parse(p[2]), "APTO".equalsIgnoreCase(p[3]), p[4]));
        }
    }

    private Empleado buscarEmpleado(Club seneca, String login, String archivo) throws PersistenciaException {
        Usuario usuario = seneca.buscarUsuario(login);
        if (!(usuario instanceof Empleado)) {
            throw new PersistenciaException(archivo + ": " + login + " no es un empleado del club");
        }
        return (Empleado) usuario;
    }

    public void guardarEmpleados(Club seneca, String carpeta) throws PersistenciaException {
        List<String> turnos = new ArrayList<>();
        List<String> sugerencias = new ArrayList<>();
        List<String> registros = new ArrayList<>();
        for (Empleado e : seneca.getEmpleados()) {
            for (Turno t : e.getTurnos()) {
                String diaNuevo = "";
                String horaNueva = "";
                if (t.estaPendiente() && t.getTurnoNuevo() != null) {
                    diaNuevo = Turno.diaEnEspanol(t.getTurnoNuevo().getDia());
                    horaNueva = t.getTurnoNuevo().getHora().toString();
                }
                turnos.add(ArchivoTexto.unir(e.getLogin(), Turno.diaEnEspanol(t.getDia()), t.getHora(),
                        t.getEstado() == null ? EstadoSolicitud.NINGUNA : t.getEstado(), diaNuevo, horaNueva));
            }
            for (String s : e.getSugerenciasPendientes()) {
                sugerencias.add(ArchivoTexto.unir(e.getLogin(), PENDIENTE, s));
            }
            for (String s : e.getSugerenciasAprobadas()) {
                sugerencias.add(ArchivoTexto.unir(e.getLogin(), APROBADA, s));
            }
            if (e instanceof Fisioterapeuta) {
                for (RegistroMedico r : ((Fisioterapeuta) e).getRegistros()) {
                    registros.add(ArchivoTexto.unir(e.getLogin(), r.getSocio().getLogin(), r.getFecha(),
                            r.isApto() ? "APTO" : "NO_APTO", r.getDescripcion()));
                }
            }
        }
        ArchivoTexto.escribir(carpeta, ARCHIVO_TURNOS,
                "# loginEmpleado;dia(LUNES..DOMINGO);hora(HH:mm);estado(NINGUNA/PENDIENTE/APROBADO/RECHAZADO);diaNuevo;horaNueva", turnos);
        ArchivoTexto.escribir(carpeta, ARCHIVO_SUGERENCIAS, "# loginEmpleado;estado(PENDIENTE/APROBADA);descripcion", sugerencias);
        ArchivoTexto.escribir(carpeta, ARCHIVO_REGISTROS, "# loginFisioterapeuta;loginSocio;fecha;APTO/NO_APTO;descripcion", registros);
    }
}
