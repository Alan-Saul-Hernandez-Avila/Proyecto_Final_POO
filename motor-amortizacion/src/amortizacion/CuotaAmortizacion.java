/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package amortizacion;

/**
 *
 * @author Martin
 */
public class CuotaAmortizacion {
    private final int numero;
    private final double cuota;
    private final double interes;
    private final double capital;
    private final double saldoRestante;

    public CuotaAmortizacion(int numero, double cuota, double interes, double capital, double saldoRestante) {
        this.numero = numero;
        this.cuota = cuota;
        this.interes = interes;
        this.capital = capital;
        this.saldoRestante = saldoRestante;
    }

    public int getNumero() { return numero; }
    public double getCuota() { return cuota; }
    public double getInteres() { return interes; }
    public double getCapital() { return capital; }
    public double getSaldoRestante() { return saldoRestante; }
}