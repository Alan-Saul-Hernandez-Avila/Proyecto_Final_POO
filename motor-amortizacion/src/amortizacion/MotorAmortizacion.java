/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package amortizacion;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Martin
 */
public class MotorAmortizacion {

    // Sistema francés (cuota fija)
    public double calcularCuota(double monto, int meses, double tasaAnual) {
        if (meses <= 0 || monto <= 0) return 0.0;
        if (tasaAnual == 0) return monto / meses;

        double tasaMensual = (tasaAnual / 100.0) / 12.0;
        return (monto * tasaMensual) / (1 - Math.pow(1 + tasaMensual, -meses));
    }

    public List<CuotaAmortizacion> calcular(double monto, int meses, double tasaAnual) {
        List<CuotaAmortizacion> tabla = new ArrayList<>();
        double cuota = calcularCuota(monto, meses, tasaAnual);
        double tasaMensual = (tasaAnual / 100.0) / 12.0;
        double saldo = monto;

        for (int i = 1; i <= meses; i++) {
            double interes = saldo * tasaMensual;
            double capital = cuota - interes;
            saldo = Math.max(0.0, saldo - capital);

            tabla.add(new CuotaAmortizacion(i, cuota, interes, capital, saldo));
        }
        return tabla;
    }
}