package vista.componentes;

import java.awt.Component;
import javax.swing.JOptionPane;

/**
 * Diálogos modales de confirmación y error con textos en español.
 */
public final class Dialogos {

    private Dialogos() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Pide confirmación al usuario.
     *
     * @param padre   componente sobre el que se centra el diálogo
     * @param titulo  título de la ventana
     * @param mensaje pregunta
     * @param accion  texto del botón de confirmación (p. ej. "Eliminar")
     * @return {@code true} si el usuario confirmó
     */
    public static boolean confirmar(Component padre, String titulo, String mensaje, String accion) {
        Object[] opciones = {accion, "Cancelar"};
        int r = JOptionPane.showOptionDialog(padre, mensaje, titulo, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, new Icono(Icono.Tipo.ALERTA, 32, Tema.ADVERTENCIA),
                opciones, opciones[1]);
        return r == 0;
    }

    /**
     * Muestra un error que el usuario debe leer.
     *
     * @param padre   componente sobre el que se centra el diálogo
     * @param titulo  título de la ventana
     * @param mensaje descripción del error
     */
    public static void error(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.ERROR_MESSAGE,
                new Icono(Icono.Tipo.ALERTA, 32, Tema.PELIGRO));
    }
}
