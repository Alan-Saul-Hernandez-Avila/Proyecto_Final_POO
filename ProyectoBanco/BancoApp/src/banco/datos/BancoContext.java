package banco.datos;

import banco.modelo.Cliente;
import banco.modelo.Prestamo;
import banco.modelo.Transaccion;
import banco.modelo.Usuario;

import java.util.ArrayList;

/**
 * Guarda en memoria los usuarios, transacciones y prestamos del banco.
 * Es un Singleton: solo existe una instancia en todo el programa y se obtiene con getInstance().
 */
public class BancoContext {

    // La unica instancia de la clase
    private static BancoContext instancia;

    private ArrayList<Usuario> usuarios = new ArrayList<Usuario>();
    private ArrayList<Transaccion> transacciones = new ArrayList<Transaccion>();
    private ArrayList<Prestamo> prestamos = new ArrayList<Prestamo>();

    // Constructor privado: nadie puede hacer "new BancoContext()" desde fuera
    private BancoContext() {
    }

    /** Devuelve la unica instancia (la crea la primera vez que se pide). */
    public static BancoContext getInstance() {
        if (instancia == null) {
            instancia = new BancoContext();
        }
        return instancia;
    }

    /** Agrega un usuario. */
    public void agregarUsuario(Usuario u) {
        usuarios.add(u);
    }

    /** Agrega una transaccion. */
    public void agregarTransaccion(Transaccion t) {
        transacciones.add(t);
    }

    /** Agrega un prestamo. */
    public void agregarPrestamo(Prestamo p) {
        prestamos.add(p);
    }

    /** Busca un usuario por su nombre de usuario. Devuelve null si no existe. */
    public Usuario buscarUsuario(String usuario) {
        for (Usuario u : usuarios) {
            if (u.getUsuario().equals(usuario)) {
                return u;
            }
        }
        return null;
    }

    /** Busca un cliente por su id. Devuelve null si no existe. */
    public Cliente buscarClientePorId(String id) {
        for (Usuario u : usuarios) {
            if (u instanceof Cliente && u.getId().equals(id)) {
                return (Cliente) u;
            }
        }
        return null;
    }

    /** Devuelve las transacciones de un cliente (de la mas antigua a la mas reciente). */
    public ArrayList<Transaccion> getTransaccionesDe(String idCliente) {
        ArrayList<Transaccion> lista = new ArrayList<Transaccion>();
        for (Transaccion t : transacciones) {
            if (t.getIdCliente().equals(idCliente)) {
                lista.add(t);
            }
        }
        return lista;
    }

    /** Devuelve los prestamos de un cliente. */
    public ArrayList<Prestamo> getPrestamosDe(String idCliente) {
        ArrayList<Prestamo> lista = new ArrayList<Prestamo>();
        for (Prestamo p : prestamos) {
            if (p.getIdCliente().equals(idCliente)) {
                lista.add(p);
            }
        }
        return lista;
    }

    /** Devuelve una copia de la lista de todos los prestamos. */
    public ArrayList<Prestamo> getTodosLosPrestamos() {
        return new ArrayList<Prestamo>(prestamos);
    }

    /** Devuelve una copia de la lista de todos los usuarios. */
    public ArrayList<Usuario> getUsuarios() {
        return new ArrayList<Usuario>(usuarios);
    }

    /** Devuelve una copia de la lista de todas las transacciones. */
    public ArrayList<Transaccion> getTransacciones() {
        return new ArrayList<Transaccion>(transacciones);
    }

    /** Borra todo lo que hay en memoria. */
    public void limpiar() {
        usuarios.clear();
        transacciones.clear();
        prestamos.clear();
    }
}
