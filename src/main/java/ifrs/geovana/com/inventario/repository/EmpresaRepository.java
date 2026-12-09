package ifrs.geovana.com.inventario.repository;

import ifrs.geovana.com.inventario.model.Empresa;
import ifrs.geovana.com.inventario.model.Empresa;
import jakarta.persistence.EntityManager;

public class EmpresaRepository extends GenericRepository<Empresa> {
    public EmpresaRepository() {
        super(Empresa.class);
    }

    @Override
    protected void validarExclusao(EntityManager em, Empresa empresa) {
        long total = contar(em, "select count(s) from Setor s where s.empresa = :p", empresa);
        if (total > 0) {
            throw new IllegalStateException("A empresa \"" + empresa.getNome()
                    + "\" não pode ser excluída: possui " + total + " setor(es) vinculado(s).");
        }
    }
}