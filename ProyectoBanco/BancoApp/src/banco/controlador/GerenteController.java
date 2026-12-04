package banco.controlador;

import amortizacion.CuotaAmortizacion;
import banco.datos.BancoContext;
import banco.modelo.Cliente;
import banco.modelo.EstadoPrestamo;
import banco.modelo.Prestamo;

import java.util.ArrayList;
import java.util.List;

/** Controla lo que hace el gerente: ver los prestamos de todos y registrar pagos. */
public class GerenteController {

    private BancoContext contexto = BancoContext.getInstance();
    private PrestamoController prestamos = new PrestamoController();

    /** Devuelve todos los prestamos del banco. */
    public ArrayList<Prestamo> listarPrestamos() {
        return contexto.getTodosLosPrestamos();
    }

    /**
     * Registra el pago de una cuota. Lanza IllegalArgumentException si no existe el prestamo
     * e IllegalStateException si ya estaba pagado.
     */
    public void registrarPago(String idPrestamo) {
        for (Prestamo p : listarPrestamos()) {
            if (p.getId().equals(idPrestamo)) {
                p.registrarPago();
                return;
            }
        }
        throw new IllegalArgumentException("No existe el prestamo " + idPrestamo);
    }

    /** Devuelve la tabla de amortizacion de un prestamo. */
    public List<CuotaAmortizacion> obtenerTabla(Prestamo p) {
        return prestamos.obtenerTabla(p);
    }

    /** Devuelve cuanto falta por pagar de un prestamo. */
    public double saldoPendiente(Prestamo p) {
        return prestamos.saldoPendiente(p);
    }

    /** Devuelve cuantos prestamos estan activos. */
    public int prestamosActivos() {
        int total = 0;
        for (Prestamo p : listarPrestamos()) {
            if (p.getEstado() == EstadoPrestamo.ACTIVO) {
                total++;
            }
        }
        return total;
    }

    /** Devuelve cuantos prestamos ya estan pagados. */
    public int prestamosPagados() {
        return listarPrestamos().size() - prestamosActivos();
    }

    /** Devuelve cuanto dinero falta por cobrar en total. */
    public double deudaTotal() {
        double total = 0;
        for (Prestamo p : listarPrestamos()) {
            total = total + saldoPendiente(p);
        }
        return total;
    }

    /** Devuelve el nombre del cliente dueno del prestamo (o su id si no se encuentra). */
    public String nombreCliente(String idCliente) {
        Cliente c = contexto.buscarClientePorId(idCliente);
        if (c == null) {
            return idCliente;
        }
        return c.getNombre();
    }
}
