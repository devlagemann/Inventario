package ifrs.geovana.com.inventario;

import ifrs.geovana.com.inventario.persistencia.JPAUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ifrs/geovana/com/inventario/view/principal.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(
                getClass().getResource("/ifrs/geovana/com/inventario/css/estilo.css").toExternalForm());
        stage.setTitle("Inventário de Equipamentos");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        JPAUtil.fechar();
    }
}