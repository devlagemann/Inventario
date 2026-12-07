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
}