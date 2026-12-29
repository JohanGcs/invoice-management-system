package prueba;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Aserciones mínimas para las pruebas, sin dependencias externas.
 */
public final class Afirmar {

    private Afirmar() {
    }

    /** Bloque de código que puede lanzar una excepción. */
    @FunctionalInterface
    public interface Bloque {
        /**
         * @throws Exception cualquier excepción
         */
        void ejecutar() throws Exception;
    }

    /**
     * Verifica que dos valores sean iguales. Los {@link BigDecimal} se comparan
     * por valor numérico, sin tener en cuenta la escala.
     *
     * @param esperado valor esperado
     * @param obtenido valor obtenido
     */
    public static void igual(Object esperado, Object obtenido) {
        boolean iguales = esperado instanceof BigDecimal a && obtenido instanceof BigDecimal b
                ? a.compareTo(b) == 0
                : Objects.equals(esperado, obtenido);
        if (!iguales) {
            throw new AssertionError("Se esperaba <" + esperado + "> pero se obtuvo <" + obtenido + ">");
        }
    }

    /**
     * @param condicion condición que debe cumplirse
     * @param mensaje   descripción del fallo
     */
    public static void verdadero(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    /**
     * Verifica que el bloque lance una excepción del tipo indicado.
     *
     * @param tipo   tipo de excepción esperado
     * @param bloque código a ejecutar
     * @param <T>    tipo de excepción
     * @return la excepción lanzada
     */
    public static <T extends Throwable> T lanza(Class<T> tipo, Bloque bloque) {
        try {
            bloque.ejecutar();
        } catch (Throwable t) {
            if (tipo.isInstance(t)) {
                return tipo.cast(t);
            }
            throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " pero se lanzó " + t, t);
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " y no se lanzó ninguna excepción");
    }

    /**
     * Atajo para crear decimales en las pruebas.
     *
     * @param valor texto del número
     * @return decimal
     */
    public static BigDecimal d(String valor) {
        return new BigDecimal(valor);
    }
}
