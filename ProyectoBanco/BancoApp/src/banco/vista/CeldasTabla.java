package banco.vista;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;

/**
 * Define como se dibuja cada celda de las tablas: filas alternadas (blanco y gris claro),
 * montos alineados a la derecha, positivos en verde y negativos en rojo.
 */
public class CeldasTabla extends DefaultTableCellRenderer {

    private static final Color FILA_GRIS = new Color(245, 248, 252);

    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                   boolean foco, int fila, int columna) {
        super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
        String texto = String.valueOf(valor);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        // Alineacion: dinero a la derecha, numeros enteros al centro, el resto a la izquierda
        if (texto.startsWith("$") || texto.startsWith("+$") || texto.startsWith("-$")) {
            setHorizontalAlignment(RIGHT);
        } else if (texto.length() > 0 && Character.isDigit(texto.charAt(0))) {
            setHorizontalAlignment(CENTER);
        } else {
            setHorizontalAlignment(LEFT);
        }

        // Colores (solo si la fila no esta seleccionada)
        if (!seleccionada) {
            if (fila % 2 == 0) {
                setBackground(Color.WHITE);
            } else {
                setBackground(FILA_GRIS);
            }
            setForeground(Estilo.TEXTO);
            if (texto.startsWith("+$") || texto.equals("Pagada") || texto.equals("PAGADO")) {
                setForeground(Estilo.VERDE);
            } else if (texto.startsWith("-$")) {
                setForeground(Estilo.ROJO);
            }
        }
        return this;
    }
}
