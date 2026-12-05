package interfaz.entrenador;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JTable;

import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Usuarios.Entrenador;
import interfaz.componentes.Estilo;
import interfaz.componentes.TablaObjetos;

final class ApoyoEntrenador {

    private ApoyoEntrenador() {
    }

    static <T> void seleccionar(TablaObjetos<T> tabla, T valor) {
        if (valor == null) {
            return;
        }
        int indice = tabla.getDatos().indexOf(valor);
        if (indice < 0) {
            return;
        }
        JTable t = tabla.getTabla();
        int vista = t.convertRowIndexToView(indice);
        if (vista >= 0) {
            t.setRowSelectionInterval(vista, vista);
            t.scrollRectToVisible(t.getCellRect(vista, 0, true));
        }
    }

    static List<SesionesEntrenamiento> sesionesRecientesPrimero(Entrenador entrenador) {
        List<SesionesEntrenamiento> sesiones = new ArrayList<>(entrenador.getSesiones());
        sesiones.sort(Comparator.comparing(SesionesEntrenamiento::getInicio).reversed());
        return sesiones;
    }

    static List<SesionesEntrenamiento> proximas(Entrenador entrenador) {
        LocalDateTime ahora = LocalDateTime.now();
        List<SesionesEntrenamiento> proximas = new ArrayList<>();
        for (SesionesEntrenamiento s : entrenador.getSesiones()) {
            if (s.getInicio().isAfter(ahora)) {
                proximas.add(s);
            }
        }
        proximas.sort(Comparator.comparing(SesionesEntrenamiento::getInicio));
        return proximas;
    }

    static String momento(SesionesEntrenamiento s) {
        return s.getInicio().isAfter(LocalDateTime.now()) ? "Próxima" : "Realizada";
    }

    static String estadoAsistencia(Asistencia a) {
        if (a == null) {
            return "Sin registrar";
        }
        return Asistencia.asistio.equals(a.getEstado()) ? "Asistió" : "Faltó";
    }

    static String duracion(int minutos) {
        return minutos + " min";
    }

    static String fechaSesion(SesionesEntrenamiento s) {
        return Estilo.fecha(s.getFecha());
    }
}
