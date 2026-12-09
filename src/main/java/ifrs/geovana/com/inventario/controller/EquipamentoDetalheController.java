package ifrs.geovana.com.inventario.controller;

import ifrs.geovana.com.inventario.model.Equipamento;
import ifrs.geovana.com.inventario.model.ItemAlocacao;
import ifrs.geovana.com.inventario.repository.AlocacaoRepository;
import ifrs.geovana.com.inventario.repository.EquipamentoRepository;
import ifrs.geovana.com.inventario.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class EquipamentoDetalheController {

    @FXML private Label lblTitulo;
    @FXML private Label lblTipo;
    @FXML private Label lblMarca;
    @FXML private Label lblModelo;
    @FXML private Label lblPatrimonio;
    @FXML private Label lblStatus;
    @FXML private Label lblResponsavel;
    @FXML private Label lblLocal;
    @FXML private Label lblEntrega;

    public void setEquipamento(Equipamento recebido) {
        // Busca de novo para mostrar o status atual
        Equipamento eq = new EquipamentoRepository().buscarPorId(recebido.getId());
        if (eq == null) eq = recebido;

        lblTitulo.setText(eq.getTipo() + " · " + eq.getMarca() + " " + eq.getModelo());
        lblTipo.setText(eq.getTipo().toString());
        lblMarca.setText(eq.getMarca());
        lblModelo.setText(eq.getModelo());
        lblPatrimonio.setText(eq.getPatrimonio());

        lblStatus.setText(eq.getStatus().toString());
        lblStatus.getStyleClass().removeIf(c -> c.startsWith("badge"));
        String classe = switch (eq.getStatus()) {
            case DISPONIVEL -> "badge-verde";
            case EM_USO -> "badge-azul";
            case MANUTENCAO -> "badge-amarelo";
            case BAIXADO -> "badge-vermelho";
        };
        lblStatus.getStyleClass().addAll("badge", classe);

        Optional<ItemAlocacao> item = new AlocacaoRepository().buscarItemAtivo(eq.getId());
        lblResponsavel.setText(item
                .map(i -> i.getAlocacao().getFuncionario().getNome()
                        + " (" + i.getAlocacao().getFuncionario().getSetor().getNome() + ")")
                .orElse("Ninguém (em estoque)"));
        lblLocal.setText(item.map(i -> i.getLocal().toString()).orElse("—"));
        lblEntrega.setText(item
                .map(i -> i.getAlocacao().getDataEntrega().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .orElse("—"));
    }

    @FXML
    private void voltar() {
        Navegador.abrir("alocacao.fxml");
    }
}