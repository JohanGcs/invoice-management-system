package persistencia;

/**
 * Error al leer o escribir los datos de la aplicación en disco.
 *
 * <p>Envuelve la {@link java.io.IOException} original para que las capas
 * superiores no dependan de detalles de entrada/salida.</p>
 */
public class ExcepcionPersistencia extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje descripción legible del problema
     * @param causa   excepción original
     */
    public ExcepcionPersistencia(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
