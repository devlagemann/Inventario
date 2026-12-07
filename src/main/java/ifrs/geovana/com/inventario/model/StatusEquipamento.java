package ifrs.geovana.com.inventario.model;

public enum StatusEquipamento {
    DISPONIVEL("Disponível"),
    EM_USO("Em uso"),
    MANUTENCAO("Manutenção"),
    BAIXADO("Baixado");

    private final String descricao;

    StatusEquipamento(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}