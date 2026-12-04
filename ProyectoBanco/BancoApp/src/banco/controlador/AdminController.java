package banco.controlador;

import banco.datos.BancoContext;
import banco.modelo.Cliente;
import banco.modelo.EstadoPrestamo;
import banco.modelo.Prestamo;
import banco.modelo.Usuario;

import java.util.ArrayList;

/** Controla lo que hace el administrador: ver un resumen de los usuarios (sin contrasenas). */
public class AdminController {

    private BancoContext contexto = BancoContext.getInstance();

    /** Devuelve todos los usuarios. */
    public ArrayList<Usuario> listarUsuarios() {
        return contexto.getUsuarios();
    }

    /** Devuelve cuantos clientes hay. */
    public int totalClientes() {
        int total = 0;
        for (Usuario u : listarUsuarios()) {
            if (u instanceof Cliente) {
                total++;
            }
        }
        return total;
    }

    /** Devuelve la suma del dinero que hay en las cuentas de todos los clientes. */
    public double totalEnCuentas() {
        double total = 0;
        for (Usuario u : listarUsuarios()) {
            if (u instanceof Cliente) {
                total = total + ((Cliente) u).getCuenta().getSaldo();
            }
        }
        return total;
    }

    /** Devuelve la suma del dinero que hay en las cajas de ahorro de todos los clientes. */
    public double totalEnAhorro() {
        double total = 0;
        for (Usuario u : listarUsuarios()) {
            if (u instanceof Cliente) {
                total = total + ((Cliente) u).getCajaAhorro().getSaldo();
            }
        }
        return total;
    }

    /** Devuelve el saldo si el usuario es cliente, o null si no lo es. */
    public Double saldoDe(Usuario u) {
        if (u instanceof Cliente) {
            return ((Cliente) u).getCuenta().getSaldo();
        }
        return null;
    }

    /** Devuelve el saldo de la caja de ahorro si el usuario es cliente, o null si no lo es. */
    public Double ahorroDe(Usuario u) {
        if (u instanceof Cliente) {
            return ((Cliente) u).getCajaAhorro().getSaldo();
        }
        return null;
    }

    /** Devuelve cuantos prestamos activos tiene el usuario. */
    public int prestamosActivos(Usuario u) {
        int total = 0;
        for (Prestamo p : contexto.getPrestamosDe(u.getId())) {
            if (p.getEstado() == EstadoPrestamo.ACTIVO) {
                total++;
            }
        }
        return total;
    }

}
