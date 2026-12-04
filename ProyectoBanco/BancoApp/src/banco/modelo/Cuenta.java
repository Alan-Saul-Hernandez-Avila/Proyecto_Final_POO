package banco.modelo;

/** Cuenta bancaria con saldo. No permite sobregiros. */
public class Cuenta {

    private double saldo;

    /** Crea una cuenta con un saldo inicial. */
    public Cuenta(double saldoInicial) {
        this.saldo = saldoInicial;
    }

    /** Suma dinero a la cuenta. Lanza IllegalArgumentException si el monto no es valido. */
    public void depositar(double monto) {
        validarMonto(monto);
        saldo = redondear(saldo + monto);
    }

    /** Resta dinero si alcanza el saldo. Devuelve false si no hay saldo suficiente. */
    public boolean retirar(double monto) {
        validarMonto(monto);
        if (monto > saldo) {
            return false;
        }
        saldo = redondear(saldo - monto);
        return true;
    }

    /** Devuelve el saldo actual. */
    public double getSaldo() {
        return saldo;
    }

    /** Cambia el saldo directamente (solo se usa al cargar los datos del CSV). */
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    private void validarMonto(double monto) {
        if (Double.isNaN(monto) || Double.isInfinite(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que 0");
        }
    }

    // Se redondea a centavos para evitar numeros como 0.30000000000000004
    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
