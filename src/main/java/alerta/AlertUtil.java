package alerta;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.net.URL;
import java.util.Optional;

/**
 * Utilidades para mostrar ventanas de alerta con el estilo de la aplicación.
 *
 * @author Equipo ConsultasMedicas
 * @version 1.1
 */
public class AlertUtil {

    /**
     * Muestra una alerta de información.
     *
     * @param title   encabezado de la alerta
     * @param message texto de la alerta
     */
    public static void showInfoAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setHeaderText(title);
        alert.setContentText(message);
        addAlertCss(alert);
        alert.show();
    }

    /**
     * Muestra una alerta de error.
     *
     * @param title   encabezado de la alerta
     * @param message texto de la alerta
     */
    public static void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.setContentText(message);
        addAlertCss(alert, Alert.AlertType.ERROR);
        alert.show();
    }

    /**
     * Muestra una alerta de confirmación y espera la respuesta del usuario.
     *
     * @param title     encabezado de la alerta
     * @param message   pregunta que se le hace al usuario
     * @param onConfirm acción que se ejecuta si el usuario presiona "Aceptar"
     */
    public static void showConfirmationAlert(String title, String message, Runnable onConfirm) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText(title);
        alert.setContentText(message);
        addAlertCss(alert, Alert.AlertType.CONFIRMATION);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            onConfirm.run();
        } else {
            alert.close();
        }
    }

    /**
     * Aplica la hoja de estilos de alertas y la clase CSS según el tipo.
     *
     * @param alert alerta a estilizar
     * @param type  tipo de alerta
     */
    public static void addAlertCss(Alert alert, Alert.AlertType type) {
        URL css = AlertUtil.class.getResource("/com/ejemplo/consultasmedicas/view/css/alerts.css");
        if (css != null) alert.getDialogPane().getStylesheets().add(css.toExternalForm());

        switch (type) {
            case INFORMATION -> alert.getDialogPane().getStyleClass().add("info-alert");
            case CONFIRMATION -> alert.getDialogPane().getStyleClass().add("confirm-alert");
            case WARNING -> alert.getDialogPane().getStyleClass().add("warning-alert");
            case ERROR -> alert.getDialogPane().getStyleClass().add("error-alert");
            default -> alert.getDialogPane().getStyleClass().add("default-alert");
        }
    }

    /**
     * Aplica la hoja de estilos de alertas con el estilo por defecto.
     *
     * @param alert alerta a estilizar
     */
    public static void addAlertCss(Alert alert) {
        URL css = AlertUtil.class.getResource("/com/ejemplo/consultasmedicas/view/css/alerts.css");
        if (css != null) alert.getDialogPane().getStylesheets().add(css.toExternalForm());
        alert.getDialogPane().getStyleClass().add("default-alert");
    }
}
