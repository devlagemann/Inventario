package ifrs.geovana.com.inventario.model;

import jakarta.persistence.*;

@Entity
public class ItemAlocacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "alocacao_id")
    private Alocacao alocacao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "equipamento_id")
    private Equipamento equipamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LocalUso local;

    public ItemAlocacao() {
    }

    public ItemAlocacao(Equipamento equipamento, LocalUso local) {
        this.equipamento = equipamento;
        this.local = local;
    }

    public Long getId() { return id; }
    public Alocacao getAlocacao() { return alocacao; }
    public void setAlocacao(Alocacao alocacao) { this.alocacao = alocacao; }
    public Equipamento getEquipamento() { return equipamento; }
    public void setEquipamento(Equipamento equipamento) { this.equipamento = equipamento; }
    public LocalUso getLocal() { return local; }
    public void setLocal(LocalUso local) { this.local = local; }
}