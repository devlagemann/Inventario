package ifrs.geovana.com.inventario.repository;

import ifrs.geovana.com.inventario.model.Setor;
import ifrs.geovana.com.inventario.model.Setor;
import jakarta.persistence.EntityManager;

public class SetorRepository extends GenericRepository<Setor> {
    public SetorRepository() { super(Setor.class); }

    @Override
    protected void validarExclusao(EntityManager em, Setor setor) {
        long total = contar(em, "select count(f) from Funcionario f where f.setor = :p", setor);
        if (total > 0) {
            throw new IllegalStateException("O setor \"" + setor.getNome()
                    + "\" não pode ser excluído: possui " + total + " funcionário(s) vinculado(s).");
        }
    }

}