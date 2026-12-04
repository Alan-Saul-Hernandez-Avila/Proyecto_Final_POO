package banco.modelo;

/** Prestamo que acepto un cliente. Guarda las condiciones, cuotas y monto abonado. */
public class Prestamo {

    private String id;
    private String idCliente;
    private double monto;
    private int plazoMeses;
    private double tasaAnual;
    private int cuotasPagadas;
    private double montoPagado;
    private EstadoPrestamo estado;

    /** Crea un prestamo nuevo, sin cuotas pagadas. */
    public Prestamo(String id, String idCliente, double monto, int plazoMeses, double tasaAnual) {
        this.id = id;
        this.idCliente = idCliente;
        this.monto = monto;
        this.plazoMeses = plazoMeses;
        this.tasaAnual = tasaAnual;
        this.cuotasPagadas = 0;
        this.montoPagado = 0;
        this.estado = EstadoPrestamo.ACTIVO;
    }

    /** Registra el pago de una cuota completa (usado por el Gerente). */
    public void registrarPago() {
        if (estado == EstadoPrestamo.PAGADO) {
            throw new IllegalStateException("Este prestamo ya esta pagado");
        }
        setCuotasPagadas(cuotasPagadas + 1);
    }

    /** Registra un abono en dinero y actualiza las cuotas cubiertas y el estado. */
    public void registrarAbono(double abono, double valorCuota, double totalPagar) {
        if (estado == EstadoPrestamo.PAGADO) {
            throw new IllegalStateException("Este prestamo ya esta pagado");
        }
        this.montoPagado = Math.round((this.montoPagado + abono) * 100.0) / 100.0;

        // Si ya cubrio el total a pagar (con tolerancia de 1 centavo por redondeos)
        if (this.montoPagado >= totalPagar - 0.01) {
            this.montoPagado = totalPagar;
            this.cuotasPagadas = plazoMeses;
            this.estado = EstadoPrestamo.PAGADO;
        } else {
            int nuevasCuotas = (int) Math.floor((this.montoPagado + 0.01) / valorCuota);
            this.cuotasPagadas = Math.min(nuevasCuotas, plazoMeses);
            this.estado = EstadoPrestamo.ACTIVO;
        }
    }

    /** Cambia las cuotas pagadas y actualiza el estado (se usa tambien al cargar el CSV). */
    public void setCuotasPagadas(int cuotasPagadas) {
        this.cuotasPagadas = cuotasPagadas;
        if (cuotasPagadas >= plazoMeses) {
            estado = EstadoPrestamo.PAGADO;
        } else {
            estado = EstadoPrestamo.ACTIVO;
        }
    }

    public double getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(double montoPagado) {
        this.montoPagado = montoPagado;
    }

    public int getCuotasPendientes() {
        return plazoMeses - cuotasPagadas;
    }

    public String getId() {
        return id;
    }

    public String getIdCliente() {
        return idCliente;
    }

    public double getMonto() {
        return monto;
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }

    public double getTasaAnual() {
        return tasaAnual;
    }

    public int getCuotasPagadas() {
        return cuotasPagadas;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }
}