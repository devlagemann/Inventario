package ifrs.geovana.com.inventario.repository;

import ifrs.geovana.com.inventario.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

public abstract class GenericRepository<T> {

    private final Class<T> classe;

    protected GenericRepository(Class<T> classe) {
        this.classe = classe;
    }

    public T salvar(T entidade) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T salvo = em.merge(entidade);
            tx.commit();
            return salvo;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Erro ao salvar: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public void excluir(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T entidade = em.find(classe, id);
            if (entidade != null) {
                validarExclusao(em, entidade);
                em.remove(entidade);
            }
            tx.commit();
        } catch (IllegalStateException e) {
            if (tx.isActive()) tx.rollback();
            throw e; // mensagem de regra de negócio, mostrada como está
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Não foi possível excluir o registro.", e);
        } finally {
            em.close();
        }
    }

    /** Cada repositório sobrescreve para impedir a exclusão de registros vinculados. */
    protected void validarExclusao(EntityManager em, T entidade) {
    }

    protected long contar(EntityManager em, String jpql, Object parametro) {
        return em.createQuery(jpql, Long.class)
                .setParameter("p", parametro)
                .getSingleResult();
    }

    public T buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(classe, id);
        } finally {
            em.close();
        }
    }

    public List<T> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("from " + classe.getSimpleName(), classe).getResultList();
        } finally {
            em.close();
        }
    }
}