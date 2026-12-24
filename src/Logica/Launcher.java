package Logica;

import GUI.InicioGUI;
import javax.swing.SwingUtilities;

/*
 * Programa: Launcher del módulo de facturación
 * Autor: Garavito Hormaza Johan Camilo
 * Fecha: 02/05/2026
 *
 * Clase que contiene el punto de entrada (main) de la aplicación de
 * facturación. Lanza la interfaz en el hilo de eventos de Swing.
 */
public class Launcher {
    public static void main(String[] args) {
        // Iniciar la interfaz en el Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            InicioGUI inicio = new InicioGUI();
            inicio.setVisible(true);
        });
    }
}
