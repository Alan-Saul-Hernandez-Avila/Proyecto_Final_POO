package banco.modelo;

/** Clase base de todos los usuarios del sistema (Cliente, Gerente y Administrador). */
public abstract class Usuario {

    private String id;
    private String usuario;
    private String password;
    private String nombre;

    /** Crea un usuario con sus datos de acceso. */
    public Usuario(String id, String usuario, String password, String nombre) {
        this.id = id;
        this.usuario = usuario;
        this.password = password;
        this.nombre = nombre;
    }

    /** Devuelve true si el usuario y la contrasena escritos son los de este usuario. */
    public boolean validarCredenciales(String usuario, String password) {
        return this.usuario.equals(usuario) && this.password.equals(password);
    }

    /** Devuelve el id del usuario. */
    public String getId() {
        return id;
    }

    /** Devuelve el nombre de usuario (el del login). */
    public String getUsuario() {
        return usuario;
    }

    /** Devuelve la contrasena (se necesita para guardarla en el CSV). */
    public String getPassword() {
        return password;
    }

    /** Devuelve el nombre completo. */
    public String getNombre() {
        return nombre;
    }

    /** Devuelve el rol: CLIENTE, GERENTE o ADMIN. Cada clase hija lo define. */
    public abstract String getRol();
}
