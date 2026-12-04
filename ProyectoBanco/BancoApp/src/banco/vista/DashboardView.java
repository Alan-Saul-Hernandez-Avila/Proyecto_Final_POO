package banco.vista;

import banco.controlador.AhorroController;
import banco.controlador.CuentaController;
import banco.controlador.PrestamoController;
import banco.controlador.SistemaController;
import banco.modelo.Cliente;
import banco.modelo.Transaccion;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;

/**
 * Tablero del cliente: muestra su saldo, su caja de ahorro, su deuda y sus movimientos,
 * y tiene el menu de operaciones. Esta ventana solo pide datos y llama a los controladores.
 */
public class DashboardView extends JFrame implements ActionListener {

    private Cliente cliente;
    private CuentaController cuentaController = new CuentaController();
    private AhorroController ahorroController = new AhorroController();
    private PrestamoController prestamoController = new PrestamoController();
    private SistemaController sistema = new SistemaController();

    private JLabel lblSaldo = new JLabel();
    private JLabel lblAhorro = new JLabel();
    private JLabel lblDeuda = new JLabel();
    private DefaultTableModel modeloHistorial = new DefaultTableModel(new String[]{"Fecha", "Movimiento", "Monto"}, 0);
    private JTable tablaHistorial = new JTable(modeloHistorial);

    private JButton btnDepositar = Estilo.botonLateral("Depositar");
    private JButton btnRetirar = Estilo.botonLateral("Retirar");
    private JButton btnTransferir = Estilo.botonLateral("Transferir");
    private JButton btnAhorrar = Estilo.botonLateral("Ahorrar dinero");
    private JButton btnPagarPrestamo = Estilo.botonLateral("Pagar cuota préstamo");
    private JButton btnRetirarAhorro = Estilo.botonLateral("Retirar de ahorro");
    private JButton btnPrestamo = Estilo.botonLateral("Pedir préstamo");
    private JButton btnGuardar = Estilo.botonLateral("Guardar datos");
    private JButton btnSalir = Estilo.botonDorado("Cerrar sesión");

    /** Crea el tablero del cliente que inicio sesion. */
    public DashboardView(Cliente cliente) {
        super(Estilo.NOMBRE_BANCO + " - Mi banca");
        this.cliente = cliente;
        setLayout(new BorderLayout());

        add(Estilo.encabezado("Bienvenido(a), " + cliente.getNombre(), btnSalir), BorderLayout.NORTH);

        // Menu lateral
        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(Estilo.AZUL);
        menu.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));
        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        JLabel lblMenu = new JLabel("OPERACIONES");
        lblMenu.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblMenu.setForeground(Estilo.DORADO);
        botones.add(lblMenu);
        botones.add(btnDepositar);
        botones.add(btnRetirar);
        botones.add(btnTransferir);
        botones.add(btnAhorrar);
        botones.add(btnRetirarAhorro);
        botones.add(btnPrestamo);
        botones.add(btnPagarPrestamo);
        botones.add(btnGuardar);
        menu.add(botones, BorderLayout.NORTH);
        add(menu, BorderLayout.WEST);

        // Centro: tarjetas con los saldos y tabla de movimientos
        JPanel centro = Estilo.fondo(15);
        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 12, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(Estilo.tarjeta("Cuenta - saldo disponible", lblSaldo, Estilo.AZUL_MEDIO));
        tarjetas.add(Estilo.tarjeta("Caja de ahorro (" + AhorroController.TASA_ANUAL + "% anual)", lblAhorro, Estilo.VERDE));
        tarjetas.add(Estilo.tarjeta("Deuda de préstamos", lblDeuda, Estilo.ROJO));
        centro.add(tarjetas, BorderLayout.NORTH);

        JPanel historial = new JPanel(new BorderLayout(0, 6));
        historial.setOpaque(false);
        historial.add(Estilo.seccion("Últimos movimientos"), BorderLayout.NORTH);
        historial.add(Estilo.tabla(tablaHistorial), BorderLayout.CENTER);
        centro.add(historial, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        btnDepositar.addActionListener(this);
        btnRetirar.addActionListener(this);
        btnTransferir.addActionListener(this);
        btnAhorrar.addActionListener(this);
        btnRetirarAhorro.addActionListener(this);
        btnPrestamo.addActionListener(this);
        btnPagarPrestamo.addActionListener(this);
        btnGuardar.addActionListener(this);
        btnSalir.addActionListener(this);

        // Al cerrar la ventana se guardan los datos automaticamente
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                cerrarPrograma();
            }
        });

        setSize(980, 580);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // ocupa toda la pantalla
        actualizar();
    }

    /** Vuelve a leer los saldos, la deuda y el historial y los muestra. */
    public void actualizar() {
        lblSaldo.setText(Formato.dinero(cliente.getCuenta().getSaldo()));
        lblAhorro.setText(Formato.dinero(cliente.getCajaAhorro().getSaldo()));
        lblDeuda.setText(Formato.dinero(prestamoController.deudaActiva(cliente)));

        modeloHistorial.setRowCount(0);
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for (Transaccion t : cuentaController.obtenerHistorial(cliente, 10)) {
            modeloHistorial.addRow(new Object[]{t.getFecha().format(formato), Formato.nombre(t.getTipo()),
                    Formato.conSigno(t.getTipo(), t.getMonto())});
        }
    }

    /** Se ejecuta al hacer clic en cualquier boton. */
    public void actionPerformed(ActionEvent e) {
        Object boton = e.getSource();
        if (boton == btnDepositar) {
            depositar();
        } else if (boton == btnRetirar) {
            retirar();
        } else if (boton == btnTransferir) {
            transferir();
        } else if (boton == btnAhorrar) {
            ahorrar();
        } else if (boton == btnRetirarAhorro) {
            retirarDeAhorro();
        } else if (boton == btnPrestamo) {
            new PrestamoView(this, cliente).setVisible(true); // ventana modal
            actualizar();
        }  else if (boton == btnPagarPrestamo) { 
            pagarCuotaPrestamo();
        }else if (boton == btnGuardar) {
            guardar();
        } else if (boton == btnSalir) {
            cerrarSesion();
        }
    }

    private void depositar() {
        String texto = JOptionPane.showInputDialog(this, "¿Cuánto deseas depositar?");
        if (texto == null) {
            return; // cancelo
        }
        try {
            double monto = Formato.leerNumero(texto);
            cuentaController.depositar(cliente, monto);
            actualizar();
        } catch (NumberFormatException ex) {
            mostrarError("Escribe un número válido, por ejemplo 250.50");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void retirar() {
        String texto = JOptionPane.showInputDialog(this, "¿Cuánto deseas retirar?");
        if (texto == null) {
            return;
        }
        try {
            double monto = Formato.leerNumero(texto);
            if (!confirmar("¿Retirar " + Formato.dinero(monto) + "?")) {
                return;
            }
            if (!cuentaController.retirar(cliente, monto)) {
                mostrarError("Saldo insuficiente");
            }
            actualizar();
        } catch (NumberFormatException ex) {
            mostrarError("Escribe un número válido, por ejemplo 250.50");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void transferir() {
        String destino = JOptionPane.showInputDialog(this, "Usuario que recibe la transferencia:");
        if (destino == null || destino.trim().isEmpty()) {
            return;
        }
        String texto = JOptionPane.showInputDialog(this, "¿Cuánto deseas transferir?");
        if (texto == null) {
            return;
        }
        try {
            double monto = Formato.leerNumero(texto);
            if (!confirmar("¿Transferir " + Formato.dinero(monto) + " a " + destino.trim() + "?")) {
                return;
            }
            cuentaController.transferir(cliente, destino, monto);
            actualizar();
            JOptionPane.showMessageDialog(this, "Transferencia realizada");
        } catch (NumberFormatException ex) {
            mostrarError("Escribe un número válido, por ejemplo 250.50");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void ahorrar() {
        String texto = JOptionPane.showInputDialog(this, "¿Cuánto deseas pasar a tu caja de ahorro?");
        if (texto == null) {
            return;
        }
        try {
            double monto = Formato.leerNumero(texto);
            ahorroController.depositarEnAhorro(cliente, monto);
            actualizar();
        } catch (NumberFormatException ex) {
            mostrarError("Escribe un número válido, por ejemplo 250.50");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void retirarDeAhorro() {
        String texto = JOptionPane.showInputDialog(this, "¿Cuánto deseas pasar de tu caja de ahorro a tu cuenta?");
        if (texto == null) {
            return;
        }
        try {
            double monto = Formato.leerNumero(texto);
            ahorroController.retirarDeAhorro(cliente, monto);
            actualizar();
        } catch (NumberFormatException ex) {
            mostrarError("Escribe un número válido, por ejemplo 250.50");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }
private void pagarCuotaPrestamo() {
        java.util.ArrayList<banco.modelo.Prestamo> activos = prestamoController.obtenerPrestamosActivos(cliente);
        if (activos.isEmpty()) {
            mostrarError("No tienes préstamos activos por pagar");
            return;
        }

        banco.modelo.Prestamo seleccionado = activos.get(0);
        if (activos.size() > 1) {
            String[] opciones = new String[activos.size()];
            for (int i = 0; i < activos.size(); i++) {
                banco.modelo.Prestamo p = activos.get(i);
                opciones[i] = p.getId() + " - Deuda: " + Formato.dinero(prestamoController.saldoPendiente(p));
            }
            String elegido = (String) JOptionPane.showInputDialog(this, "Selecciona el préstamo a abonar:",
                    "Abonar a préstamo", JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
            if (elegido == null) {
                return;
            }
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(elegido)) {
                    seleccionado = activos.get(i);
                    break;
                }
            }
        }

        double minimo = prestamoController.pagoMinimo(seleccionado);
        double maximo = prestamoController.saldoPendiente(seleccionado);

        String mensaje = "Préstamo " + seleccionado.getId()
                + "\nAbono mínimo (1 cuota): " + Formato.dinero(minimo)
                + "\nAbono máximo (liquidar): " + Formato.dinero(maximo)
                + "\n\n¿Cuánto deseas abonar?";

        // Sugiere por defecto el pago mínimo en la caja de texto
        String texto = JOptionPane.showInputDialog(this, mensaje, String.format(java.util.Locale.US, "%.2f", minimo));
        if (texto == null) {
            return;
        }

        try {
            double monto = Formato.leerNumero(texto);
            if (!confirmar("¿Confirmas el abono de " + Formato.dinero(monto) + " al préstamo " + seleccionado.getId() + "?")) {
                return;
            }
            double pagado = prestamoController.abonarPrestamo(cliente, seleccionado, monto);
            actualizar();
            JOptionPane.showMessageDialog(this, "Abono de " + Formato.dinero(pagado) + " realizado correctamente");
        } catch (NumberFormatException ex) {
            mostrarError("Escribe un número válido, por ejemplo 250.50");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }
    private void guardar() {
        if (sistema.guardar()) {
            JOptionPane.showMessageDialog(this, "Datos guardados");
        } else {
            mostrarError("No se pudieron guardar los datos");
        }
    }

    private void cerrarSesion() {
        guardar();
        dispose();
        new LoginView().setVisible(true);
    }

    private void cerrarPrograma() {
        if (!sistema.guardar()) {
            JOptionPane.showMessageDialog(this, "No se pudieron guardar los datos");
        }
        System.exit(0);
    }

    // Pregunta "Si / No" y devuelve true si el usuario elige Si
    private boolean confirmar(String mensaje) {
        int opcion = JOptionPane.showConfirmDialog(this, mensaje, "Confirmar", JOptionPane.YES_NO_OPTION);
        return opcion == JOptionPane.YES_OPTION;
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}

