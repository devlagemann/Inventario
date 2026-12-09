package ifrs.geovana.com.inventario.repository;

import ifrs.geovana.com.inventario.model.Cargo;
import ifrs.geovana.com.inventario.model.Cargo;
import jakarta.persistence.EntityManager;

public class CargoRepository extends GenericRepository<Cargo> {
    public CargoRepository() { super(Cargo.class); }

    @Override
    protected void validarExclusao(EntityManager em, Cargo cargo) {
        long total = contar(em, "select count(f) from Funcionario f where f.cargo = :p", cargo);
        if (total > 0) {
            throw new IllegalStateException("O cargo \"" + cargo.getNome()
                    + "\" não pode ser excluído: está em uso por " + total + " funcionário(s).");
        }
    }

}