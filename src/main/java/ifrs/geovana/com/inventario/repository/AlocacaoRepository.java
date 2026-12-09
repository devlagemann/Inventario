package ifrs.geovana.com.inventario.repository;

import ifrs.geovana.com.inventario.model.Alocacao;
import ifrs.geovana.com.inventario.model.ItemAlocacao;
import ifrs.geovana.com.inventario.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class AlocacaoRepository extends GenericRepository<Alocacao> {

    public AlocacaoRepository() { super(Alocacao.class); }

    /** Alocações em andamento (ainda sem data de devolução). */
    public List<Alocacao> listarAtivas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("from Alocacao a where a.dataDevolucao is null", Alocacao.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Item ativo de um equipamento, para mostrar com quem ele está. */
    public Optional<ItemAlocacao> buscarItemAtivo(Long equipamentoId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "select i from ItemAlocacao i where i.equipamento.id = :id "
                                    + "and i.alocacao.dataDevolucao is null", ItemAlocacao.class)
                    .setParameter("id", equipamentoId)
                    .getResultList().stream().findFirst();
        } finally {
            em.close();
        }
    }
}