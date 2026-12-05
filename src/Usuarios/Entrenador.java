package Usuarios;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import DeporteConjunto.DeporteConjunto;
import DeporteIndividual.Instalacion;
import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Excepciones.ClubException;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaPartido;
import Partidos.Partido;

public class Entrenador extends Empleado {
	
	private final List<SesionesEntrenamiento> sesiones;

	public Entrenador(String login, String contraseña, String codigoDescuento) throws ClubException {
		super(login, contraseña, codigoDescuento);
		this.sesiones = new ArrayList<>();
		
	}
	@Override
	public String getRol() {
		return "Entrenador";
	}

	public void convocarJugador(SesionesEntrenamiento sesion, Socio jugador) throws ClubException {
		verificarSesionPropia(sesion);
		sesion.convocar(jugador);
	}

	public EstadisticaPartido registrarEstadistica(Partido p, Socio jugador, Map<String, Integer> valores)
			throws ClubException {
		if (p == null || jugador == null) {
			throw new ClubException("Necesitamos el partido y el jugador para registrar estadísticas.");
		}
		if (!p.getParticipantes().contains(jugador)) {
			throw new ClubException(jugador.getLogin() + " no participó en ese partido.");
		}
		EstadisticaPartido estadistica = p.obtenerOCrearEstadistica(jugador);
		for (Map.Entry<String, Integer> valor : valores.entrySet()) {
			estadistica.registrarValor(valor.getKey(), valor.getValue());
		}
		return estadistica;
	}

	public SesionesEntrenamiento programarSesion(LocalDate fecha, LocalTime hora, int duracion, Instalacion insta)
            throws ClubException {
        if (fecha == null || hora == null || insta == null) {
            throw new ClubException("Para programar la sesión indica fecha, hora e instalación.");
        }
        if (duracion <= 0) {
            throw new ClubException("La duración de la sesión debe ser mayor que cero.");
        }
        SesionesEntrenamiento sesion = new SesionesEntrenamiento(fecha, hora, duracion, this, insta);
        if (!sesion.disponibleIns(sesion.getInicio(), sesion.getFin())) {
            throw new ClubException("La instalación " + insta.getNombre()
                    + " ya está ocupada en ese horario. ¿Probamos con otra hora u otra instalación?");
        }
        for (SesionesEntrenamiento otra : sesiones) {
            if (otra.getInicio().isBefore(sesion.getFin()) && sesion.getInicio().isBefore(otra.getFin())) {
                throw new ClubException("Ya tienes otra sesión programada que se cruza con ese horario.");
            }
        }
        insta.bloquear(sesion.getInicio(), sesion.getFin());
        sesiones.add(sesion);
        return sesion;
    }

    public Asistencia registrarAsistencia(SesionesEntrenamiento sesion, Socio jugador, String estado)
            throws ClubException {
        verificarSesionPropia(sesion);
        return sesion.registrarAsistencia(jugador, estado);
    }

    public Asistencia registrarEvaluacion(SesionesEntrenamiento sesion, Socio jugador, int nota, String comentario)
            throws ClubException {
        verificarSesionPropia(sesion);
        Asistencia asistencia = sesion.getAsistencia(jugador);
        if (asistencia == null) {
            throw new ClubException("Primero registra la asistencia de " + nombreDe(jugador)
                    + " para poder evaluar su desempeño.");
        }
        asistencia.asignarEvaluacion(nota, comentario);
        return asistencia;
    }

    public void registrarTarjeta(Partido p, Socio jugador, String tipo) throws ClubException {
        if (p == null || jugador == null) {
            throw new ClubException("Necesitamos el partido y el jugador para registrar la tarjeta.");
        }
        if (!DeporteConjunto.FUTBOL.equalsIgnoreCase(p.getDeporte().getNombre())) {
            throw new ClubException("Las tarjetas solo se registran en partidos de fútbol.");
        }
        if (tipo == null) {
            throw new ClubException("Indica si la tarjeta es AMARILLA o ROJA.");
        }
        EstadisticaFutbol futbol = (EstadisticaFutbol) p.obtenerOCrearEstadistica(jugador);
        String t = tipo.trim().toUpperCase();
        if (t.equals("AMARILLA")) {
            futbol.registrarAmarilla();
        } else if (t.equals("ROJA")) {
            futbol.registrarRoja();
        } else {
            throw new ClubException("El tipo de tarjeta debe ser AMARILLA o ROJA.");
        }
    }

    private void verificarSesionPropia(SesionesEntrenamiento sesion) throws ClubException {
        if (sesion == null || !sesiones.contains(sesion)) {
            throw new ClubException("Esa sesión no está entre tus sesiones programadas.");
        }
    }

    private String nombreDe(Socio s) {
        return s == null ? "el jugador" : s.getLogin();
    }

    public List<SesionesEntrenamiento> getSesiones() {
        return Collections.unmodifiableList(sesiones);
    }
}
	


