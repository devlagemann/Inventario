package ifrs.geovana.com.inventario.service;

import ifrs.geovana.com.inventario.model.*;
import ifrs.geovana.com.inventario.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDate;
import java.util.List;

public class AlocacaoService {

    /**
     * Grava o vínculo do funcionário com os equipamentos da empresa e de casa.
     * Tudo na mesma transação: se qualquer parte falhar, nada é gravado.
     */
    public void salvar(Funcionario funcionario, List<Equipamento> empresa, List<Equipamento> casa) {
        if (empresa.isEmpty() && casa.isEmpty()) {
            throw new IllegalArgumentException("Selecione ao menos um equipamento.");
        }
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Alocacao alocacao = buscarAtiva(em, funcionario.getId());
            if (alocacao == null) {
                alocacao = new Alocacao();
                alocacao.setFuncionario(em.find(Funcionario.class, funcionario.getId()));
                em.persist(alocacao);
            } else {
                liberarItens(alocacao);
            }
            adicionar(em, alocacao, empresa, LocalUso.ESCRITORIO);
            adicionar(em, alocacao, casa, LocalUso.CASA);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) throw e;
            throw new RuntimeException("Não foi possível salvar. Nenhuma alteração foi gravada.", e);
        } finally {
            em.close();
        }
    }

    /** Encerra o vínculo: libera os equipamentos e registra a data de devolução. */
    public void devolverTudo(Funcionario funcionario) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Alocacao alocacao = buscarAtiva(em, funcionario.getId());
            if (alocacao == null) {
                throw new IllegalStateException("Este funcionário não possui equipamentos alocados.");
            }
            alocacao.getItens().forEach(i -> i.getEquipamento().setStatus(StatusEquipamento.DISPONIVEL));
            alocacao.setDataDevolucao(LocalDate.now());
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            if (e instanceof IllegalStateException) throw e;
            throw new RuntimeException("Não foi possível registrar a devolução.", e);
        } finally {
            em.close();
        }
    }

    private Alocacao buscarAtiva(EntityManager em, Long funcionarioId) {
        return em.createQuery(
                        "from Alocacao a where a.funcionario.id = :id and a.dataDevolucao is null",
                        Alocacao.class)
                .setParameter("id", funcionarioId)
                .getResultList().stream().findFirst().orElse(null);
    }

    private void liberarItens(Alocacao alocacao) {
        alocacao.getItens().forEach(i -> i.getEquipamento().setStatus(StatusEquipamento.DISPONIVEL));
        alocacao.getItens().clear();
    }

    private void adicionar(EntityManager em, Alocacao alocacao, List<Equipamento> lista, LocalUso local) {
        for (Equipamento e : lista) {
            Equipamento eq = em.find(Equipamento.class, e.getId());
            if (eq.getStatus() != StatusEquipamento.DISPONIVEL) {
                throw new IllegalStateException("O equipamento " + eq.getPatrimonio() + " não está disponível.");
            }
            if (local == LocalUso.CASA && eq.getTipo() == TipoEquipamento.NOTEBOOK) {
                throw new IllegalStateException("O notebook deve ficar na lista da empresa.");
            }
            eq.setStatus(StatusEquipamento.EM_USO);
            alocacao.adicionarItem(new ItemAlocacao(eq, local));
        }
    }
}