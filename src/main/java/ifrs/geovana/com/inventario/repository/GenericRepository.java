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
            if (entidade != null) em.remove(entidade);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Não foi possível excluir. O registro pode estar em uso.", e);
        } finally {
            em.close();
        }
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