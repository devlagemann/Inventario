package ifrs.geovana.com.inventario.controller;

import ifrs.geovana.com.inventario.model.Equipamento;
import ifrs.geovana.com.inventario.model.StatusEquipamento;
import ifrs.geovana.com.inventario.model.TipoEquipamento;
import ifrs.geovana.com.inventario.repository.EquipamentoRepository;
import ifrs.geovana.com.inventario.util.Alertas;
import ifrs.geovana.com.inventario.util.Validador;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class EquipamentoController {

    @FXML private ComboBox<TipoEquipamento> cmbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtPatrimonio;
    @FXML private ComboBox<StatusEquipamento> cmbStatus;
    @FXML private TextField txtBusca;
    @FXML private ComboBox<TipoEquipamento> cmbFiltroTipo;
    @FXML private ComboBox<StatusEquipamento> cmbFiltroStatus;
    @FXML private Button btnExcluir;
    @FXML private TableView<Equipamento> tabela;
    @FXML private TableColumn<Equipamento, String> colTipo;
    @FXML private TableColumn<Equipamento, String> colMarca;
    @FXML private TableColumn<Equipamento, String> colModelo;
    @FXML private TableColumn<Equipamento, String> colPatrimonio;
    @FXML private TableColumn<Equipamento, String> colStatus;
    @FXML private Label lblTotal;

    private final EquipamentoRepository repository = new EquipamentoRepository();
    private final ObservableList<Equipamento> equipamentos = FXCollections.observableArrayList();
    private FilteredList<Equipamento> filtrados;
    private Equipamento selecionado;

    @FXML
    public void initialize() {

        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().toString()));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colPatrimonio.setCellValueFactory(new PropertyValueFactory<>("patrimonio"));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().toString()));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String texto, boolean vazio) {
                super.updateItem(texto, vazio);
                Equipamento eq = getTableRow() == null ? null : getTableRow().getItem();
                if (vazio || texto == null || eq == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                String classe = switch (eq.getStatus()) {
                    case DISPONIVEL -> "badge-verde";
                    case EM_USO -> "badge-azul";
                    case MANUTENCAO -> "badge-amarelo";
                    case BAIXADO -> "badge-vermelho";
                };
                Label badge = new Label(texto);
                badge.getStyleClass().addAll("badge", classe);
                setGraphic(badge);
                setText(null);
            }
        });

        cmbTipo.setItems(FXCollections.observableArrayList(TipoEquipamento.values()));
        cmbStatus.setItems(FXCollections.observableArrayList(StatusEquipamento.values()));
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(TipoEquipamento.values()));
        cmbFiltroStatus.setItems(FXCollections.observableArrayList(StatusEquipamento.values()));
        cmbStatus.setValue(StatusEquipamento.DISPONIVEL);

        filtrados = new FilteredList<>(equipamentos, e -> true);
        txtBusca.textProperty().addListener((obs, a, n) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, a, n) -> aplicarFiltros());
        cmbFiltroStatus.valueProperty().addListener((obs, a, n) -> aplicarFiltros());
        tabela.setItems(filtrados);

        btnExcluir.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        lblTotal.textProperty().bind(Bindings.size(filtrados).asString("Total de equipamentos: %d"));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                selecionado = novo;
                cmbTipo.setValue(novo.getTipo());
                txtMarca.setText(novo.getMarca());
                txtModelo.setText(novo.getModelo());
                txtPatrimonio.setText(novo.getPatrimonio());
                cmbStatus.setValue(novo.getStatus());
            }
        });

        carregar();
    }

    // Lambda com Predicate: combina pesquisa de texto, tipo e status
    private void aplicarFiltros() {
        String termo = txtBusca.getText() == null ? "" : txtBusca.getText().toLowerCase().trim();
        TipoEquipamento tipo = cmbFiltroTipo.getValue();
        StatusEquipamento status = cmbFiltroStatus.getValue();
        filtrados.setPredicate(e ->
                (termo.isEmpty()
                        || e.getMarca().toLowerCase().contains(termo)
                        || e.getModelo().toLowerCase().contains(termo)
                        || e.getPatrimonio().toLowerCase().contains(termo))
                        && (tipo == null || e.getTipo() == tipo)
                        && (status == null || e.getStatus() == status));
    }

    @FXML
    private void limparFiltros() {
        txtBusca.clear();
        cmbFiltroTipo.setValue(null);
        cmbFiltroStatus.setValue(null);
    }

    private void carregar() {
        try {
            equipamentos.setAll(repository.listarTodos());
        } catch (RuntimeException e) {
            Alertas.erro("Erro ao carregar equipamentos: " + e.getMessage());
        }
    }

    @FXML
    private void salvar() {
        if (cmbTipo.getValue() == null) {
            Alertas.aviso("Selecione o tipo do equipamento.");
            return;
        }
        if (Validador.vazio(txtMarca.getText()) || Validador.vazio(txtModelo.getText())) {
            Alertas.aviso("Informe a marca e o modelo.");
            return;
        }
        if (Validador.vazio(txtPatrimonio.getText())) {
            Alertas.aviso("Informe o número do patrimônio.");
            return;
        }
        String patrimonio = txtPatrimonio.getText().trim();
        boolean duplicado = equipamentos.stream().anyMatch(e ->
                e.getPatrimonio().equalsIgnoreCase(patrimonio)
                        && (selecionado == null || !e.getId().equals(selecionado.getId())));
        if (duplicado) {
            Alertas.aviso("Já existe um equipamento com esse patrimônio.");
            return;
        }
        try {
            Equipamento eq = selecionado != null ? selecionado : new Equipamento();
            eq.setTipo(cmbTipo.getValue());
            eq.setMarca(txtMarca.getText().trim());
            eq.setModelo(txtModelo.getText().trim());
            eq.setPatrimonio(patrimonio);
            eq.setStatus(cmbStatus.getValue() == null ? StatusEquipamento.DISPONIVEL : cmbStatus.getValue());
            repository.salvar(eq);
            Alertas.sucesso("Equipamento salvo com sucesso!");
            limpar();
            carregar();
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        Equipamento eq = tabela.getSelectionModel().getSelectedItem();
        if (eq == null) return;
        if (!Alertas.confirmar("Excluir o equipamento \"" + eq.getPatrimonio() + "\"?")) return;
        try {
            repository.excluir(eq.getId());
            Alertas.sucesso("Equipamento excluído.");
            limpar();
            carregar();
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void limpar() {
        selecionado = null;
        cmbTipo.setValue(null);
        txtMarca.clear();
        txtModelo.clear();
        txtPatrimonio.clear();
        cmbStatus.setValue(StatusEquipamento.DISPONIVEL);
        tabela.getSelectionModel().clearSelection();
    }
}