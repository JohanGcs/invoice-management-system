package modelo;

/**
 * Señala que un dato no cumple una regla de negocio (nombre vacío, precio
 * negativo, cantidad fuera de rango, etc.).
 *
 * <p>Su mensaje está redactado para mostrarse directamente al usuario.</p>
 */
public class ExcepcionValidacion extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con un mensaje legible para el usuario.
     *
     * @param mensaje descripción del problema
     */
    public ExcepcionValidacion(String mensaje) {
        super(mensaje);
    }
}
