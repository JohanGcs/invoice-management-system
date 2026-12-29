package servicio;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación mínima del patrón Observador.
 *
 * <p>Los servicios avisan a las vistas cuando sus datos cambian, sin conocer
 * qué vistas existen. Un oyente que falla no impide notificar a los demás.</p>
 */
public final class Notificador {

    private static final Logger LOG = Logger.getLogger(Notificador.class.getName());

    private final List<Runnable> oyentes = new CopyOnWriteArrayList<>();

    /**
     * Registra un oyente.
     *
     * @param oyente acción a ejecutar cuando haya cambios
     */
    public void suscribir(Runnable oyente) {
        oyentes.add(oyente);
    }

    /**
     * Elimina un oyente registrado.
     *
     * @param oyente oyente a eliminar
     */
    public void desuscribir(Runnable oyente) {
        oyentes.remove(oyente);
    }

    /** Avisa a todos los oyentes registrados. */
    public void notificar() {
        for (Runnable oyente : oyentes) {
            try {
                oyente.run();
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "Un oyente de cambios falló", e);
            }
        }
    }
}
