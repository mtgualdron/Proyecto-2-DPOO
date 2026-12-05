package interfaz.componentes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

public class SelectorFecha extends JSpinner {

    private final boolean conHora;

    public SelectorFecha(LocalDate inicial) {
        this(inicial == null ? LocalDateTime.now() : inicial.atStartOfDay(), false);
    }

    private SelectorFecha(LocalDateTime inicial, boolean conHora) {
        super(new SpinnerDateModel(aDate(inicial), null, null, conHora ? Calendar.MINUTE : Calendar.DAY_OF_MONTH));
        this.conHora = conHora;
        setEditor(new JSpinner.DateEditor(this, conHora ? "yyyy-MM-dd HH:mm" : "yyyy-MM-dd"));
        setFont(Estilo.NORMAL);
    }

    public static SelectorFecha conHora(LocalDateTime inicial) {
        return new SelectorFecha(inicial == null ? LocalDateTime.now() : inicial, true);
    }

    public static JSpinner selectorHora(LocalTime inicial) {
        LocalTime hora = inicial == null ? LocalTime.of(8, 0) : inicial;
        JSpinner spinner = new JSpinner(new SpinnerDateModel(aDate(LocalDate.now().atTime(hora)), null, null, Calendar.MINUTE));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "HH:mm"));
        spinner.setFont(Estilo.NORMAL);
        return spinner;
    }

    public static void fijarHora(JSpinner spinner, LocalTime hora) {
        spinner.setValue(aDate(LocalDate.now().atTime(hora)));
    }

    public static LocalTime horaDe(JSpinner spinner) {
        return aLocalDateTime((Date) spinner.getValue()).toLocalTime().withSecond(0).withNano(0);
    }

    public LocalDate getFecha() {
        return aLocalDateTime((Date) getValue()).toLocalDate();
    }

    public LocalDateTime getFechaHora() {
        LocalDateTime valor = aLocalDateTime((Date) getValue()).withSecond(0).withNano(0);
        return conHora ? valor : valor.toLocalDate().atStartOfDay();
    }

    public void setFecha(LocalDate fecha) {
        setValue(aDate(fecha.atStartOfDay()));
    }

    public void setFechaHora(LocalDateTime fecha) {
        setValue(aDate(fecha));
    }

    private static Date aDate(LocalDateTime fecha) {
        return Date.from(fecha.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDateTime aLocalDateTime(Date fecha) {
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
