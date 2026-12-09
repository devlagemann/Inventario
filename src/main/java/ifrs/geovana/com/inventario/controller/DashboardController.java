package ifrs.geovana.com.inventario.controller;

import ifrs.geovana.com.inventario.model.Equipamento;
import ifrs.geovana.com.inventario.model.StatusEquipamento;
import ifrs.geovana.com.inventario.repository.*;
import ifrs.geovana.com.inventario.util.Alertas;
import ifrs.geovana.com.inventario.util.TabelaUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class DashboardController {

    @FXML private FlowPane cards;

    @FXML
    public void initialize() {

        try {
            List<Equipamento> equipamentos = new EquipamentoRepository().listarTodos();
            long disponiveis = contar(equipamentos, StatusEquipamento.DISPONIVEL);
            long emUso = contar(equipamentos, StatusEquipamento.EM_USO);
            long manutencao = contar(equipamentos, StatusEquipamento.MANUTENCAO);

            cards.getChildren().addAll(
                    card("Empresas", new EmpresaRepository().listarTodos().size(), "cadastradas"),
                    card("Setores", new SetorRepository().listarTodos().size(), "cadastrados"),
                    card("Funcionários", new FuncionarioRepository().listarTodos().size(), "cadastrados"),
                    card("Equipamentos", equipamentos.size(), "no inventário"),
                    card("Disponíveis", disponiveis, "prontos para entrega"),
                    card("Em uso", emUso, "alocados a funcionários"),
                    card("Em manutenção", manutencao, "fora de uso")
            );
        } catch (RuntimeException e) {
            Alertas.erro("Erro ao carregar o painel: " + e.getMessage());
        }
    }

    // Stream: conta equipamentos por status
    private long contar(List<Equipamento> lista, StatusEquipamento status) {
        return lista.stream().filter(e -> e.getStatus() == status).count();
    }

    private VBox card(String titulo, long valor, String descricao) {
        Label lblTitulo = new Label(titulo.toUpperCase());
        lblTitulo.getStyleClass().add("card-titulo");
        Label lblValor = new Label(String.valueOf(valor));
        lblValor.getStyleClass().add("card-valor");
        Label lblDesc = new Label(descricao);
        lblDesc.getStyleClass().add("card-desc");

        VBox box = new VBox(6, lblTitulo, lblValor, lblDesc);
        box.getStyleClass().add("card");
        box.setPrefWidth(210);
        return box;
    }
}