package banco.vista;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Colores, letras y componentes con el aspecto de un banco tradicional (azul marino y dorado).
 * Todas las ventanas usan estos metodos para verse iguales.
 */
public class Estilo {

    public static final String NOMBRE_BANCO = "BANCO HORIZONTE";

    public static final Color AZUL = new Color(0, 45, 98);
    public static final Color AZUL_MEDIO = new Color(0, 94, 184);
    public static final Color AZUL_LATERAL = new Color(18, 72, 132);
    public static final Color DORADO = new Color(200, 155, 40);
    public static final Color VERDE = new Color(30, 130, 76);
    public static final Color ROJO = new Color(176, 58, 46);
    public static final Color FONDO = new Color(238, 242, 247);
    public static final Color BORDE = new Color(208, 215, 224);
    public static final Color TEXTO = new Color(35, 45, 60);
    public static final Color TEXTO_SUAVE = new Color(105, 115, 130);

    public static final Font FUENTE = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font NEGRITA = new Font("SansSerif", Font.BOLD, 14);

    /** Aplica el estilo general. Se llama una sola vez al iniciar el programa. */
    public static void aplicar() {
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            // Metal es igual en todos los sistemas, asi los colores se ven igual en Windows, Mac y Linux
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("No se pudo aplicar el estilo, se usa el predeterminado.");
        }
        UIManager.put("OptionPane.messageFont", FUENTE);
        UIManager.put("OptionPane.buttonFont", FUENTE);
        UIManager.put("Label.font", FUENTE);
        UIManager.put("TextField.font", FUENTE);
        UIManager.put("PasswordField.font", FUENTE);
    }

    /** Boton principal (azul). */
    public static JButton boton(String texto) {
        return crearBoton(texto, AZUL_MEDIO, Color.WHITE);
    }

    /** Boton del menu lateral (azul oscuro, texto alineado a la izquierda). */
    public static JButton botonLateral(String texto) {
        JButton b = crearBoton(texto, AZUL_LATERAL, Color.WHITE);
        b.setHorizontalAlignment(JButton.LEFT);
        return b;
    }

    /** Boton dorado (por ejemplo "Cerrar sesion" en el encabezado). */
    public static JButton botonDorado(String texto) {
        return crearBoton(texto, DORADO, AZUL);
    }

    private static JButton crearBoton(String texto, Color fondo, Color letra) {
        JButton b = new JButton(texto);
        b.setBackground(fondo);
        b.setForeground(letra);
        b.setFont(NEGRITA);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Logo sencillo del banco: un cuadro dorado con las iniciales. */
    public static JLabel logo() {
        JLabel l = new JLabel("BH", JLabel.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 26));
        l.setForeground(AZUL);
        l.setBackground(DORADO);
        l.setOpaque(true);
        l.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        return l;
    }

    /** Devuelve la fecha de hoy, por ejemplo "Fecha: 01/12/2026". */
    public static String fechaHoy() {
        return "Fecha: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    /** Franja azul de arriba con el nombre del banco, un subtitulo y (opcional) un boton a la derecha. */
    public static JPanel encabezado(String subtitulo, JButton botonDerecha) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(AZUL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, DORADO),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        JLabel nombre = new JLabel(NOMBRE_BANCO);
        nombre.setFont(new Font("SansSerif", Font.BOLD, 22));
        nombre.setForeground(Color.WHITE);
        JLabel sub = new JLabel(subtitulo + "   |   " + fechaHoy());
        sub.setFont(FUENTE);
        sub.setForeground(new Color(190, 205, 225));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(nombre);
        textos.add(sub);
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        izquierda.setOpaque(false);
        izquierda.add(logo());
        izquierda.add(textos);
        panel.add(izquierda, BorderLayout.WEST);
        if (botonDerecha != null) {
            panel.add(botonDerecha, BorderLayout.EAST);
        }
        return panel;
    }

    /** Tarjeta blanca con un titulo pequeno y un valor grande (por ejemplo el saldo). */
    public static JPanel tarjeta(String titulo, JLabel valor, Color acento) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 4));
        panel.setBackground(Color.WHITE);
        Border linea = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                BorderFactory.createMatteBorder(4, 0, 0, 0, acento));
        panel.setBorder(BorderFactory.createCompoundBorder(linea, BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(TEXTO_SUAVE);
        valor.setFont(new Font("SansSerif", Font.BOLD, 22));
        valor.setForeground(TEXTO);
        panel.add(lblTitulo);
        panel.add(valor);
        return panel;
    }

    /** Da formato a un campo de texto (borde gris y un poco de espacio interior). */
    public static void campo(JTextField campo) {
        campo.setFont(FUENTE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    /** Titulo de una seccion (texto azul en negrita). */
    public static JLabel seccion(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 16));
        l.setForeground(AZUL);
        return l;
    }

    /** Da formato a una tabla (encabezado azul, solo lectura) y la devuelve dentro de un scroll. */
    public static JScrollPane tabla(JTable tabla) {
        tabla.setFont(FUENTE);
        tabla.setForeground(TEXTO);
        tabla.setRowHeight(30);
        tabla.setGridColor(BORDE);
        tabla.setShowVerticalLines(false);
        tabla.setDefaultRenderer(Object.class, new CeldasTabla());
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(new Color(214, 230, 250));
        tabla.setSelectionForeground(TEXTO);
        tabla.setDefaultEditor(Object.class, null); // celdas de solo lectura
        tabla.getTableHeader().setBackground(AZUL);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(NEGRITA);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setPreferredSize(new Dimension(100, 36));

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    /** Panel de fondo gris claro con un margen alrededor. */
    public static JPanel fondo(int margen) {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(margen, margen, margen, margen));
        return p;
    }
}
