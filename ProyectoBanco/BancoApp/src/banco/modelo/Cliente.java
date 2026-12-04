package banco.modelo;

/** Usuario que tiene una cuenta bancaria y una caja de ahorro. */
public class Cliente extends Usuario {

    private Cuenta cuenta;
    private Cuenta cajaAhorro = new Cuenta(0); // caja de ahorro (empieza en 0)

    /** Crea un cliente con su cuenta. */
    public Cliente(String id, String usuario, String password, String nombre, Cuenta cuenta) {
        super(id, usuario, password, nombre);
        this.cuenta = cuenta;
    }

    /** Devuelve la cuenta del cliente. */
    public Cuenta getCuenta() {
        return cuenta;
    }

    /** Devuelve la caja de ahorro del cliente. */
    public Cuenta getCajaAhorro() {
        return cajaAhorro;
    }

    public String getRol() {
        return "CLIENTE";
    }
}
