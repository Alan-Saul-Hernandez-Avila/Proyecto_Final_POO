package banco.controlador;

import banco.datos.BancoContext;
import banco.modelo.Cliente;
import banco.modelo.TipoTransaccion;
import banco.modelo.Transaccion;
import banco.modelo.Usuario;

import java.time.LocalDateTime;

/** Controla la caja de ahorro: pasar dinero a la caja, sacarlo y pagar los intereses del mes. */
public class AhorroController {

    /** Tasa anual (en porcentaje) que paga la caja de ahorro. */
    public static final double TASA_ANUAL = 3.0;

    private BancoContext contexto = BancoContext.getInstance();

    /** Pasa dinero de la cuenta a la caja de ahorro. Lanza IllegalArgumentException si no es posible. */
    public void depositarEnAhorro(Cliente cliente, double monto) {
        monto = redondear(monto);
        if (!cliente.getCuenta().retirar(monto)) {
            throw new IllegalArgumentException("Saldo insuficiente en tu cuenta");
        }
        cliente.getCajaAhorro().depositar(monto);
        contexto.agregarTransaccion(new Transaccion(cliente.getId(), TipoTransaccion.AHORRO_DEPOSITO, monto, LocalDateTime.now()));
    }

    /** Pasa dinero de la caja de ahorro a la cuenta. Lanza IllegalArgumentException si no es posible. */
    public void retirarDeAhorro(Cliente cliente, double monto) {
        monto = redondear(monto);
        if (!cliente.getCajaAhorro().retirar(monto)) {
            throw new IllegalArgumentException("Saldo insuficiente en tu caja de ahorro");
        }
        cliente.getCuenta().depositar(monto);
        contexto.agregarTransaccion(new Transaccion(cliente.getId(), TipoTransaccion.AHORRO_RETIRO, monto, LocalDateTime.now()));
    }

    /**
     * Paga los intereses de un mes a la caja de ahorro de todos los clientes
     * (saldo x tasa anual / 12). Devuelve el total pagado.
     */
    public double pagarIntereses() {
        double total = 0;
        for (Usuario u : contexto.getUsuarios()) {
            if (u instanceof Cliente) {
                Cliente c = (Cliente) u;
                double interes = redondear(c.getCajaAhorro().getSaldo() * TASA_ANUAL / 100 / 12);
                if (interes > 0) {
                    c.getCajaAhorro().depositar(interes);
                    contexto.agregarTransaccion(new Transaccion(c.getId(), TipoTransaccion.INTERES_AHORRO, interes, LocalDateTime.now()));
                    total = total + interes;
                }
            }
        }
        return redondear(total);
    }

    // Redondea a 2 decimales (centavos)
    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
