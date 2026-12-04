package banco.controlador;

import banco.datos.BancoContext;
import banco.modelo.Usuario;

/** Controla el inicio de sesion. */
public class LoginController {

    /** Devuelve el usuario si las credenciales son correctas, o null si no lo son. */
    public Usuario iniciarSesion(String usuario, String password) {
        Usuario u = BancoContext.getInstance().buscarUsuario(usuario);
        if (u != null && u.validarCredenciales(usuario, password)) {
            return u;
        }
        return null;
    }
}
