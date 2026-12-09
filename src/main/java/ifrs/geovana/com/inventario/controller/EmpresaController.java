package ifrs.geovana.com.inventario.controller;

import ifrs.geovana.com.inventario.model.Empresa;
import ifrs.geovana.com.inventario.repository.EmpresaRepository;
import ifrs.geovana.com.inventario.util.Alertas;
import ifrs.geovana.com.inventario.util.Validador;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class EmpresaController {

    @FXML private TextField txtNome;
    @FXML private TextField txtCnpj;
    @FXML private TextField txtBusca;
    @FXML private Button btnExcluir;
    @FXML private TableView<Empresa> tabela;
    @FXML private TableColumn<Empresa, String> colNome;
    @FXML private TableColumn<Empresa, String> colCnpj;
    @FXML private Label lblTotal;

    private final EmpresaRepository repository = new EmpresaRepository();
    private final ObservableList<Empresa> empresas = FXCollections.observableArrayList();
    private FilteredList<Empresa> filtradas;
    private Empresa selecionada;

    @FXML
    public void initialize() {
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCnpj.setCellValueFactory(new PropertyValueFactory<>("cnpj"));

        filtradas = new FilteredList<>(empresas, e -> true);
        txtBusca.textProperty().addListener((obs, antigo, novo) -> {
            String termo = novo == null ? "" : novo.toLowerCase().trim();
            filtradas.setPredicate(e -> termo.isEmpty()
                    || e.getNome().toLowerCase().contains(termo)
                    || e.getCnpj().contains(termo));
        });
        tabela.setItems(filtradas);

        btnExcluir.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        lblTotal.textProperty().bind(Bindings.size(filtradas).asString("Total de empresas: %d"));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                selecionada = novo;
                txtNome.setText(novo.getNome());
                txtCnpj.setText(novo.getCnpj());
            }
        });

        carregar();
    }

    private void carregar() {
        try {
            empresas.setAll(repository.listarTodos());
        } catch (RuntimeException e) {
            Alertas.erro("Erro ao carregar empresas: " + e.getMessage());
        }
    }

    @FXML
    private void salvar() {
        if (Validador.vazio(txtNome.getText())) {
            Alertas.aviso("Informe o nome da empresa.");
            return;
        }
        if (!Validador.cnpjValido(txtCnpj.getText())) {
            Alertas.aviso("CNPJ inválido. Informe os 14 dígitos.");
            return;
        }
        String cnpj = txtCnpj.getText().trim();
        boolean duplicado = empresas.stream().anyMatch(e ->
                e.getCnpj().equals(cnpj)
                        && (selecionada == null || !e.getId().equals(selecionada.getId())));
        if (duplicado) {
            Alertas.aviso("Já existe uma empresa com esse CNPJ.");
            return;
        }
        try {
            Empresa empresa = selecionada != null ? selecionada : new Empresa();
            empresa.setNome(txtNome.getText().trim());
            empresa.setCnpj(cnpj);
            repository.salvar(empresa);
            Alertas.sucesso("Empresa salva com sucesso!");
            limpar();
            carregar();
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        Empresa empresa = tabela.getSelectionModel().getSelectedItem();
        if (empresa == null) return;
        if (!Alertas.confirmar("Excluir a empresa \"" + empresa.getNome() + "\"?")) return;
        try {
            repository.excluir(empresa.getId());
            Alertas.sucesso("Empresa excluída.");
            limpar();
            carregar();
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void limpar() {
        selecionada = null;
        txtNome.clear();
        txtCnpj.clear();
        tabela.getSelectionModel().clearSelection();
    }
}