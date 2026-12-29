package prueba;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Ejecuta todas las pruebas y termina con código 1 si alguna falla.
 *
 * <p>Uso: {@code java -cp build/classes;build/test prueba.EjecutarPruebas}</p>
 */
public final class EjecutarPruebas {

    /** Prueba con nombre. */
    record Caso(String nombre, Afirmar.Bloque cuerpo) {
    }

    private EjecutarPruebas() {
    }

    /**
     * @param args no se usan
     */
    public static void main(String[] args) {
        // Los avisos esperados de archivos dañados no deben ensuciar la salida.
        Logger.getLogger("").setLevel(Level.SEVERE);

        List<Caso> casos = new ArrayList<>();
        casos.addAll(PruebasModelo.casos());
        casos.addAll(PruebasUtilidades.casos());
        casos.addAll(PruebasPersistencia.casos());
        casos.addAll(PruebasServicios.casos());

        int fallos = 0;
        for (Caso c : casos) {
            try {
                c.cuerpo().ejecutar();
                System.out.println("  OK    " + c.nombre());
            } catch (Throwable t) {
                fallos++;
                System.out.println("  FALLA " + c.nombre() + " -> " + t.getMessage());
            }
        }
        System.out.println();
        System.out.println((casos.size() - fallos) + " de " + casos.size() + " pruebas superadas.");
        if (fallos > 0) {
            System.exit(1);
        }
    }
}
