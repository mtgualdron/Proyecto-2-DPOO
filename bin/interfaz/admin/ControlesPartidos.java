package interfaz.admin;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JPanel;

import Competencias.Competencia;
import interfaz.componentes.Estilo;
import interfaz.componentes.Opcion;
import interfaz.componentes.SelectorFecha;
import interfaz.graficas.PanelGrafica;
import reportes.FiltroPartidos;
import reportes.TipoCompetencia;

class ControlesPartidos {

    private final JComboBox<TipoCompetencia> tipo;
    private final JComboBox<Opcion<Competencia>> competencia;
    private final SelectorFecha desde;
    private final SelectorFecha hasta;

    ControlesPartidos(LocalDate inicio, LocalDate fin) {
        this.tipo = new JComboBox<>(TipoCompetencia.values());
        this.tipo.setFont(Estilo.NORMAL);
        this.competencia = new JComboBox<>();
        this.competencia.setFont(Estilo.NORMAL);
        this.competencia.setEnabled(false);
        this.desde = new SelectorFecha(inicio);
        this.hasta = new SelectorFecha(fin);
    }

    void agregarTipo(PanelGrafica panel, List<JPanel> grupo) {
        grupo.add(panel.agregarFiltro("Tipo:", tipo));
        grupo.add(panel.agregarFiltro("Competencia:", competencia));
    }

    void agregarFechas(PanelGrafica panel) {
        agregarFechas(panel, new java.util.ArrayList<>());
    }

    void agregarFechas(PanelGrafica panel, List<JPanel> grupo) {
        grupo.add(panel.agregarFiltro("Desde:", desde));
        grupo.add(panel.agregarFiltro("Hasta:", hasta));
    }

    void alCambiar(Runnable accion) {
        tipo.addActionListener(e -> {
            competencia.setEnabled(tipo.getSelectedItem() == TipoCompetencia.COMPETENCIAS);
            accion.run();
        });
        competencia.addActionListener(e -> accion.run());
        desde.addChangeListener(e -> accion.run());
        hasta.addChangeListener(e -> accion.run());
    }

    void recargar(Collection<Competencia> competencias) {
        Estilo.recargarCombo(competencia, Opcion.lista("Todas las competencias", competencias));
        if (competencia.getSelectedIndex() < 0 && competencia.getItemCount() > 0) {
            competencia.setSelectedIndex(0);
        }
    }

    LocalDate getDesde() {
        return desde.getFecha();
    }

    LocalDate getHasta() {
        return hasta.getFecha();
    }

    FiltroPartidos filtro() {
        TipoCompetencia t = (TipoCompetencia) tipo.getSelectedItem();
        FiltroPartidos f = new FiltroPartidos().conTipo(t).entre(getDesde(), getHasta());
        if (t == TipoCompetencia.COMPETENCIAS) {
            f.conCompetencia(Opcion.valorDe(competencia));
        }
        return f;
    }

    String descripcion() {
        TipoCompetencia t = (TipoCompetencia) tipo.getSelectedItem();
        String texto = String.valueOf(t);
        Competencia c = Opcion.valorDe(competencia);
        if (t == TipoCompetencia.COMPETENCIAS && c != null) {
            texto = c.getNombre();
        }
        return texto + " · " + Estilo.fecha(getDesde()) + " a " + Estilo.fecha(getHasta());
    }
}
