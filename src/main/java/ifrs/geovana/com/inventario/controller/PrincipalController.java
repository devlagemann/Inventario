package ifrs.geovana.com.inventario.controller;

import ifrs.geovana.com.inventario.util.Alertas;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

public class PrincipalController {

    @FXML
    private StackPane areaConteudo;

    @FXML
    private void abrirCargos() {
        carregarTela("cargo.fxml");
    }

    private void carregarTela(String arquivo) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ifrs/geovana/com/inventario/view/" + arquivo));
            Node tela = loader.load();
            areaConteudo.getChildren().setAll(tela);
        } catch (Exception e) {
            Alertas.erro("Não foi possível abrir a tela: " + e.getMessage());
        }
    }
}