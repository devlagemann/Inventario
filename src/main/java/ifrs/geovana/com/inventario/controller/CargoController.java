package ifrs.geovana.com.inventario.controller;

import ifrs.geovana.com.inventario.model.Cargo;
import ifrs.geovana.com.inventario.repository.CargoRepository;
import ifrs.geovana.com.inventario.util.Alertas;
import ifrs.geovana.com.inventario.util.TabelaUtil;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class CargoController {

    @FXML private TextField txtNome;
    @FXML private TextField txtDescricao;
    @FXML private TextField txtBusca;
    @FXML private Button btnSalvar;
    @FXML private Button btnExcluir;
    @FXML private TableView<Cargo> tabela;
    @FXML private TableColumn<Cargo, String> colNome;
    @FXML private TableColumn<Cargo, String> colDescricao;
    @FXML private Label lblTotal;

    private final CargoRepository repository = new CargoRepository();
    private final ObservableList<Cargo> cargos = FXCollections.observableArrayList();
    private FilteredList<Cargo> cargosFiltrados;
    private Cargo selecionado;

    @FXML
    public void initialize() {

        TabelaUtil.estilizar(tabela);
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));

        // Lambda + Stream/Predicate: pesquisa por nome (ignora maiúsculas)
        cargosFiltrados = new FilteredList<>(cargos, c -> true);
        txtBusca.textProperty().addListener((obs, antigo, novo) ->
                cargosFiltrados.setPredicate(c ->
                        novo == null || novo.isBlank()
                                || c.getNome().toLowerCase().contains(novo.toLowerCase().trim())));
        tabela.setItems(cargosFiltrados);

        // Binding: botão Excluir só habilita com um cargo selecionado
        btnExcluir.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());

        // Binding: total de registros exibidos
        lblTotal.textProperty().bind(Bindings.size(cargosFiltrados).asString("Total de cargos: %d"));

        // Listener: ao selecionar uma linha, preenche o formulário
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                selecionado = novo;
                txtNome.setText(novo.getNome());
                txtDescricao.setText(novo.getDescricao());
            }
        });

        carregar();
    }

    private void carregar() {
        try {
            cargos.setAll(repository.listarTodos());
        } catch (RuntimeException e) {
            Alertas.erro("Erro ao carregar cargos: " + e.getMessage());
        }
    }

    @FXML
    private void salvar() {
        String nome = txtNome.getText() == null ? "" : txtNome.getText().trim();
        if (nome.isEmpty()) {
            Alertas.aviso("Informe o nome do cargo.");
            return;
        }
        boolean duplicado = cargos.stream().anyMatch(c ->
                c.getNome().equalsIgnoreCase(nome)
                        && (selecionado == null || !c.getId().equals(selecionado.getId())));
        if (duplicado) {
            Alertas.aviso("Já existe um cargo com esse nome.");
            return;
        }
        try {
            Cargo cargo = selecionado != null ? selecionado : new Cargo();
            cargo.setNome(nome);
            cargo.setDescricao(txtDescricao.getText());
            repository.salvar(cargo);
            Alertas.sucesso("Cargo salvo com sucesso!");
            limpar();
            carregar();
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        Cargo cargo = tabela.getSelectionModel().getSelectedItem();
        if (cargo == null) return;
        if (!Alertas.confirmar("Excluir o cargo \"" + cargo.getNome() + "\"?")) return;
        try {
            repository.excluir(cargo.getId());
            Alertas.sucesso("Cargo excluído.");
            limpar();
            carregar();
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void limpar() {
        selecionado = null;
        txtNome.clear();
        txtDescricao.clear();
        tabela.getSelectionModel().clearSelection();
    }
}