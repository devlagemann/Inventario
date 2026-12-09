package ifrs.geovana.com.inventario.util;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class TabelaUtil {

    public static void estilizar(TableView<?> tabela) {
        // Colunas ocupam toda a largura, sem sobrar espaço vazio
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setFixedCellSize(42);
        tabela.setPlaceholder(new Label("Nenhum registro encontrado"));
    }
}