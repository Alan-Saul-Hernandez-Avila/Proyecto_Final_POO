package banco.vista;

import amortizacion.CuotaAmortizacion;
import banco.controlador.PrestamoController;
import banco.modelo.Cliente;
import banco.modelo.Prestamo;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Ventana para pedir un prestamo: el cliente escribe monto y plazo, simula la tabla
 * de amortizacion (sistema frances) y si quiere acepta el prestamo.
 * Los calculos los hace PrestamoController.
 */
public class PrestamoView extends JDialog implements ActionListener {

    private Cliente cliente;
    private DashboardView dashboard;
    private PrestamoController controlador = new PrestamoController();

    private JTextField txtMonto = new JTextField();
    private JTextField txtMeses = new JTextField();
    private DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"No.", "Cuota", "Interés", "Capital", "Saldo restante"}, 0);
    private JTable tablaAmortizacion = new JTable(modeloTabla);
    private JLabel lblCuota = new JLabel("-");
    private JLabel lblTotal = new JLabel("-");
    private JLabel lblIntereses = new JLabel("-");
    private JButton btnSimular = Estilo.boton("Simular");
    private JButton btnAceptar = Estilo.boton("Aceptar préstamo");

    // Valores de la ultima simulacion (con esos se acepta el prestamo)
    private double montoSimulado;
    private int mesesSimulados;

    /** Crea la ventana de prestamos (es modal: bloquea el tablero mientras esta abierta). */
    public PrestamoView(DashboardView dashboard, Cliente cliente) {
        super(dashboard, "Solicitar préstamo", true);
        this.dashboard = dashboard;
        this.cliente = cliente;
        setLayout(new BorderLayout());

        add(Estilo.encabezado("Solicitud de préstamo personal", null), BorderLayout.NORTH);

        JPanel centro = Estilo.fondo(15);

        // Formulario (blanco)
        JPanel formulario = new JPanel(new GridLayout(2, 3, 12, 6));
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE), BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        formulario.add(new JLabel("Monto solicitado"));
        formulario.add(new JLabel("Plazo (meses, máximo " + PrestamoController.PLAZO_MAXIMO + ")"));
        formulario.add(new JLabel("Tasa anual: " + PrestamoController.TASA_ANUAL + " % (sistema francés)"));
        Estilo.campo(txtMonto);
        Estilo.campo(txtMeses);
        formulario.add(txtMonto);
        formulario.add(txtMeses);
        formulario.add(btnSimular);
        centro.add(formulario, BorderLayout.NORTH);

        centro.add(Estilo.tabla(tablaAmortizacion), BorderLayout.CENTER);

        JPanel abajo = new JPanel(new BorderLayout(0, 10));
        abajo.setOpaque(false);
        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 12, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(Estilo.tarjeta("Cuota mensual", lblCuota, Estilo.AZUL_MEDIO));
        tarjetas.add(Estilo.tarjeta("Total a pagar", lblTotal, Estilo.DORADO));
        tarjetas.add(Estilo.tarjeta("Intereses totales", lblIntereses, Estilo.ROJO));
        abajo.add(tarjetas, BorderLayout.CENTER);
        abajo.add(btnAceptar, BorderLayout.SOUTH);
        centro.add(abajo, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        btnAceptar.setEnabled(false); // se activa despues de simular
        btnSimular.addActionListener(this);
        btnAceptar.addActionListener(this);

        setSize(900, 720);
        setLocationRelativeTo(dashboard);
    }

    /** Muestra la tabla de amortizacion y un resumen de totales. */
    public void mostrarTabla(List<CuotaAmortizacion> cuotas) {
        modeloTabla.setRowCount(0);
        double totalPagar = 0;
        for (CuotaAmortizacion c : cuotas) {
            modeloTabla.addRow(new Object[]{c.getNumero(), Formato.dinero(c.getCuota()), Formato.dinero(c.getInteres()),
                    Formato.dinero(c.getCapital()), Formato.dinero(c.getSaldoRestante())});
            totalPagar = totalPagar + c.getCuota();
        }
        lblCuota.setText(Formato.dinero(cuotas.get(0).getCuota()));
        lblTotal.setText(Formato.dinero(totalPagar));
        lblIntereses.setText(Formato.dinero(controlador.totalIntereses(cuotas)));
    }

    /** Se ejecuta al hacer clic en "Simular" o "Aceptar préstamo". */
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSimular) {
            simular();
        } else if (e.getSource() == btnAceptar) {
            aceptar();
        }
    }

    // Lee los campos y pide la simulacion al controlador. Devuelve false si hubo un error.
    private boolean simular() {
        try {
            double monto = Formato.leerNumero(txtMonto.getText());
            int meses = Integer.parseInt(txtMeses.getText().trim());
            mostrarTabla(controlador.simular(monto, meses));
            montoSimulado = monto;
            mesesSimulados = meses;
            btnAceptar.setEnabled(true);
            return true;
        } catch (NumberFormatException ex) {
            mostrarError("Escribe un monto y un plazo (en meses, número entero) válidos");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
        return false;
    }
    

    private void aceptar() {
        if (!simular()) { // asi la tabla siempre coincide con lo que se acepta
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this, "¿Aceptar un préstamo de " + Formato.dinero(montoSimulado)
                + " a " + mesesSimulados + " meses?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Prestamo p = controlador.aceptarPrestamo(cliente, montoSimulado, mesesSimulados);
            JOptionPane.showMessageDialog(this, "Préstamo " + p.getId() + " aprobado. El dinero ya está en tu cuenta.");
            btnAceptar.setEnabled(false); // evita aceptar el mismo prestamo dos veces
            dashboard.actualizar();
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
