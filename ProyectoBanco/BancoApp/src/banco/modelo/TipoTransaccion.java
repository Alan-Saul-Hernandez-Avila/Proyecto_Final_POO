package banco.modelo;

/** Tipos de movimiento que se guardan en el historial. */
public enum TipoTransaccion {
    DEPOSITO,
    RETIRO,
    PRESTAMO,
    PAGO_PRESTAMO,
    TRANSFERENCIA_ENVIADA,
    TRANSFERENCIA_RECIBIDA,
    AHORRO_DEPOSITO,
    AHORRO_RETIRO,
    INTERES_AHORRO
}
