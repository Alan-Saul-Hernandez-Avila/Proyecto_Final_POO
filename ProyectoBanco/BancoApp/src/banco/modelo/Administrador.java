package banco.modelo;

/** Usuario que solo puede consultar un resumen de los demas usuarios. */
public class Administrador extends Usuario {

    /** Crea un administrador. */
    public Administrador(String id, String usuario, String password, String nombre) {
        super(id, usuario, password, nombre);
    }

    public String getRol() {
        return "ADMIN";
    }
}
