package ifrs.geovana.com.inventario.repository;

import ifrs.geovana.com.inventario.model.Empresa;

public class EmpresaRepository extends GenericRepository<Empresa> {
    public EmpresaRepository() { super(Empresa.class); }
}