package banco.modelo;

/** Usuario que puede ver los prestamos de todos y registrar pagos. */
public class Gerente extends Usuario {

    /** Crea un gerente. */
    public Gerente(String id, String usuario, String password, String nombre) {
        super(id, usuario, password, nombre);
    }

    public String getRol() {
        return "GERENTE";
    }
}
