package ifrs.geovana.com.inventario.controller;

import ifrs.geovana.com.inventario.model.Cargo;
import ifrs.geovana.com.inventario.model.Funcionario;
import ifrs.geovana.com.inventario.model.Setor;
import ifrs.geovana.com.inventario.repository.CargoRepository;
import ifrs.geovana.com.inventario.repository.FuncionarioRepository;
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

public class FuncionarioController {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private TextField txtMatricula;
    @FXML private ComboBox<Setor> cmbSetor;
    @FXML private ComboBox<Cargo> cmbCargo;
    @FXML private CheckBox chkAtivo;
    @FXML private TextField txtBusca;
    @FXML private Button btnExcluir;
    @FXML private TableView<Funcionario> tabela;
    @FXML private TableColumn<Funcionario, String> colNome;
    @FXML private TableColumn<Funcionario, String> colEmail;
    @FXML private TableColumn<Funcionario, String> colMatricula;
    @FXML private TableColumn<Funcionario, String> colSetor;
    @FXML private TableColumn<Funcionario, String> colCargo;
    @FXML private Label lblTotal;

    private final FuncionarioRepository repository = new FuncionarioRepository();
    private final SetorRepository setorRepository = new SetorRepository();
    private final CargoRepository cargoRepository = new CargoRepository();
    private final ObservableList<Funcionario> funcionarios = FXCollections.observableArrayList();
    private final ObservableList<Setor> setores = FXCollections.observableArrayList();
    private final ObservableList<Cargo> cargos = FXCollections.observableArrayList();
    private FilteredList<Funcionario> filtrados;
    private Funcionario selecionado;

    @FXML
    public void initialize() {
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colSetor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSetor().getNome()));
        colCargo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCargo().getNome()));

        cmbSetor.setItems(setores);
        cmbCargo.setItems(cargos);

        filtrados = new FilteredList<>(funcionarios, f -> true);
        txtBusca.textProperty().addListener((obs, antigo, novo) -> {
            String termo = novo == null ? "" : novo.toLowerCase().trim();
            filtrados.setPredicate(f -> termo.isEmpty()
                    || f.getNome().toLowerCase().contains(termo)
                    || f.getMatricula().toLowerCase().contains(termo));
        });
        tabela.setItems(filtrados);

        btnExcluir.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        lblTotal.textProperty().bind(Bindings.size(filtrados).asString("Total de funcionários: %d"));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                selecionado = novo;
                txtNome.setText(novo.getNome());
                txtEmail.setText(novo.getEmail());
                txtMatricula.setText(novo.getMatricula());
                chkAtivo.setSelected(novo.isAtivo());
                setores.stream().filter(s -> s.getId().equals(novo.getSetor().getId()))
                        .findFirst().ifPresent(cmbSetor::setValue);
                cargos.stream().filter(c -> c.getId().equals(novo.getCargo().getId()))
                        .findFirst().ifPresent(cmbCargo::setValue);
            }
        });

        carregar();
    }

    private void carregar() {
        try {
            setores.setAll(setorRepository.listarTodos());
            cargos.setAll(cargoRepository.listarTodos());
            funcionarios.setAll(repository.listarTodos());
        } catch (RuntimeException e) {
            Alertas.erro("Erro ao carregar dados: " + e.getMessage());
        }
    }

    @FXML
    private void salvar() {
        if (Validador.vazio(txtNome.getText())) {
            Alertas.aviso("Informe o nome do funcionário.");
            return;
        }
        if (!Validador.emailValido(txtEmail.getText())) {
            Alertas.aviso("E-mail inválido.");
            return;
        }
        if (Validador.vazio(txtMatricula.getText())) {
            Alertas.aviso("Informe a matrícula.");
            return;
        }
        if (cmbSetor.getValue() == null || cmbCargo.getValue() == null) {
            Alertas.aviso("Selecione o setor e o cargo.");
            return;
        }
        String matricula = txtMatricula.getText().trim();
        boolean duplicada = funcionarios.stream().anyMatch(f ->
                f.getMatricula().equalsIgnoreCase(matricula)
                        && (selecionado == null || !f.getId().equals(selecionado.getId())));
        if (duplicada) {
            Alertas.aviso("Já existe um funcionário com essa matrícula.");
            return;
        }
        try {
            Funcionario f = selecionado != null ? selecionado : new Funcionario();
            f.setNome(txtNome.getText().trim());
            f.setEmail(txtEmail.getText().trim());
            f.setMatricula(matricula);
            f.setAtivo(chkAtivo.isSelected());
            f.setSetor(cmbSetor.getValue());
            f.setCargo(cmbCargo.getValue());
            repository.salvar(f);
            Alertas.sucesso("Funcionário salvo com sucesso!");
            limpar();
            carregar();
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        Funcionario f = tabela.getSelectionModel().getSelectedItem();
        if (f == null) return;
        if (!Alertas.confirmar("Excluir o funcionário \"" + f.getNome() + "\"?")) return;
        try {
            repository.excluir(f.getId());
            Alertas.sucesso("Funcionário excluído.");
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
        txtEmail.clear();
        txtMatricula.clear();
        chkAtivo.setSelected(true);
        cmbSetor.setValue(null);
        cmbCargo.setValue(null);
        tabela.getSelectionModel().clearSelection();
    }
}