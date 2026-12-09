package ifrs.geovana.com.inventario.controller;

import ifrs.geovana.com.inventario.util.Alertas;
import ifrs.geovana.com.inventario.util.Navegador;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PrincipalController {

    private record Item(String titulo, String arquivo) {}

    @FXML private HBox menuTopo;
    @FXML private VBox menuLateral;
    @FXML private VBox itensLateral;
    @FXML private Label lblGrupo;
    @FXML private StackPane areaConteudo;

    private final Map<String, List<Item>> menu = new LinkedHashMap<>();
    private final ToggleGroup grupoTopo = new ToggleGroup();

    @FXML
    public void initialize() {
        Navegador.registrar(areaConteudo);
        montarMenu();

        // Impede que o botão selecionado seja "desmarcado" ao clicar nele de novo
        grupoTopo.selectedToggleProperty().addListener((obs, antigo, novo) -> {
            if (novo == null && antigo != null) antigo.setSelected(true);
        });

        ToggleButton inicio = botaoTopo("Início");
        inicio.setOnAction(e -> mostrarInicio());
        menu.keySet().forEach(grupo -> {
            ToggleButton botao = botaoTopo(grupo);
            botao.setOnAction(e -> abrirGrupo(grupo));
        });

        inicio.setSelected(true);
        mostrarInicio();
    }

    private void montarMenu() {
        menu.put("Organização", List.of(
                new Item("Empresas", "empresa.fxml"),
                new Item("Setores", "setor.fxml"),
                new Item("Cargos", "cargo.fxml")));
        menu.put("Pessoas", List.of(
                new Item("Funcionários", "funcionario.fxml")));
        menu.put("Inventário", List.of(
                new Item("Equipamentos", "equipamento.fxml"),
                new Item("Alocações", "alocacao.fxml")));
        // Depois: adicionar new Item("Alocações", "alocacao.fxml") em "Inventário"
    }

    private ToggleButton botaoTopo(String texto) {
        ToggleButton botao = new ToggleButton(texto);
        botao.getStyleClass().add("botao-topo");
        botao.setToggleGroup(grupoTopo);
        menuTopo.getChildren().add(botao);
        return botao;
    }

    private void mostrarInicio() {
        menuLateral.setVisible(false);
        menuLateral.setManaged(false);
        carregarTela("dashboard.fxml");
    }

    private void abrirGrupo(String grupo) {
        lblGrupo.setText(grupo.toUpperCase());
        itensLateral.getChildren().clear();
        ToggleGroup grupoLateral = new ToggleGroup();
        grupoLateral.selectedToggleProperty().addListener((obs, antigo, novo) -> {
            if (novo == null && antigo != null) antigo.setSelected(true);
        });

        List<Item> itens = menu.get(grupo);
        for (Item item : itens) {
            ToggleButton botao = new ToggleButton(item.titulo());
            botao.getStyleClass().add("botao-lateral");
            botao.setMaxWidth(Double.MAX_VALUE);
            botao.setToggleGroup(grupoLateral);
            botao.setOnAction(e -> carregarTela(item.arquivo()));
            itensLateral.getChildren().add(botao);
        }

        menuLateral.setVisible(true);
        menuLateral.setManaged(true);

        // Abre a primeira tela do grupo automaticamente
        ((ToggleButton) itensLateral.getChildren().get(0)).setSelected(true);
        carregarTela(itens.get(0).arquivo());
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