package ifrs.geovana.com.inventario.controller;

import ifrs.geovana.com.inventario.model.Empresa;
import ifrs.geovana.com.inventario.model.Setor;
import ifrs.geovana.com.inventario.repository.EmpresaRepository;
import ifrs.geovana.com.inventario.repository.SetorRepository;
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

public class SetorController {

    @FXML private TextField txtNome;
    @FXML private ComboBox<Empresa> cmbEmpresa;
    @FXML private TextField txtBusca;
    @FXML private Button btnExcluir;
    @FXML private TableView<Setor> tabela;
    @FXML private TableColumn<Setor, String> colNome;
    @FXML private TableColumn<Setor, String> colEmpresa;
    @FXML private Label lblTotal;

    private final SetorRepository repository = new SetorRepository();
    private final EmpresaRepository empresaRepository = new EmpresaRepository();
    private final ObservableList<Setor> setores = FXCollections.observableArrayList();
    private final ObservableList<Empresa> empresas = FXCollections.observableArrayList();
    private FilteredList<Setor> filtrados;
    private Setor selecionado;

    @FXML
    public void initialize() {
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEmpresa.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getEmpresa().getNome()));

        cmbEmpresa.setItems(empresas);

        filtrados = new FilteredList<>(setores, s -> true);
        txtBusca.textProperty().addListener((obs, antigo, novo) -> {
            String termo = novo == null ? "" : novo.toLowerCase().trim();
            filtrados.setPredicate(s -> termo.isEmpty() || s.getNome().toLowerCase().contains(termo));
        });
        tabela.setItems(filtrados);

        btnExcluir.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        lblTotal.textProperty().bind(Bindings.size(filtrados).asString("Total de setores: %d"));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                selecionado = novo;
                txtNome.setText(novo.getNome());
                cmbEmpresa.getItems().stream()
                        .filter(e -> e.getId().equals(novo.getEmpresa().getId()))
                        .findFirst()
                        .ifPresent(cmbEmpresa::setValue);
            }
        });

        carregar();
    }

    private void carregar() {
        try {
            empresas.setAll(empresaRepository.listarTodos());
            setores.setAll(repository.listarTodos());
        } catch (RuntimeException e) {
            Alertas.erro("Erro ao carregar dados: " + e.getMessage());
        }
    }

    @FXML
    private void salvar() {
        if (Validador.vazio(txtNome.getText())) {
            Alertas.aviso("Informe o nome do setor.");
            return;
        }
        if (cmbEmpresa.getValue() == null) {
            Alertas.aviso("Selecione a empresa.");
            return;
        }
        try {
            Setor setor = selecionado != null ? selecionado : new Setor();
            setor.setNome(txtNome.getText().trim());
            setor.setEmpresa(cmbEmpresa.getValue());
            repository.salvar(setor);
            Alertas.sucesso("Setor salvo com sucesso!");
            limpar();
            carregar();
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        Setor setor = tabela.getSelectionModel().getSelectedItem();
        if (setor == null) return;
        if (!Alertas.confirmar("Excluir o setor \"" + setor.getNome() + "\"?")) return;
        try {
            repository.excluir(setor.getId());
            Alertas.sucesso("Setor excluído.");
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
        cmbEmpresa.setValue(null);
        tabela.getSelectionModel().clearSelection();
    }
}