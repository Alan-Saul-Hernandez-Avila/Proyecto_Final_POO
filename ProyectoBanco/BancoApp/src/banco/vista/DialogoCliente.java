package banco.vista;

import banco.controlador.ClienteController;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

/** Pide los datos de un cliente nuevo y lo crea. Lo usan las ventanas del administrador y del gerente. */
public class DialogoCliente {

    /** Muestra los cuadros de dialogo. Devuelve true si el cliente se creo correctamente. */
    public static boolean crear(JFrame ventana) {
        String nombre = JOptionPane.showInputDialog(ventana, "Nombre completo del cliente:");
        if (nombre == null) {
            return false; // cancelo
        }
        String usuario = JOptionPane.showInputDialog(ventana, "Nombre de usuario:");
        if (usuario == null) {
            return false;
        }
        String password = JOptionPane.showInputDialog(ventana, "Contraseña:");
        if (password == null) {
            return false;
        }
        String saldoTexto = JOptionPane.showInputDialog(ventana, "Saldo inicial (0 si no tiene):", "0");
        if (saldoTexto == null) {
            return false;
        }

        try {
            new ClienteController().crearCliente(nombre, usuario, password, Formato.leerNumero(saldoTexto));
            JOptionPane.showMessageDialog(ventana, "Cliente creado correctamente");
            return true;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(ventana, "El saldo debe ser un número válido", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(ventana, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
}
