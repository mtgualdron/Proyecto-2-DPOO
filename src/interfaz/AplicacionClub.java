package interfaz;

import java.awt.Font;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

import Excepciones.PersistenciaException;
import club.Club;
import interfaz.componentes.Dialogos;
import interfaz.componentes.Estilo;
import persistencias.PersistenciaClub;

public final class AplicacionClub {

    private AplicacionClub() {
    }

    public static void main(String[] args) {
        String carpeta = args.length > 0 ? args[0] : PersistenciaClub.CARPETA_DATOS;
        SwingUtilities.invokeLater(() -> iniciar(carpeta));
    }

    private static void iniciar(String carpeta) {
        configurarApariencia();
        PersistenciaClub persistencia = new PersistenciaClub(carpeta);
        Club club;
        try {
            club = persistencia.cargarClub();
        } catch (PersistenciaException e) {
            Dialogos.error(null, "No se pudieron cargar los datos desde /" + carpeta + ".\n" + e.getMessage());
            System.exit(1);
            return;
        }
        ContextoAplicacion ctx = new ContextoAplicacion(club, persistencia);
        new VentanaLogin(ctx).setVisible(true);
    }

    private static void configurarApariencia() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            System.err.println("Se usará la apariencia por defecto: " + e.getMessage());
        }
        FontUIResource fuente = new FontUIResource(Estilo.fuente(Font.PLAIN, 13));
        for (String clave : new String[]{"Label.font", "Button.font", "ComboBox.font", "TextField.font",
                "PasswordField.font", "TextArea.font", "Table.font", "TableHeader.font", "List.font",
                "CheckBox.font", "RadioButton.font", "Spinner.font", "TabbedPane.font", "OptionPane.messageFont",
                "OptionPane.buttonFont", "ToolTip.font"}) {
            UIManager.put(clave, fuente);
        }
        UIManager.put("ToolTip.background", Estilo.PRIMARIO_OSCURO);
        UIManager.put("ToolTip.foreground", java.awt.Color.WHITE);
    }
}
