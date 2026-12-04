package amortizacion;

import java.util.List;

/** Pruebas manuales del motor (ejecutar con main, sin JUnit). */
public class PruebaMotor {

    public static void main(String[] args) {
        MotorAmortizacion motor = new MotorAmortizacion();

        // Caso 1: 12000 a 12 meses al 12% anual -> cuota ~1066.19
        List<CuotaAmortizacion> t = motor.calcular(12000, 12, 12);
        verificar(t.size() == 12, "12 cuotas");
        verificar(Math.abs(t.get(0).getCuota() - 1066.19) < 0.01, "cuota ~1066.19");
        verificar(Math.abs(t.get(0).getInteres() - 120.00) < 0.01, "interes mes 1 = 120");
        verificar(t.get(11).getSaldoRestante() == 0.0, "saldo final 0");

        // Caso 2: tasa 0
        List<CuotaAmortizacion> t0 = motor.calcular(1200, 12, 0);
        verificar(t0.get(0).getCuota() == 100.0, "tasa 0 -> cuota 100");
        verificar(t0.get(0).getInteres() == 0.0, "tasa 0 -> interes 0");

        // Caso 3: parametros invalidos
        try {
            motor.calcular(-5, 12, 10);
            verificar(false, "debio lanzar excepcion");
        } catch (IllegalArgumentException e) {
            verificar(true, "monto negativo rechazado");
        }

        t.forEach(System.out::println);
        System.out.println("TODAS LAS PRUEBAS PASARON");
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("FALLO: " + mensaje);
        }
        System.out.println("OK: " + mensaje);
    }
}
