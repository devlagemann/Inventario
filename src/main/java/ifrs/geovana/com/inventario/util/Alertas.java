package ifrs.geovana.com.inventario.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class Alertas {

    public static void sucesso(String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, "Sucesso", mensagem);
    }

    public static void erro(String mensagem) {
        mostrar(Alert.AlertType.ERROR, "Erro", mensagem);
    }

    public static void aviso(String mensagem) {
        mostrar(Alert.AlertType.WARNING, "Atenção", mensagem);
    }

    public static boolean confirmar(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirmação");
        alert.setHeaderText(null);
        aplicarTema(alert);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo, mensagem);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        aplicarTema(alert);
        alert.showAndWait();
    }

    private static void aplicarTema(Alert alert) {
        alert.getDialogPane().getStylesheets().add(
                Alertas.class.getResource("/ifrs/geovana/com/inventario/css/estilo.css").toExternalForm());
    }
}