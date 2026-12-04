package banco;

import banco.controlador.SistemaController;
import banco.vista.Estilo;
import banco.vista.LoginView;

/** Punto de entrada del programa: aplica el estilo, carga los datos de los .csv y abre el login. */
public class Main {

    /** Arranca la aplicacion. */
    public static void main(String[] args) {
        Estilo.aplicar();

        SistemaController sistema = new SistemaController();
        sistema.iniciar(); // carga los .csv (si no existen, inicia vacio)

        LoginView login = new LoginView();
        login.setVisible(true);
    }
}
