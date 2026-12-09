package ifrs.geovana.com.inventario.repository;

import ifrs.geovana.com.inventario.model.Equipamento;
import ifrs.geovana.com.inventario.model.StatusEquipamento;
import ifrs.geovana.com.inventario.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class EquipamentoRepository extends GenericRepository<Equipamento> {
    public EquipamentoRepository() { super(Equipamento.class); }

    public List<Equipamento> listarPorStatus(StatusEquipamento status) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("from Equipamento e where e.status = :s", Equipamento.class)
                    .setParameter("s", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    @Override
    protected void validarExclusao(EntityManager em, Equipamento equipamento) {
        long total = contar(em, "select count(i) from ItemAlocacao i where i.equipamento = :p", equipamento);
        if (total > 0) {
            throw new IllegalStateException("O equipamento \"" + equipamento.getPatrimonio()
                    + "\" não pode ser excluído: está ou já esteve alocado a um funcionário. "
                    + "Altere o status para \"Baixado\" se ele saiu de uso.");
        }
    }
}