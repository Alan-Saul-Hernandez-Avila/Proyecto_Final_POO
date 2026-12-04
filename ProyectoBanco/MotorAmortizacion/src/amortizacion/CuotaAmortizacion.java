package amortizacion;

/**
 * Representa una fila de la tabla de amortizacion (una cuota mensual).
 * Es una clase inmutable y generica: no conoce clientes ni interfaces graficas.
 */
public class CuotaAmortizacion {

    private final int numero;
    private final double cuota;
    private final double interes;
    private final double capital;
    private final double saldoRestante;

    /**
     * Crea una cuota.
     *
     * @param numero        numero de mes (1..n)
     * @param cuota         pago total del mes (capital + interes)
     * @param interes       parte de la cuota que corresponde a interes
     * @param capital       parte de la cuota que abona a la deuda
     * @param saldoRestante deuda pendiente despues de pagar esta cuota
     */
    public CuotaAmortizacion(int numero, double cuota, double interes,
                             double capital, double saldoRestante) {
        this.numero = numero;
        this.cuota = cuota;
        this.interes = interes;
        this.capital = capital;
        this.saldoRestante = saldoRestante;
    }

    /** @return numero de mes de la cuota */
    public int getNumero() { return numero; }

    /** @return pago total del mes */
    public double getCuota() { return cuota; }

    /** @return interes del mes */
    public double getInteres() { return interes; }

    /** @return abono a capital del mes */
    public double getCapital() { return capital; }

    /** @return saldo pendiente despues de esta cuota */
    public double getSaldoRestante() { return saldoRestante; }

    @Override
    public String toString() {
        return String.format("#%d cuota=%.2f interes=%.2f capital=%.2f saldo=%.2f",
                numero, cuota, interes, capital, saldoRestante);
    }
}
