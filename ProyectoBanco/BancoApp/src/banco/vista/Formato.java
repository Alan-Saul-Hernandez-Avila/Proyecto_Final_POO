package banco.vista;

import banco.modelo.TipoTransaccion;

import java.util.Locale;

/** Metodos auxiliares para mostrar y leer numeros en las ventanas. */
public class Formato {

    /** Convierte un numero a texto de dinero, por ejemplo 1500.5 -> $1,500.50 */
    public static String dinero(double valor) {
        return String.format(Locale.US, "$%,.2f", valor);
    }

    /** Devuelve el nombre del tipo de movimiento para mostrarlo en pantalla. */
    public static String nombre(TipoTransaccion tipo) {
        switch (tipo) {
            case DEPOSITO:
                return "Depósito";
            case RETIRO:
                return "Retiro";
            case PRESTAMO:
                return "Préstamo recibido";
            case PAGO_PRESTAMO: 
                return "Pago de cuota de préstamo";
            case TRANSFERENCIA_ENVIADA:
                return "Transferencia enviada";
            case TRANSFERENCIA_RECIBIDA:
                return "Transferencia recibida";
            case AHORRO_DEPOSITO:
                return "Envío a caja de ahorro";
            case AHORRO_RETIRO:
                return "Retiro de caja de ahorro";
            default:
                return "Intereses de ahorro";
        }
    }

    /** Devuelve el monto con signo: "-" si el dinero sale de la cuenta y "+" si entra. */
    public static String conSigno(TipoTransaccion tipo, double monto) {
        if (tipo == TipoTransaccion.RETIRO || tipo == TipoTransaccion.TRANSFERENCIA_ENVIADA
                || tipo == TipoTransaccion.AHORRO_DEPOSITO) {
            return "-" + dinero(monto);
        }
        return "+" + dinero(monto);
    }

    /** Convierte el texto escrito por el usuario a numero. Lanza NumberFormatException si no es un numero. */
    public static double leerNumero(String texto) {
        return Double.parseDouble(texto.trim().replace("$", ""));
    }
}
