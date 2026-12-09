package ifrs.geovana.com.inventario.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.util.function.Consumer;

public class Navegador {

    private static StackPane area;

    public static void registrar(StackPane areaConteudo) {
        area = areaConteudo;
    }

    public static void abrir(String arquivo) {
        abrir(arquivo, null);
    }

    public static <T> void abrir(String arquivo, Consumer<T> configurador) {
        try {
            FXMLLoader loader = new FXMLLoader(Navegador.class.getResource(
                    "/ifrs/geovana/com/inventario/view/" + arquivo));
            Node tela = loader.load();
            if (configurador != null) {
                T controller = loader.getController();
                configurador.accept(controller);
            }
            area.getChildren().setAll(tela);
        } catch (Exception e) {
            e.printStackTrace();
            Alertas.erro("Não foi possível abrir a tela \"" + arquivo + "\": " + e.getMessage());
        }
    }
}