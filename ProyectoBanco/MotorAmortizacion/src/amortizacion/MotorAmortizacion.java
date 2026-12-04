package amortizacion;

import java.util.ArrayList;
import java.util.List;

/**
 * Motor de amortizacion por el metodo frances (cuota fija).
 * <p>
 * Es un resolvedor matematico generico: no depende de java.awt, javax.swing,
 * javafx ni de ninguna clase de negocio (Cliente, Prestamo, etc.).
 * </p>
 */
public class MotorAmortizacion {

    /**
     * Calcula la cuota mensual fija.
     * <pre>cuota = monto * r / (1 - (1 + r)^-n)   con r = tasaAnual / 12 / 100</pre>
     * Si la tasa es 0, la cuota es monto / meses.
     *
     * @param monto     capital prestado (&gt; 0)
     * @param meses     plazo en meses (&gt;= 1)
     * @param tasaAnual tasa de interes anual en porcentaje (&gt;= 0), ej. 12.0
     * @return cuota mensual sin redondear
     * @throws IllegalArgumentException si algun parametro es invalido
     */
    public double calcularCuota(double monto, int meses, double tasaAnual) {
        validar(monto, meses, tasaAnual);
        double r = tasaAnual / 12.0 / 100.0;
        if (r == 0) {
            return monto / meses;
        }
        return monto * r / (1 - Math.pow(1 + r, -meses));
    }

    /**
     * Genera la tabla de amortizacion completa.
     * Los valores se redondean a 2 decimales y la ultima cuota se ajusta
     * para que el saldo final sea exactamente 0.
     *
     * @param monto     capital prestado (&gt; 0)
     * @param meses     plazo en meses (&gt;= 1)
     * @param tasaAnual tasa de interes anual en porcentaje (&gt;= 0)
     * @return lista de cuotas, una por mes
     * @throws IllegalArgumentException si algun parametro es invalido
     */
    public List<CuotaAmortizacion> calcular(double monto, int meses, double tasaAnual) {
        double cuotaFija = calcularCuota(monto, meses, tasaAnual);
        double r = tasaAnual / 12.0 / 100.0;
        double saldo = monto;
        List<CuotaAmortizacion> tabla = new ArrayList<>();

        for (int i = 1; i <= meses; i++) {
            double interes = saldo * r;
            double capital = cuotaFija - interes;
            double cuota = cuotaFija;
            if (i == meses) {              // ultima cuota: cierra el saldo en 0
                capital = saldo;
                cuota = capital + interes;
            }
            saldo -= capital;
            if (i == meses || saldo < 0) {
                saldo = 0;
            }
            tabla.add(new CuotaAmortizacion(i, redondear(cuota), redondear(interes),
                    redondear(capital), redondear(saldo)));
        }
        return tabla;
    }

    /**
     * Suma el interes total de una tabla de amortizacion.
     *
     * @param tabla tabla generada por {@link #calcular(double, int, double)}
     * @return interes total pagado
     */
    public double totalIntereses(List<CuotaAmortizacion> tabla) {
        double total = 0;
        for (CuotaAmortizacion c : tabla) {
            total += c.getInteres();
        }
        return redondear(total);
    }

    private void validar(double monto, int meses, double tasaAnual) {
        if (!(monto > 0) || Double.isInfinite(monto)) {
            throw new IllegalArgumentException("El monto debe ser mayor que 0");
        }
        if (meses < 1) {
            throw new IllegalArgumentException("El plazo debe ser de al menos 1 mes");
        }
        if (!(tasaAnual >= 0) || Double.isInfinite(tasaAnual)) {
            throw new IllegalArgumentException("La tasa no puede ser negativa");
        }
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
