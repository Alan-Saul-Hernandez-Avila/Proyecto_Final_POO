package banco.vista;

import banco.controlador.AdminController;
import banco.controlador.AhorroController;
import banco.controlador.SistemaController;
import banco.modelo.Administrador;
import banco.modelo.Usuario;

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

/** Ventana del administrador: resumen de los usuarios, creacion de clientes y pago de intereses de ahorro. */
public class AdminView extends JFrame implements ActionListener {

    private AdminController controlador = new AdminController();
    private AhorroController ahorroController = new AhorroController();
    private SistemaController sistema = new SistemaController();

    private DefaultTableModel modeloUsuarios = new DefaultTableModel(
            new String[]{"ID", "Usuario", "Nombre", "Rol", "Cuenta", "Caja de ahorro", "Préstamos activos"}, 0);
    private JTable tablaUsuarios = new JTable(modeloUsuarios);

    private JLabel lblClientes = new JLabel();
    private JLabel lblCuentas = new JLabel();
    private JLabel lblAhorros = new JLabel();

    private JButton btnCrear = Estilo.boton("Crear cliente");
    private JButton btnIntereses = Estilo.boton("Pagar intereses de ahorro");
    private JButton btnGuardar = Estilo.boton("Guardar datos");
    private JButton btnSalir = Estilo.botonDorado("Cerrar sesión");

    /** Crea la ventana del administrador. */
    public AdminView(Administrador admin) {
        super(Estilo.NOMBRE_BANCO + " - Panel del administrador");
        setLayout(new BorderLayout());
        add(Estilo.encabezado("Administrador: " + admin.getNombre(), btnSalir), BorderLayout.NORTH);

        JPanel centro = Estilo.fondo(15);
        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 12, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(Estilo.tarjeta("Clientes del banco", lblClientes, Estilo.AZUL_MEDIO));
        tarjetas.add(Estilo.tarjeta("Dinero en cuentas", lblCuentas, Estilo.DORADO));
        tarjetas.add(Estilo.tarjeta("Dinero en cajas de ahorro", lblAhorros, Estilo.VERDE));
        centro.add(tarjetas, BorderLayout.NORTH);

        JPanel tabla = new JPanel(new BorderLayout(0, 6));
        tabla.setOpaque(false);
        tabla.add(Estilo.seccion("Usuarios del banco (resumen)"), BorderLayout.NORTH);
        tabla.add(Estilo.tabla(tablaUsuarios), BorderLayout.CENTER);
        centro.add(tabla, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnCrear);
        botones.add(btnIntereses);
        botones.add(btnGuardar);
        centro.add(botones, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        btnCrear.addActionListener(this);
        btnIntereses.addActionListener(this);
        btnGuardar.addActionListener(this);
        btnSalir.addActionListener(this);

        // Al cerrar la ventana se guardan los datos automaticamente
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                cerrarPrograma();
            }
        });

        setSize(950, 520);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // ocupa toda la pantalla
        cargarUsuarios();
    }

    // Vuelve a llenar la tabla con el resumen de los usuarios (sin contrasenas)
    private void cargarUsuarios() {
        lblClientes.setText(String.valueOf(controlador.totalClientes()));
        lblCuentas.setText(Formato.dinero(controlador.totalEnCuentas()));
        lblAhorros.setText(Formato.dinero(controlador.totalEnAhorro()));
        modeloUsuarios.setRowCount(0);
        for (Usuario u : controlador.listarUsuarios()) {
            Double saldo = controlador.saldoDe(u);
            Double ahorro = controlador.ahorroDe(u);
            String textoSaldo = "-";
            String textoAhorro = "-";
            if (saldo != null) {
                textoSaldo = Formato.dinero(saldo);
                textoAhorro = Formato.dinero(ahorro);
            }
            modeloUsuarios.addRow(new Object[]{u.getId(), u.getUsuario(), u.getNombre(), u.getRol(),
                    textoSaldo, textoAhorro, controlador.prestamosActivos(u)});
        }
    }

    /** Se ejecuta al hacer clic en un boton. */
    public void actionPerformed(ActionEvent e) {
        Object boton = e.getSource();
        if (boton == btnCrear) {
            if (DialogoCliente.crear(this)) {
                sistema.guardar();
                cargarUsuarios();
            }
        } else if (boton == btnIntereses) {
            pagarIntereses();
        } else if (boton == btnGuardar) {
            if (sistema.guardar()) {
                JOptionPane.showMessageDialog(this, "Datos guardados");
            } else {
                JOptionPane.showMessageDialog(this, "No se pudieron guardar los datos", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (boton == btnSalir) {
            sistema.guardar();
            dispose();
            new LoginView().setVisible(true);
        }
    }

    private void pagarIntereses() {
        int opcion = JOptionPane.showConfirmDialog(this, "¿Pagar los intereses del mes a todas las cajas de ahorro ("
                + AhorroController.TASA_ANUAL + "% anual)?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            double total = ahorroController.pagarIntereses();
            sistema.guardar();
            cargarUsuarios();
            JOptionPane.showMessageDialog(this, "Intereses pagados: " + Formato.dinero(total));
        }
    }

    private void cerrarPrograma() {
        if (!sistema.guardar()) {
            JOptionPane.showMessageDialog(this, "No se pudieron guardar los datos");
        }
        System.exit(0);
    }
}
