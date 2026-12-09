package ifrs.geovana.com.inventario.controller;

import ifrs.geovana.com.inventario.model.*;
import ifrs.geovana.com.inventario.repository.AlocacaoRepository;
import ifrs.geovana.com.inventario.repository.EquipamentoRepository;
import ifrs.geovana.com.inventario.repository.FuncionarioRepository;
import ifrs.geovana.com.inventario.service.AlocacaoService;
import ifrs.geovana.com.inventario.util.Alertas;
import ifrs.geovana.com.inventario.util.Navegador;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.layout.FlowPane;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class AlocacaoController {

    /** Equipamento com uma caixa de seleção, para usar nas ListView. */
    private static class Opcao {
        private final Equipamento equipamento;
        private final BooleanProperty selecionado = new SimpleBooleanProperty();

        Opcao(Equipamento equipamento, boolean selecionado) {
            this.equipamento = equipamento;
            this.selecionado.set(selecionado);
        }

        Equipamento getEquipamento() { return equipamento; }
        BooleanProperty selecionadoProperty() { return selecionado; }
        boolean isSelecionado() { return selecionado.get(); }
        void setSelecionado(boolean valor) { selecionado.set(valor); }

        @Override
        public String toString() { return equipamento.toString(); }
    }

    /** Uma linha da tabela: o funcionário e seus equipamentos por local. */
    private record LinhaAlocacao(Funcionario funcionario, List<Equipamento> presencial, List<Equipamento> casa) {}

    @FXML private ComboBox<Funcionario> cmbFuncionario;
    @FXML private ListView<Opcao> listaEmpresa;
    @FXML private ListView<Opcao> listaCasa;
    @FXML private Button btnSalvar;
    @FXML private Button btnDevolver;
    @FXML private Label lblSelecionados;
    @FXML private TextField txtBusca;
    @FXML private TableView<LinhaAlocacao> tabela;
    @FXML private TableColumn<LinhaAlocacao, String> colFuncionario;
    @FXML private TableColumn<LinhaAlocacao, LinhaAlocacao> colPresencial;
    @FXML private TableColumn<LinhaAlocacao, LinhaAlocacao> colHome;
    @FXML private Label lblTotal;

    private final FuncionarioRepository funcionarioRepository = new FuncionarioRepository();
    private final EquipamentoRepository equipamentoRepository = new EquipamentoRepository();
    private final AlocacaoRepository alocacaoRepository = new AlocacaoRepository();
    private final AlocacaoService service = new AlocacaoService();

    private final ObservableList<Funcionario> funcionarios = FXCollections.observableArrayList();
    private final ObservableList<LinhaAlocacao> linhas = FXCollections.observableArrayList();
    // O extractor faz a lista avisar quando uma caixa é marcada/desmarcada (usado no binding)
    private final ObservableList<Opcao> opcoesEmpresa =
            FXCollections.observableArrayList(o -> new Observable[]{o.selecionadoProperty()});
    private final ObservableList<Opcao> opcoesCasa =
            FXCollections.observableArrayList(o -> new Observable[]{o.selecionadoProperty()});

    private List<Equipamento> todosEquipamentos = List.of();
    private Map<Long, Alocacao> ativas = Map.of();

    @FXML
    public void initialize() {
        colFuncionario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().funcionario().getNome()));
        colPresencial.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colHome.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colPresencial.setCellFactory(col -> celulaEquipamentos(true));
        colHome.setCellFactory(col -> celulaEquipamentos(false));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Nenhum funcionário cadastrado"));

        cmbFuncionario.setItems(funcionarios);
        listaEmpresa.setItems(opcoesEmpresa);
        listaCasa.setItems(opcoesCasa);
        listaEmpresa.setCellFactory(CheckBoxListCell.forListView(Opcao::selecionadoProperty));
        listaCasa.setCellFactory(CheckBoxListCell.forListView(Opcao::selecionadoProperty));

        FilteredList<LinhaAlocacao> filtradas = new FilteredList<>(linhas, l -> true);
        txtBusca.textProperty().addListener((obs, antigo, novo) -> {
            String termo = novo == null ? "" : novo.toLowerCase().trim();
            filtradas.setPredicate(l -> termo.isEmpty()
                    || l.funcionario().getNome().toLowerCase().contains(termo));
        });
        tabela.setItems(filtradas);

        // Bindings
        btnSalvar.disableProperty().bind(cmbFuncionario.valueProperty().isNull());
        btnDevolver.disableProperty().bind(cmbFuncionario.valueProperty().isNull());
        lblTotal.textProperty().bind(Bindings.size(filtradas).asString("Total de funcionários: %d"));
        lblSelecionados.textProperty().bind(Bindings.createStringBinding(
                () -> "Selecionados: " + contarSelecionados(opcoesEmpresa)
                        + " na empresa, " + contarSelecionados(opcoesCasa) + " em casa",
                opcoesEmpresa, opcoesCasa));

        // Listeners
        cmbFuncionario.valueProperty().addListener((obs, antigo, novo) -> carregarOpcoes(novo));
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) cmbFuncionario.setValue(novo.funcionario());
        });

        carregar();
    }

    private long contarSelecionados(List<Opcao> opcoes) {
        return opcoes.stream().filter(Opcao::isSelecionado).count();
    }

    private void carregar() {
        try {
            funcionarios.setAll(funcionarioRepository.listarTodos().stream()
                    .filter(Funcionario::isAtivo)
                    .sorted(Comparator.comparing(Funcionario::getNome, String.CASE_INSENSITIVE_ORDER))
                    .toList());
            todosEquipamentos = equipamentoRepository.listarTodos();
            ativas = alocacaoRepository.listarAtivas().stream()
                    .collect(Collectors.toMap(a -> a.getFuncionario().getId(), Function.identity(), (a, b) -> a));
            linhas.setAll(funcionarios.stream().map(this::montarLinha).toList());
        } catch (RuntimeException e) {
            Alertas.erro("Erro ao carregar dados: " + e.getMessage());
        }
    }

    private LinhaAlocacao montarLinha(Funcionario f) {
        Alocacao a = ativas.get(f.getId());
        return new LinhaAlocacao(f, equipamentosDe(a, LocalUso.ESCRITORIO), equipamentosDe(a, LocalUso.CASA));
    }

    private List<Equipamento> equipamentosDe(Alocacao alocacao, LocalUso local) {
        if (alocacao == null) return List.of();
        return alocacao.getItens().stream()
                .filter(i -> i.getLocal() == local)
                .map(ItemAlocacao::getEquipamento)
                .toList();
    }

    /** Monta as duas listas: disponíveis + os que este funcionário já possui. */
    private void carregarOpcoes(Funcionario f) {
        if (f == null) {
            opcoesEmpresa.clear();
            opcoesCasa.clear();
            return;
        }
        Alocacao ativa = ativas.get(f.getId());
        Set<Long> idsEmpresa = equipamentosDe(ativa, LocalUso.ESCRITORIO).stream()
                .map(Equipamento::getId).collect(Collectors.toSet());
        Set<Long> idsCasa = equipamentosDe(ativa, LocalUso.CASA).stream()
                .map(Equipamento::getId).collect(Collectors.toSet());

        List<Equipamento> elegiveis = todosEquipamentos.stream()
                .filter(e -> e.getStatus() == StatusEquipamento.DISPONIVEL
                        || idsEmpresa.contains(e.getId()) || idsCasa.contains(e.getId()))
                .toList();

        opcoesEmpresa.setAll(elegiveis.stream()
                .map(e -> new Opcao(e, idsEmpresa.contains(e.getId()))).toList());
        // Notebook fica só na lista da empresa
        opcoesCasa.setAll(elegiveis.stream()
                .filter(e -> e.getTipo() != TipoEquipamento.NOTEBOOK)
                .map(e -> new Opcao(e, idsCasa.contains(e.getId()))).toList());

        // Um equipamento não pode estar na empresa e em casa ao mesmo tempo
        opcoesEmpresa.forEach(oe -> opcoesCasa.stream()
                .filter(oc -> oc.getEquipamento().getId().equals(oe.getEquipamento().getId()))
                .findFirst()
                .ifPresent(oc -> {
                    oe.selecionadoProperty().addListener((obs, a, n) -> { if (n) oc.setSelecionado(false); });
                    oc.selecionadoProperty().addListener((obs, a, n) -> { if (n) oe.setSelecionado(false); });
                }));
    }

    /** Célula da tabela com um link por equipamento. */
    private TableCell<LinhaAlocacao, LinhaAlocacao> celulaEquipamentos(boolean presencial) {
        return new TableCell<>() {
            @Override
            protected void updateItem(LinhaAlocacao linha, boolean vazio) {
                super.updateItem(linha, vazio);
                if (vazio || linha == null) {
                    setGraphic(null);
                    return;
                }
                List<Equipamento> lista = presencial ? linha.presencial() : linha.casa();
                if (lista.isEmpty()) {
                    setGraphic(new Label("—"));
                    return;
                }
                FlowPane flow = new FlowPane(6, 2);
                flow.prefWrapLengthProperty().bind(getTableColumn().widthProperty().subtract(24));
                lista.forEach(eq -> {
                    Hyperlink link = new Hyperlink(eq.getTipo() + " " + eq.getModelo());
                    link.setOnAction(ev -> abrirDetalhe(eq));
                    flow.getChildren().add(link);
                });
                setGraphic(flow);
            }
        };
    }

    private void abrirDetalhe(Equipamento equipamento) {
        Navegador.<EquipamentoDetalheController>abrir("equipamento-detalhe.fxml",
                c -> c.setEquipamento(equipamento));
    }

    @FXML
    private void salvar() {
        Funcionario f = cmbFuncionario.getValue();
        if (f == null) {
            Alertas.aviso("Selecione o funcionário.");
            return;
        }
        List<Equipamento> empresa = opcoesEmpresa.stream()
                .filter(Opcao::isSelecionado).map(Opcao::getEquipamento).toList();
        List<Equipamento> casa = opcoesCasa.stream()
                .filter(Opcao::isSelecionado).map(Opcao::getEquipamento).toList();
        if (empresa.isEmpty() && casa.isEmpty()) {
            Alertas.aviso("Selecione ao menos um equipamento.");
            return;
        }
        try {
            service.salvar(f, empresa, casa);
            Alertas.sucesso("Alocação salva com sucesso!");
            carregar();
            limpar();
        } catch (IllegalArgumentException | IllegalStateException e) {
            Alertas.aviso(e.getMessage());
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void devolver() {
        Funcionario f = cmbFuncionario.getValue();
        if (f == null) return;
        if (!Alertas.confirmar("Devolver todos os equipamentos de " + f.getNome() + "?")) return;
        try {
            service.devolverTudo(f);
            Alertas.sucesso("Equipamentos devolvidos.");
            carregar();
            limpar();
        } catch (IllegalStateException e) {
            Alertas.aviso(e.getMessage());
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void limpar() {
        cmbFuncionario.setValue(null);
        tabela.getSelectionModel().clearSelection();
    }
}