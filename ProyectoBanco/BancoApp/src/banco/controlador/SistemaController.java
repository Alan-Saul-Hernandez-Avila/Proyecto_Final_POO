package banco.controlador;

import banco.datos.RepositorioCsv;

/** Controla la carga y el guardado de los datos. Las vistas le piden cargar o guardar. */
public class SistemaController {

    private RepositorioCsv repositorio = new RepositorioCsv();

    /** Carga los archivos .csv en memoria. Si no existen, el banco inicia vacio. */
    public void iniciar() {
        repositorio.cargar();
    }

    /** Guarda los datos en los .csv. Devuelve true si salio bien. */
    public boolean guardar() {
        return repositorio.guardar();
    }
}
