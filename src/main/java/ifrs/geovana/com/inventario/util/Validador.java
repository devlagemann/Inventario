package ifrs.geovana.com.inventario.util;

public class Validador {

    public static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

    public static boolean emailValido(String email) {
        return email != null && email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    }

    public static boolean cnpjValido(String cnpj) {
        return cnpj != null && cnpj.replaceAll("\\D", "").length() == 14;
    }
}