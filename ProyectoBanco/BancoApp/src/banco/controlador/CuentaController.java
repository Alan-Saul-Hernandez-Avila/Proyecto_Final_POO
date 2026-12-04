package banco.controlador;

import banco.datos.BancoContext;
import banco.modelo.Cliente;
import banco.modelo.TipoTransaccion;
import banco.modelo.Transaccion;
import banco.modelo.Usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;

/** Controla las operaciones de caja: depositos, retiros, transferencias e historial. */
public class CuentaController {

    private BancoContext contexto = BancoContext.getInstance();

    /** Deposita dinero y registra la transaccion. Lanza IllegalArgumentException si el monto no es valido. */
    public void depositar(Cliente cliente, double monto) {
        monto = redondear(monto);
        cliente.getCuenta().depositar(monto);
        contexto.agregarTransaccion(new Transaccion(cliente.getId(), TipoTransaccion.DEPOSITO, monto, LocalDateTime.now()));
    }

    /** Retira dinero si alcanza el saldo. Devuelve false si no hay saldo suficiente. */
    public boolean retirar(Cliente cliente, double monto) {
        monto = redondear(monto);
        boolean retirado = cliente.getCuenta().retirar(monto);
        if (retirado) {
            contexto.agregarTransaccion(new Transaccion(cliente.getId(), TipoTransaccion.RETIRO, monto, LocalDateTime.now()));
        }
        return retirado;
    }

    /**
     * Transfiere dinero a otro cliente. Lanza IllegalArgumentException si el destino no existe,
     * es el mismo cliente, el monto no es valido o no alcanza el saldo.
     */
    public void transferir(Cliente origen, String usuarioDestino, double monto) {
        Usuario destino = contexto.buscarUsuario(usuarioDestino.trim());
        if (destino == null || !(destino instanceof Cliente)) {
            throw new IllegalArgumentException("No existe un cliente con ese usuario");
        }
        if (destino == origen) {
            throw new IllegalArgumentException("No puedes transferirte a ti mismo");
        }
        monto = redondear(monto);
        if (!origen.getCuenta().retirar(monto)) {
            throw new IllegalArgumentException("Saldo insuficiente");
        }
        ((Cliente) destino).getCuenta().depositar(monto);

        LocalDateTime ahora = LocalDateTime.now();
        contexto.agregarTransaccion(new Transaccion(origen.getId(), TipoTransaccion.TRANSFERENCIA_ENVIADA, monto, ahora));
        contexto.agregarTransaccion(new Transaccion(destino.getId(), TipoTransaccion.TRANSFERENCIA_RECIBIDA, monto, ahora));
    }

    /** Devuelve las ultimas transacciones del cliente, la mas reciente primero. */
    public ArrayList<Transaccion> obtenerHistorial(Cliente cliente, int cantidad) {
        ArrayList<Transaccion> todas = contexto.getTransaccionesDe(cliente.getId());
        ArrayList<Transaccion> ultimas = new ArrayList<Transaccion>();
        for (int i = todas.size() - 1; i >= 0 && ultimas.size() < cantidad; i--) {
            ultimas.add(todas.get(i));
        }
        return ultimas;
    }

    // Redondea a 2 decimales (centavos)
    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
