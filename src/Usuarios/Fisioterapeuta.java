package Usuarios;

import Excepciones.ClubException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Fisioterapeuta extends Empleado {

    private final List<RegistroMedico> registros;

    public Fisioterapeuta(String login, String contraseña, String codigoDescuento) throws ClubException {
        super(login, contraseña, codigoDescuento);
        this.registros = new ArrayList<>();
    }

    @Override
    public String getRol() {
        return "Fisioterapeuta";
    }

    public RegistroMedico registrarEvaluacionFisica(Socio j, String descripcion, boolean apto) {
        return registrarEvaluacionFisica(j, descripcion, apto, LocalDate.now());
    }

    public RegistroMedico registrarEvaluacionFisica(Socio j, String descripcion, boolean apto, LocalDate fecha) {
        RegistroMedico registro = new RegistroMedico(j, this, fecha, apto, descripcion);
        j.setFisicoApto(apto);
        registros.add(registro);
        return registro;
    }

    public void restaurarRegistro(RegistroMedico registro) {
        if (registro != null && !registros.contains(registro)) {
            registros.add(registro);
        }
    }

    public List<RegistroMedico> consultarHistorialMedico(Socio s) throws ClubException {
        if (s == null) {
            throw new ClubException("Indica el jugador del que quieres ver el historial médico.");
        }
        List<RegistroMedico> historial = new ArrayList<>();
        for (RegistroMedico r : registros) {
            if (r.getSocio() == s) {
                historial.add(r);
            }
        }
        return historial;
    }

    public List<RegistroMedico> getRegistros() {
        return Collections.unmodifiableList(registros);
    }
}
