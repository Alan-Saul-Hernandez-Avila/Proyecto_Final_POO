package banco.datos;

import banco.modelo.Administrador;
import banco.modelo.Cliente;
import banco.modelo.Cuenta;
import banco.modelo.Gerente;
import banco.modelo.Prestamo;
import banco.modelo.TipoTransaccion;
import banco.modelo.Transaccion;
import banco.modelo.Usuario;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Lee y escribe los archivos .csv (texto separado por comas). Es la unica clase que toca archivos.
 * Archivos: clientes.csv, cuentas.csv, transacciones.csv y prestamos.csv.
 * La primera linea de cada archivo es el encabezado.
 */
public class RepositorioCsv {

    private String carpeta;

    /** Crea un repositorio que usa la carpeta "data" (la busca en el directorio actual y en las carpetas cercanas). */
    public RepositorioCsv() {
        this(buscarCarpeta());
    }

    // Busca la carpeta "data". Si no la encuentra, usa "data" (se creara al guardar).
    private static String buscarCarpeta() {
        String[] opciones = {"data", "../data", "BancoApp/data"};
        for (String opcion : opciones) {
            if (new File(opcion).exists()) {
                return opcion;
            }
        }
        return "data";
    }

    /** Crea un repositorio que usa la carpeta indicada. */
    public RepositorioCsv(String carpeta) {
        this.carpeta = carpeta;
    }

    /**
     * Lee los archivos y llena la memoria. Si un archivo no existe, esa parte queda vacia.
     * Las lineas mal escritas se ignoran. Este metodo no lanza errores.
     */
    public void cargar() {
        BancoContext ctx = BancoContext.getInstance();
        ctx.limpiar();

        // 1. Usuarios
        for (String[] f : leerArchivo("clientes.csv")) {
            try {
                String rol = f[4];
                if (rol.equals("GERENTE")) {
                    ctx.agregarUsuario(new Gerente(f[0], f[1], f[2], f[3]));
                } else if (rol.equals("ADMIN")) {
                    ctx.agregarUsuario(new Administrador(f[0], f[1], f[2], f[3]));
                } else {
                    ctx.agregarUsuario(new Cliente(f[0], f[1], f[2], f[3], new Cuenta(0)));
                }
            } catch (Exception e) {
                System.out.println("Linea invalida en clientes.csv: " + f[0]);
            }
        }

        // 2. Saldos de las cuentas
        for (String[] f : leerArchivo("cuentas.csv")) {
            try {
                Cliente c = ctx.buscarClientePorId(f[0]);
                if (c != null) {
                    c.getCuenta().setSaldo(Double.parseDouble(f[1]));
                    if (f.length > 2) { // la columna de ahorro puede no existir en archivos viejos
                        c.getCajaAhorro().setSaldo(Double.parseDouble(f[2]));
                    }
                }
            } catch (Exception e) {
                System.out.println("Linea invalida en cuentas.csv: " + f[0]);
            }
        }

        // 3. Transacciones
        for (String[] f : leerArchivo("transacciones.csv")) {
            try {
                TipoTransaccion tipo = TipoTransaccion.valueOf(f[1]);
                double monto = Double.parseDouble(f[2]);
                LocalDateTime fecha = LocalDateTime.parse(f[3]);
                ctx.agregarTransaccion(new Transaccion(f[0], tipo, monto, fecha));
            } catch (Exception e) {
                System.out.println("Linea invalida en transacciones.csv: " + f[0]);
            }
        }

        // 4. Prestamos
        for (String[] f : leerArchivo("prestamos.csv")) {
            try {
                double monto = Double.parseDouble(f[2]);
                int plazo = Integer.parseInt(f[3]);
                double tasa = Double.parseDouble(f[4]);
                Prestamo p = new Prestamo(f[0], f[1], monto, plazo, tasa);
                p.setCuotasPagadas(Integer.parseInt(f[5]));
                ctx.agregarPrestamo(p);
                if (f.length > 7) {
                p.setMontoPagado(Double.parseDouble(f[7]));
                }
            } catch (Exception e) {
                System.out.println("Linea invalida en prestamos.csv: " + f[0]);
            }
        }
    }

    /**
     * Escribe en los archivos todo lo que hay en memoria. Crea la carpeta si no existe.
     * Devuelve true si se guardo bien y false si hubo un error.
     */
    public boolean guardar() {
        BancoContext ctx = BancoContext.getInstance();
        try {
            new File(carpeta).mkdirs();

            ArrayList<String> clientes = new ArrayList<String>();
            ArrayList<String> cuentas = new ArrayList<String>();
            clientes.add("id,usuario,password,nombre,rol");
            cuentas.add("idCliente,saldo,ahorro");
            for (Usuario u : ctx.getUsuarios()) {
                clientes.add(u.getId() + "," + limpiar(u.getUsuario()) + "," + limpiar(u.getPassword())
                        + "," + limpiar(u.getNombre()) + "," + u.getRol());
                if (u instanceof Cliente) {
                    Cliente c = (Cliente) u;
                    cuentas.add(c.getId() + "," + c.getCuenta().getSaldo() + "," + c.getCajaAhorro().getSaldo());
                }
            }

            ArrayList<String> transacciones = new ArrayList<String>();
            transacciones.add("idCliente,tipo,monto,fecha");
            for (Transaccion t : ctx.getTransacciones()) {
                transacciones.add(t.getIdCliente() + "," + t.getTipo() + "," + t.getMonto() + "," + t.getFecha());
            }

            ArrayList<String> prestamos = new ArrayList<String>();
            prestamos.add("id,idCliente,monto,plazo,tasa,cuotasPagadas,estado,montoPagado");
for (Prestamo p : ctx.getTodosLosPrestamos()) {
    prestamos.add(p.getId() + "," + p.getIdCliente() + "," + p.getMonto() + "," + p.getPlazoMeses()
            + "," + p.getTasaAnual() + "," + p.getCuotasPagadas() + "," + p.getEstado() + "," + p.getMontoPagado());
}

            escribirArchivo("clientes.csv", clientes);
            escribirArchivo("cuentas.csv", cuentas);
            escribirArchivo("transacciones.csv", transacciones);
            escribirArchivo("prestamos.csv", prestamos);
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar los datos: " + e.getMessage());
            return false;
        }
    }

    // Lee un archivo y separa cada linea por comas. Se salta el encabezado.
    // Si el archivo no existe devuelve una lista vacia (sin error).
    private ArrayList<String[]> leerArchivo(String nombre) {
        ArrayList<String[]> filas = new ArrayList<String[]>();
        File archivo = new File(carpeta, nombre);
        if (!archivo.exists()) {
            return filas;
        }
        try {
            Scanner lector = new Scanner(archivo);
            if (lector.hasNextLine()) {
                lector.nextLine(); // encabezado
            }
            while (lector.hasNextLine()) {
                String linea = lector.nextLine().trim();
                if (!linea.isEmpty()) {
                    filas.add(linea.split(",", -1));
                }
            }
            lector.close();
        } catch (FileNotFoundException e) {
            System.out.println("No se pudo leer " + nombre);
        }
        return filas;
    }

    // Escribe las lineas en un archivo (reemplaza lo que habia).
    private void escribirArchivo(String nombre, ArrayList<String> lineas) throws IOException {
        PrintWriter escritor = new PrintWriter(new FileWriter(new File(carpeta, nombre)));
        for (String linea : lineas) {
            escritor.println(linea);
        }
        escritor.close();
        if (escritor.checkError()) {
            throw new IOException("No se pudo escribir " + nombre);
        }
    }

    // Quita las comas de un texto para no romper el formato CSV
    private String limpiar(String texto) {
        return texto.replace(",", " ");
    }
}
