package banco.vista;

import amortizacion.CuotaAmortizacion;
import banco.controlador.AhorroController;
import banco.controlador.GerenteController;
import banco.controlador.SistemaController;
import banco.modelo.Gerente;
import banco.modelo.Prestamo;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

/**
 * Ventana del gerente: lista los prestamos de todos los clientes, muestra la tabla de
 * amortizacion del prestamo seleccionado, registra pagos, crea clientes y paga intereses de ahorro.
 */
public class GerenteView extends JFrame implements ActionListener {

    private GerenteController controlador = new GerenteController();
    private AhorroController ahorroController = new AhorroController();
    private SistemaController sistema = new SistemaController();
    private ArrayList<Prestamo> prestamos = new ArrayList<Prestamo>();

    private DefaultTableModel modeloPrestamos = new DefaultTableModel(new String[]{
            "Préstamo", "Cliente", "Monto", "Plazo", "Pagadas", "Pendientes", "Saldo pendiente", "Estado"}, 0);
    private JTable tablaPrestamos = new JTable(modeloPrestamos);
    private DefaultTableModel modeloCuotas = new DefaultTableModel(
            new String[]{"No.", "Cuota", "Interés", "Capital", "Saldo restante", "Pago"}, 0);
    private JTable tablaCuotas = new JTable(modeloCuotas);

    private JLabel lblActivos = new JLabel();
    private JLabel lblPagados = new JLabel();
    private JLabel lblPorCobrar = new JLabel();

    private JButton btnVerTabla = Estilo.boton("Ver tabla de amortización");
    private JButton btnPago = Estilo.boton("Registrar pago de cuota");
    private JButton btnCrear = Estilo.boton("Crear cliente");
    private JButton btnIntereses = Estilo.boton("Pagar intereses de ahorro");
    private JButton btnGuardar = Estilo.boton("Guardar datos");
    private JButton btnSalir = Estilo.botonDorado("Cerrar sesión");

    /** Crea la ventana del gerente. */
    public GerenteView(Gerente gerente) {
        super(Estilo.NOMBRE_BANCO + " - Panel del gerente");
        setLayout(new BorderLayout());
        add(Estilo.encabezado("Gerente: " + gerente.getNombre(), btnSalir), BorderLayout.NORTH);

        JPanel centro = Estilo.fondo(15);
        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 12, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(Estilo.tarjeta("Préstamos activos", lblActivos, Estilo.AZUL_MEDIO));
        tarjetas.add(Estilo.tarjeta("Préstamos pagados", lblPagados, Estilo.VERDE));
        tarjetas.add(Estilo.tarjeta("Total por cobrar", lblPorCobrar, Estilo.ROJO));
        centro.add(tarjetas, BorderLayout.NORTH);

        JPanel tablas = new JPanel(new GridLayout(2, 1, 0, 12));
        tablas.setOpaque(false);
        tablas.add(seccion("Préstamos de los clientes", Estilo.tabla(tablaPrestamos)));
        tablas.add(seccion("Tabla de amortización del préstamo seleccionado", Estilo.tabla(tablaCuotas)));
        centro.add(tablas, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnVerTabla);
        botones.add(btnPago);
        botones.add(btnCrear);
        botones.add(btnIntereses);
        botones.add(btnGuardar);
        centro.add(botones, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        btnVerTabla.addActionListener(this);
        btnPago.addActionListener(this);
        btnCrear.addActionListener(this);
        btnIntereses.addActionListener(this);
        btnGuardar.addActionListener(this);
        btnSalir.addActionListener(this);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                cerrarPrograma();
            }
        });

        setSize(1050, 650);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // ocupa toda la pantalla
        actualizar();
    }

    // Arma un panel con un titulo arriba y el contenido abajo
    private JPanel seccion(String titulo, java.awt.Component contenido) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(Estilo.seccion(titulo), BorderLayout.NORTH);
        p.add(contenido, BorderLayout.CENTER);
        return p;
    }

    /** Vuelve a cargar la lista de prestamos. */
    public void actualizar() {
        prestamos = controlador.listarPrestamos();
        lblActivos.setText(String.valueOf(controlador.prestamosActivos()));
        lblPagados.setText(String.valueOf(controlador.prestamosPagados()));
        lblPorCobrar.setText(Formato.dinero(controlador.deudaTotal()));
        modeloPrestamos.setRowCount(0);
        for (Prestamo p : prestamos) {
            modeloPrestamos.addRow(new Object[]{p.getId(), controlador.nombreCliente(p.getIdCliente()),
                    Formato.dinero(p.getMonto()), p.getPlazoMeses() + " meses", p.getCuotasPagadas(),
                    p.getCuotasPendientes(), Formato.dinero(controlador.saldoPendiente(p)), p.getEstado()});
        }
    }

    /** Se ejecuta al hacer clic en cualquier boton. */
    public void actionPerformed(ActionEvent e) {
        Object boton = e.getSource();
        if (boton == btnVerTabla) {
            verTabla();
        } else if (boton == btnPago) {
            registrarPago();
        } else if (boton == btnCrear) {
            if (DialogoCliente.crear(this)) {
                sistema.guardar();
            }
        } else if (boton == btnIntereses) {
            pagarIntereses();
        } else if (boton == btnGuardar) {
            guardar();
        } else if (boton == btnSalir) {
            guardar();
            dispose();
            new LoginView().setVisible(true);
        }
    }

    // Devuelve el prestamo seleccionado en la tabla, o null (y avisa) si no hay ninguno
    private Prestamo prestamoSeleccionado() {
        int fila = tablaPrestamos.getSelectedRow();
        if (fila < 0 || fila >= prestamos.size()) {
            mostrarError("Primero selecciona un préstamo de la tabla");
            return null;
        }
        return prestamos.get(fila);
    }

    private void verTabla() {
        Prestamo p = prestamoSeleccionado();
        if (p == null) {
            return;
        }
        modeloCuotas.setRowCount(0);
        for (CuotaAmortizacion c : controlador.obtenerTabla(p)) {
            String estadoPago = "Pendiente";
            if (c.getNumero() <= p.getCuotasPagadas()) {
                estadoPago = "Pagada";
            }
            modeloCuotas.addRow(new Object[]{c.getNumero(), Formato.dinero(c.getCuota()), Formato.dinero(c.getInteres()),
                    Formato.dinero(c.getCapital()), Formato.dinero(c.getSaldoRestante()), estadoPago});
        }
    }

    private void registrarPago() {
        Prestamo p = prestamoSeleccionado();
        if (p == null) {
            return;
        }
        try {
            controlador.registrarPago(p.getId());
            int fila = tablaPrestamos.getSelectedRow();
            actualizar();
            tablaPrestamos.setRowSelectionInterval(fila, fila);
            verTabla();
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (IllegalStateException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void pagarIntereses() {
        int opcion = JOptionPane.showConfirmDialog(this, "¿Pagar los intereses del mes a todas las cajas de ahorro ("
                + AhorroController.TASA_ANUAL + "% anual)?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            double total = ahorroController.pagarIntereses();
            sistema.guardar();
            JOptionPane.showMessageDialog(this, "Intereses pagados: " + Formato.dinero(total));
        }
    }

    private void guardar() {
        if (sistema.guardar()) {
            JOptionPane.showMessageDialog(this, "Datos guardados");
        } else {
            mostrarError("No se pudieron guardar los datos");
        }
    }

    private void cerrarPrograma() {
        if (!sistema.guardar()) {
            JOptionPane.showMessageDialog(this, "No se pudieron guardar los datos");
        }
        System.exit(0);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
