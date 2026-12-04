package banco.vista;

import banco.controlador.LoginController;
import banco.modelo.Administrador;
import banco.modelo.Cliente;
import banco.modelo.Gerente;
import banco.modelo.Usuario;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Ventana de inicio de sesion. Solo pide los datos y se los pasa a LoginController. */
public class LoginView extends JFrame implements ActionListener {

    private JTextField txtUsuario = new JTextField();
    private JPasswordField txtPassword = new JPasswordField();
    private JButton btnIngresar = Estilo.boton("INGRESAR");
    private JButton btnRegistro = new JButton("¿No tienes cuenta? Crear cuenta");
    private LoginController controlador = new LoginController();

    /** Crea la ventana de login. */
    public LoginView() {
        super(Estilo.NOMBRE_BANCO + " - Banca en línea");
        setLayout(new GridLayout(1, 2));

        // Lado izquierdo: la marca del banco
        JPanel izquierda = new JPanel(new GridLayout(4, 1));
        izquierda.setBackground(Estilo.AZUL);
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 30));
        logo.setOpaque(false);
        logo.add(Estilo.logo());
        izquierda.add(logo);
        izquierda.add(etiqueta(Estilo.NOMBRE_BANCO, new Font("SansSerif", Font.BOLD, 26), Color.WHITE));
        izquierda.add(etiqueta("Tu dinero, siempre seguro", new Font("SansSerif", Font.ITALIC, 15), Estilo.DORADO));
        izquierda.add(etiqueta("Banca en línea", Estilo.FUENTE, new Color(190, 205, 225)));
        add(izquierda);

        // Lado derecho: formulario
        JPanel derecha = new JPanel(new GridLayout(0, 1, 0, 6));
        derecha.setBackground(Color.WHITE);
        derecha.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        derecha.add(Estilo.seccion("Iniciar sesión"));
        derecha.add(new JLabel("Usuario"));
        Estilo.campo(txtUsuario);
        derecha.add(txtUsuario);
        derecha.add(new JLabel("Contraseña"));
        Estilo.campo(txtPassword);
        derecha.add(txtPassword);
        derecha.add(btnIngresar);

        // Boton tipo "enlace" para registrarse sin necesidad de ser administrador
        btnRegistro.setFont(Estilo.NEGRITA);
        btnRegistro.setForeground(Estilo.AZUL_MEDIO);
        btnRegistro.setContentAreaFilled(false);
        btnRegistro.setBorderPainted(false);
        btnRegistro.setFocusPainted(false);
        btnRegistro.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        derecha.add(btnRegistro);
        add(derecha);

        btnIngresar.addActionListener(this);
        btnRegistro.addActionListener(this);
        getRootPane().setDefaultButton(btnIngresar); // Enter = Ingresar

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 440);
        setLocationRelativeTo(null);
    }

    private JLabel etiqueta(String texto, Font fuente, Color color) {
        JLabel l = new JLabel(texto, JLabel.CENTER);
        l.setFont(fuente);
        l.setForeground(color);
        return l;
    }

    /** Se ejecuta al hacer clic en "Ingresar". */
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRegistro) {
            registrar();
            return;
        }
        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());

        Usuario u = controlador.iniciarSesion(usuario, password);
        if (u == null) {
            mostrarError("Usuario o contraseña incorrectos");
            return;
        }

        dispose(); // cierra el login y abre la ventana segun el rol
        if (u instanceof Cliente) {
            new DashboardView((Cliente) u).setVisible(true);
        } else if (u instanceof Gerente) {
            new GerenteView((Gerente) u).setVisible(true);
        } else if (u instanceof Administrador) {
            new AdminView((Administrador) u).setVisible(true);
        }
    }

    /** Abre la ventana "Crear cuenta". Si se registra, entra directo a su panel (como en Mercado Pago). */
    private void registrar() {
        RegistroView registro = new RegistroView(this);
        registro.setVisible(true); // modal: espera hasta que se cierre
        Cliente nuevo = registro.getClienteCreado();
        if (nuevo != null) {
            dispose();
            new DashboardView(nuevo).setVisible(true);
        }
    }

    /** Muestra un mensaje de error y limpia la contraseña. */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        txtPassword.setText("");
    }
}
