package banco.controlador;

import banco.datos.BancoContext;
import banco.modelo.Cliente;
import banco.modelo.Cuenta;

/** Controla el alta de clientes nuevos. Lo usan tanto el administrador como el gerente. */
public class ClienteController {

    private BancoContext contexto = BancoContext.getInstance();

    /**
     * Crea un cliente nuevo con su cuenta. Lanza IllegalArgumentException si algun dato no es valido
     * (campos vacios, comas, usuario repetido o saldo negativo).
     */
    public Cliente crearCliente(String nombre, String usuario, String password, double saldoInicial) {
        nombre = nombre.trim();
        usuario = usuario.trim();
        password = password.trim();

        if (nombre.isEmpty() || usuario.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Todos los campos son obligatorios");
        }
        if (nombre.contains(",") || usuario.contains(",") || password.contains(",")) {
            throw new IllegalArgumentException("No se permiten comas en los datos");
        }
        if (contexto.buscarUsuario(usuario) != null) {
            throw new IllegalArgumentException("Ese usuario ya existe");
        }
        if (Double.isNaN(saldoInicial) || Double.isInfinite(saldoInicial) || saldoInicial < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo");
        }

        // El id es "C" + un numero que no este repetido
        int numero = 1;
        while (contexto.buscarClientePorId("C" + numero) != null) {
            numero++;
        }
        double saldo = Math.round(saldoInicial * 100.0) / 100.0;
        Cliente nuevo = new Cliente("C" + numero, usuario, password, nombre, new Cuenta(saldo));
        contexto.agregarUsuario(nuevo);
        return nuevo;
    }

    /**
     * Registro publico (sin ser administrador ni gerente): cualquier persona crea su propia cuenta.
     * Siempre se crea como CLIENTE y con saldo inicial 0, para que nadie pueda darse dinero al registrarse.
     * Lanza IllegalArgumentException si algun dato no es valido.
     */
    public Cliente registrarse(String nombre, String usuario, String password, String confirmacion) {
        if (password == null || confirmacion == null || !password.trim().equals(confirmacion.trim())) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }
        if (password.trim().length() < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres");
        }
        return crearCliente(nombre, usuario, password, 0);
    }
}
