package ifrs.geovana.com.inventario.persistencia;

import ifrs.geovana.com.inventario.model.Empresa;
import ifrs.geovana.com.inventario.repository.EmpresaRepository;
import jakarta.persistence.EntityManager;
public class TesteConexao {

    public static void main(String[] args) {
        EmpresaRepository repo = new EmpresaRepository();
        repo.salvar(new Empresa("Minha Empresa", "12.345.678/0001-90"));
        System.out.println(repo.listarTodos());
        JPAUtil.fechar();
    }
}
