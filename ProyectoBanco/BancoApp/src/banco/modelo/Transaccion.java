package banco.modelo;

import java.time.LocalDateTime;

/** Un movimiento de dinero de un cliente (deposito, retiro, prestamo o transferencia). */
public class Transaccion {

    private String idCliente;
    private TipoTransaccion tipo;
    private double monto;
    private LocalDateTime fecha;

    /** Crea una transaccion. */
    public Transaccion(String idCliente, TipoTransaccion tipo, double monto, LocalDateTime fecha) {
        this.idCliente = idCliente;
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = fecha;
    }

    /** Devuelve el id del cliente dueno del movimiento. */
    public String getIdCliente() {
        return idCliente;
    }

    /** Devuelve el tipo de movimiento. */
    public TipoTransaccion getTipo() {
        return tipo;
    }

    /** Devuelve la cantidad de dinero. */
    public double getMonto() {
        return monto;
    }

    /** Devuelve la fecha y hora del movimiento. */
    public LocalDateTime getFecha() {
        return fecha;
    }
}
