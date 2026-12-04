package banco.controlador;

import amortizacion.CuotaAmortizacion;
import amortizacion.MotorAmortizacion;
import banco.datos.BancoContext;
import banco.modelo.Cliente;
import banco.modelo.EstadoPrestamo;
import banco.modelo.Prestamo;
import banco.modelo.TipoTransaccion;
import banco.modelo.Transaccion;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Controla los prestamos. Los calculos los hace la libreria propia MotorAmortizacion. */
public class PrestamoController {

    /** Tasa anual fija (en porcentaje) que cobra el banco. */
    public static final double TASA_ANUAL = 12.0;

    /** Plazo maximo en meses. */
    public static final int PLAZO_MAXIMO = 120;

    private MotorAmortizacion motor = new MotorAmortizacion();
    private BancoContext contexto = BancoContext.getInstance();

    /** Calcula la tabla de amortizacion sin crear ningun prestamo (solo simula). */
    public List<CuotaAmortizacion> simular(double monto, int meses) {
        if (meses > PLAZO_MAXIMO) {
            throw new IllegalArgumentException("El plazo máximo es de " + PLAZO_MAXIMO + " meses");
        }
        return motor.calcular(monto, meses, TASA_ANUAL);
    }

    /** Suma los intereses de una tabla (usa la libreria). */
    public double totalIntereses(List<CuotaAmortizacion> tabla) {
        return motor.totalIntereses(tabla);
    }

    /**
     * Acepta el prestamo: suma el dinero a la cuenta, registra la deuda y guarda los datos en el CSV.
     * Lanza IllegalArgumentException si el monto o el plazo no son validos.
     */
    public Prestamo aceptarPrestamo(Cliente cliente, double monto, int meses) {
        monto = Math.round(monto * 100.0) / 100.0;
        simular(monto, meses); // solo para validar los datos

        String id = "P" + (contexto.getTodosLosPrestamos().size() + 1);
        Prestamo prestamo = new Prestamo(id, cliente.getId(), monto, meses, TASA_ANUAL);
        contexto.agregarPrestamo(prestamo);
        cliente.getCuenta().depositar(monto);
        contexto.agregarTransaccion(new Transaccion(cliente.getId(), TipoTransaccion.PRESTAMO, monto, LocalDateTime.now()));

        new SistemaController().guardar(); // la capa de datos escribe los CSV
        return prestamo;
    }

    /** Devuelve los prestamos de un cliente. */
    public ArrayList<Prestamo> obtenerPrestamosDe(Cliente cliente) {
        return contexto.getPrestamosDe(cliente.getId());
    }

    /** Devuelve la tabla de amortizacion de un prestamo que ya existe. */
    public List<CuotaAmortizacion> obtenerTabla(Prestamo p) {
        return motor.calcular(p.getMonto(), p.getPlazoMeses(), p.getTasaAnual());
    }

   /** Devuelve cuanto falta por pagar de un prestamo (0 si ya esta pagado). */
    public double saldoPendiente(Prestamo p) {
        if (p.getEstado() == EstadoPrestamo.PAGADO) {
            return 0;
        }
        List<CuotaAmortizacion> tabla = obtenerTabla(p);
        double totalPagar = 0;
        for (CuotaAmortizacion c : tabla) {
            totalPagar += c.getCuota();
        }
        totalPagar = Math.round(totalPagar * 100.0) / 100.0;

        // Si tiene abonos registrados, resta lo pagado del total; si no, usa el saldo por cuotas
        if (p.getMontoPagado() > 0) {
            return Math.max(0, Math.round((totalPagar - p.getMontoPagado()) * 100.0) / 100.0);
        }
        if (p.getCuotasPagadas() == 0) {
            return totalPagar;
        }
        return tabla.get(p.getCuotasPagadas() - 1).getSaldoRestante();
    }

    /** Devuelve el pago minimo permitido (1 cuota, o el saldo pendiente si queda menos de una cuota). */
    public double pagoMinimo(Prestamo p) {
        double maximo = saldoPendiente(p);
        double cuota = Math.round(obtenerTabla(p).get(0).getCuota() * 100.0) / 100.0;
        return Math.min(cuota, maximo);
    }

    /** Devuelve la deuda activa total de un cliente. */
    public double deudaActiva(Cliente cliente) {
        double total = 0;
        for (Prestamo p : obtenerPrestamosDe(cliente)) {
            total = total + saldoPendiente(p);
        }
        return total;
    }
    /**
     * Paga la siguiente cuota de un préstamo activo descontando el monto de la cuenta del cliente.
     * Devuelve el monto de la cuota pagada.
     */
    /**
     * Abona un monto personalizado al prestamo validando que este entre el minimo y el maximo.
     */
    public double abonarPrestamo(Cliente cliente, Prestamo prestamo, double montoAbono) {
        if (prestamo == null || prestamo.getEstado() == EstadoPrestamo.PAGADO) {
            throw new IllegalStateException("Este préstamo ya está pagado");
        }

        montoAbono = Math.round(montoAbono * 100.0) / 100.0;
        double minimo = pagoMinimo(prestamo);
        double maximo = saldoPendiente(prestamo);

        if (Double.isNaN(montoAbono) || Double.isInfinite(montoAbono) || montoAbono < minimo) {
            throw new IllegalArgumentException(String.format("El abono mínimo es de $%,.2f", minimo));
        }
        if (montoAbono > maximo) {
            throw new IllegalArgumentException(String.format("El abono máximo es de $%,.2f (deuda total)", maximo));
        }

        List<CuotaAmortizacion> tabla = obtenerTabla(prestamo);
        double valorCuota = Math.round(tabla.get(0).getCuota() * 100.0) / 100.0;
        double totalPagar = 0;
        for (CuotaAmortizacion c : tabla) {
            totalPagar += c.getCuota();
        }
        totalPagar = Math.round(totalPagar * 100.0) / 100.0;

        // Si es un prestamo antiguo que ya tenia cuotas pagadas antes de activar abonos libres
        if (prestamo.getMontoPagado() == 0 && prestamo.getCuotasPagadas() > 0) {
            prestamo.setMontoPagado(Math.round((prestamo.getCuotasPagadas() * valorCuota) * 100.0) / 100.0);
        }

        if (!cliente.getCuenta().retirar(montoAbono)) {
            throw new IllegalArgumentException("Saldo insuficiente en tu cuenta");
        }

        prestamo.registrarAbono(montoAbono, valorCuota, totalPagar);
        contexto.agregarTransaccion(new Transaccion(
                cliente.getId(), TipoTransaccion.PAGO_PRESTAMO, montoAbono, LocalDateTime.now()));
        new SistemaController().guardar();
        return montoAbono;
    }

    /** Devuelve los préstamos activos de un cliente. */
    public ArrayList<Prestamo> obtenerPrestamosActivos(Cliente cliente) {
        ArrayList<Prestamo> activos = new ArrayList<Prestamo>();
        for (Prestamo p : obtenerPrestamosDe(cliente)) {
            if (p.getEstado() == EstadoPrestamo.ACTIVO) {
                activos.add(p);
            }
        }
        return activos;
    }
}
