package ifrs.geovana.com.inventario.model;

public enum LocalUso {
    ESCRITORIO("Escritório"),
    CASA("Casa");

    private final String descricao;

    LocalUso(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
