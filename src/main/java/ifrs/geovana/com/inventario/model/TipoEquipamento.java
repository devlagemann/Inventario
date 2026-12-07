package ifrs.geovana.com.inventario.model;

public enum TipoEquipamento {
        NOTEBOOK("Notebook"),
        TECLADO("Teclado"),
        MOUSE("Mouse"),
        MONITOR("Monitor"),
        FONE("Fone");

        private final String descricao;

        TipoEquipamento(String descricao) {
            this.descricao = descricao;
        }

        @Override
        public String toString() {
            return descricao;
        }
}
