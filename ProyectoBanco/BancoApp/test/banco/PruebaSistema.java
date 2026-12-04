package banco;

import banco.controlador.AdminController;
import banco.controlador.AhorroController;
import banco.controlador.ClienteController;
import banco.controlador.CuentaController;
import banco.controlador.GerenteController;
import banco.controlador.LoginController;
import banco.controlador.PrestamoController;
import banco.controlador.SistemaController;
import banco.datos.BancoContext;
import banco.modelo.Cliente;
import banco.modelo.Prestamo;

/**
 * Prueba por consola (sin ventanas). Ejecutala desde una COPIA de la carpeta banco-app,
 * porque al aceptar un prestamo el programa guarda los CSV de la carpeta "data".
 */
public class PruebaSistema {

    static int fallos = 0;

    static void verificar(boolean condicion, String mensaje) {
        if (condicion) {
            System.out.println("OK: " + mensaje);
        } else {
            System.out.println("FALLO: " + mensaje);
            fallos++;
        }
    }

    public static void main(String[] args) {
        new SistemaController().iniciar();
        BancoContext ctx = BancoContext.getInstance();
        verificar(ctx.getUsuarios().size() >= 5, "se cargaron los usuarios del CSV");

        LoginController login = new LoginController();
        verificar(login.iniciarSesion("ana", "mala") == null, "login con clave incorrecta falla");
        Cliente ana = (Cliente) login.iniciarSesion("ana", "1234");
        verificar(ana != null, "login correcto");

        CuentaController cuentas = new CuentaController();
        double saldo = ana.getCuenta().getSaldo();
        cuentas.depositar(ana, 100);
        verificar(ana.getCuenta().getSaldo() == saldo + 100, "deposito suma al saldo");
        verificar(!cuentas.retirar(ana, 99999999), "retiro mayor al saldo se rechaza");
        verificar(cuentas.retirar(ana, 50), "retiro correcto");

        try {
            cuentas.depositar(ana, -5);
            verificar(false, "monto negativo debe fallar");
        } catch (IllegalArgumentException e) {
            verificar(true, "monto negativo rechazado");
        }

        Cliente luis = (Cliente) ctx.buscarUsuario("luis");
        double saldoLuis = luis.getCuenta().getSaldo();
        cuentas.transferir(ana, "luis", 20);
        verificar(luis.getCuenta().getSaldo() == saldoLuis + 20, "transferencia llega al otro cliente");
        try {
            cuentas.transferir(ana, "ana", 1);
            verificar(false, "transferirse a si mismo debe fallar");
        } catch (IllegalArgumentException e) {
            verificar(true, "transferencia a si mismo rechazada");
        }

        PrestamoController prestamos = new PrestamoController();
        double saldoAntes = ana.getCuenta().getSaldo();
        Prestamo p = prestamos.aceptarPrestamo(ana, 6000, 6);
        verificar(ana.getCuenta().getSaldo() == saldoAntes + 6000, "prestamo se suma al saldo");
        verificar(prestamos.simular(10000, 12).size() == 12, "tabla de amortizacion tiene 12 cuotas");
        verificar(prestamos.deudaActiva(ana) > 0, "la deuda activa se registra");

        GerenteController gerente = new GerenteController();
        gerente.registrarPago(p.getId());
        verificar(p.getCuotasPagadas() == 1, "el gerente registra un pago");

        AdminController admin = new AdminController();
        verificar(admin.listarUsuarios().size() >= 5, "el admin ve a los usuarios");
        verificar(admin.saldoDe(ctx.buscarUsuario("gerente")) == null, "el admin no ve saldo de un gerente");

        ClienteController clientes = new ClienteController();
        Cliente nuevo = clientes.crearCliente("Pedro Ruiz", "pedro", "1111", 500);
        verificar(nuevo.getCuenta().getSaldo() == 500 && ctx.buscarUsuario("pedro") != null, "el admin crea un cliente");
        verificar(login.iniciarSesion("pedro", "1111") != null, "el cliente nuevo puede iniciar sesion");
        try {
            clientes.crearCliente("Otro", "pedro", "x", 0);
            verificar(false, "usuario repetido debe fallar");
        } catch (IllegalArgumentException e) {
            verificar(true, "usuario repetido rechazado");
        }
        try {
            clientes.crearCliente("", "vacio", "x", 0);
            verificar(false, "campo vacio debe fallar");
        } catch (IllegalArgumentException e) {
            verificar(true, "campo vacio rechazado");
        }

        // Registro publico (sin ser admin): siempre CLIENTE y con saldo 0
        Cliente registrado = clientes.registrarse("Sofia Diaz", "sofia", "abcd", "abcd");
        verificar(registrado.getRol().equals("CLIENTE") && registrado.getCuenta().getSaldo() == 0, "el registro publico crea un cliente con saldo 0");
        verificar(login.iniciarSesion("sofia", "abcd") != null, "quien se registra puede iniciar sesion");
        try {
            clientes.registrarse("Otro", "sofia", "abcd", "abcd");
            verificar(false, "registrarse con usuario repetido debe fallar");
        } catch (IllegalArgumentException e) {
            verificar(true, "registro con usuario repetido rechazado");
        }
        try {
            clientes.registrarse("Otro", "nuevo1", "abcd", "abce");
            verificar(false, "contrasenas distintas deben fallar");
        } catch (IllegalArgumentException e) {
            verificar(true, "registro con contrasenas distintas rechazado");
        }
        try {
            clientes.registrarse("Otro", "nuevo2", "123", "123");
            verificar(false, "contrasena corta debe fallar");
        } catch (IllegalArgumentException e) {
            verificar(true, "registro con contrasena corta rechazado");
        }

        verificar(gerente.prestamosActivos() >= 1 && gerente.deudaTotal() > 0, "el gerente ve prestamos activos y deuda por cobrar");
        verificar(admin.totalClientes() >= 4 && admin.totalEnCuentas() > 0, "el admin ve totales de clientes y dinero");

        // Caja de ahorro
        AhorroController ahorro = new AhorroController();
        double cuentaAntes = ana.getCuenta().getSaldo();
        double ahorroAntes = ana.getCajaAhorro().getSaldo();
        ahorro.depositarEnAhorro(ana, 100);
        verificar(ana.getCuenta().getSaldo() == cuentaAntes - 100 && ana.getCajaAhorro().getSaldo() == ahorroAntes + 100,
                "pasar dinero a la caja de ahorro");
        ahorro.retirarDeAhorro(ana, 40);
        verificar(ana.getCajaAhorro().getSaldo() == ahorroAntes + 60, "pasar dinero de la caja a la cuenta");
        try {
            ahorro.depositarEnAhorro(ana, 99999999);
            verificar(false, "ahorrar mas de lo que hay debe fallar");
        } catch (IllegalArgumentException e) {
            verificar(true, "ahorrar sin saldo rechazado");
        }
        try {
            ahorro.retirarDeAhorro(ana, 99999999);
            verificar(false, "sacar mas de lo que hay en ahorro debe fallar");
        } catch (IllegalArgumentException e) {
            verificar(true, "retirar mas de lo que hay en ahorro rechazado");
        }
        double saldoAhorro = ana.getCajaAhorro().getSaldo();
        double intereses = ahorro.pagarIntereses();
        verificar(intereses > 0 && ana.getCajaAhorro().getSaldo() > saldoAhorro, "se pagan intereses a la caja de ahorro");

        // Guardar y volver a cargar: los datos de ahorro deben conservarse
        double ahorroFinal = ana.getCajaAhorro().getSaldo();
        verificar(new SistemaController().guardar(), "guardar en CSV");
        new SistemaController().iniciar();
        Cliente anaRecargada = (Cliente) ctx.buscarUsuario("ana");
        verificar(anaRecargada.getCajaAhorro().getSaldo() == ahorroFinal, "el ahorro se conserva al volver a cargar");
        verificar(ctx.buscarUsuario("pedro") != null, "el cliente creado se conserva al volver a cargar");

        System.out.println(fallos == 0 ? "TODAS LAS PRUEBAS PASARON" : "HAY " + fallos + " FALLOS");
    }
}
