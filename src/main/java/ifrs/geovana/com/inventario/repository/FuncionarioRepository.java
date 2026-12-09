package ifrs.geovana.com.inventario.repository;

import ifrs.geovana.com.inventario.model.Funcionario;
import ifrs.geovana.com.inventario.model.Funcionario;
import jakarta.persistence.EntityManager;

public class FuncionarioRepository extends GenericRepository<Funcionario> {
    public FuncionarioRepository() { super(Funcionario.class); }

    @Override
    protected void validarExclusao(EntityManager em, Funcionario funcionario) {
        long total = contar(em, "select count(a) from Alocacao a where a.funcionario = :p", funcionario);
        if (total > 0) {
            throw new IllegalStateException("O funcionário \"" + funcionario.getNome()
                    + "\" não pode ser excluído: possui alocações de equipamentos. "
                    + "Para desligá-lo, desmarque \"Ativo\" no cadastro.");
        }
    }
}