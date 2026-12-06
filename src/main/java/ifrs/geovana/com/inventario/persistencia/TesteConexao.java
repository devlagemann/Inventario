package ifrs.geovana.com.inventario.persistencia;

import jakarta.persistence.EntityManager;

public class TesteConexao {

    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        System.out.println("Conexão aberta: " + em.isOpen());
        em.close();
        JPAUtil.fechar();
    }
}
