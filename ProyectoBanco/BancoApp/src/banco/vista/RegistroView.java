package banco.vista;

import banco.controlador.ClienteController;
import banco.controlador.SistemaController;
import banco.modelo.Cliente;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Ventana de registro publico ("Crear cuenta"). No hace falta ser administrador:
 * cualquier persona se registra como cliente. Solo pide los datos y se los pasa a ClienteController.
 */
public class RegistroView extends JDialog implements ActionListener {

    private JTextField txtNombre = new JTextField();
    private JTextField txtUsuario = new JTextField();
    private JPasswordField txtPassword = new JPasswordField();
    private JPasswordField txtConfirmar = new JPasswordField();
    private JButton btnCrear = Estilo.boton("CREAR CUENTA");
    private JButton btnCancelar = Estilo.botonDorado("CANCELAR");

    private ClienteController controlador = new ClienteController();
    private SistemaController sistema = new SistemaController();
    private Cliente clienteCreado = null; // queda null si la persona cancela

    /** Crea la ventana de registro (modal: bloquea el login mientras esta abierta). */
    public RegistroView(JFrame padre) {
        super(padre, Estilo.NOMBRE_BANCO + " - Crear cuenta", true);
        setLayout(new BorderLayout());

        JPanel titulo = new JPanel(new GridLayout(0, 1));
        titulo.setBackground(Estilo.AZUL);
        titulo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, Estilo.DORADO),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)));
        JLabel t1 = new JLabel("Crea tu cuenta");
        t1.setFont(Estilo.NEGRITA.deriveFont(20f));
        t1.setForeground(Color.WHITE);
        JLabel t2 = new JLabel("Es gratis y solo toma un minuto");
        t2.setForeground(new Color(190, 205, 225));
        titulo.add(t1);
        titulo.add(t2);
        add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        form.add(new JLabel("Nombre completo"));
        Estilo.campo(txtNombre);
        form.add(txtNombre);
        form.add(new JLabel("Usuario"));
        Estilo.campo(txtUsuario);
        form.add(txtUsuario);
        form.add(new JLabel("Contraseña (mínimo 4 caracteres)"));
        Estilo.campo(txtPassword);
        form.add(txtPassword);
        form.add(new JLabel("Repite la contraseña"));
        Estilo.campo(txtConfirmar);
        form.add(txtConfirmar);
        form.add(btnCrear);
        form.add(btnCancelar);
        add(form, BorderLayout.CENTER);

        btnCrear.addActionListener(this);
        btnCancelar.addActionListener(this);
        getRootPane().setDefaultButton(btnCrear); // Enter = Crear cuenta

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(440, 600);
        setResizable(false);
        setLocationRelativeTo(padre);
    }

    /** Devuelve el cliente que se creo, o null si la persona cancelo. */
    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    /** Se ejecuta al hacer clic en "Crear cuenta" o "Cancelar". */
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancelar) {
            dispose();
            return;
        }
        try {
            clienteCreado = controlador.registrarse(
                    txtNombre.getText(),
                    txtUsuario.getText(),
                    new String(txtPassword.getPassword()),
                    new String(txtConfirmar.getPassword()));
            sistema.guardar(); // la cuenta nueva queda guardada en el .csv
            JOptionPane.showMessageDialog(this, "¡Cuenta creada! Bienvenido(a), " + clienteCreado.getNombre());
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtConfirmar.setText("");
        }
    }
}
