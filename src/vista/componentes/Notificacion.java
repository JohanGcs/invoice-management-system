package vista.componentes;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Aviso flotante ("toast") que aparece en la esquina inferior derecha de la
 * ventana, se desvanece solo y no bloquea el trabajo del usuario.
 */
public final class Notificacion extends JComponent {

    private static final long serialVersionUID = 1L;

    /** Tipos de aviso, cada uno con su color e icono. */
    public enum Tipo {
        /** Operación completada. */
        EXITO(Tema.EXITO, Icono.Tipo.CHECK),
        /** Error que impidió la operación. */
        ERROR(Tema.PELIGRO, Icono.Tipo.ALERTA),
        /** Advertencia. */
        ADVERTENCIA(Tema.ADVERTENCIA, Icono.Tipo.ALERTA),
        /** Información general. */
        INFO(Tema.INFO, Icono.Tipo.INFO);

        private final Color color;
        private final Icono.Tipo icono;

        Tipo(Color color, Icono.Tipo icono) {
            this.color = color;
            this.icono = icono;
        }
    }

    private static final int ANCHO = 360;
    private static final int ALTO = 58;
    private static final int MARGEN = 24;
    private static final int DURACION_MS = 3200;

    private final String mensaje;
    private final Tipo tipo;
    private float opacidad;

    private Notificacion(String mensaje, Tipo tipo) {
        this.mensaje = mensaje;
        this.tipo = tipo;
        setSize(new Dimension(ANCHO, ALTO));
    }

    /**
     * Muestra un aviso sobre la ventana que contiene al componente indicado.
     *
     * @param origen  cualquier componente de la ventana
     * @param mensaje texto del aviso
     * @param tipo    tipo de aviso
     */
    public static void mostrar(java.awt.Component origen, String mensaje, Tipo tipo) {
        JRootPane raiz = SwingUtilities.getRootPane(origen);
        if (raiz == null) {
            return;
        }
        JLayeredPane capas = raiz.getLayeredPane();
        // Solo un aviso a la vez: se retiran los anteriores.
        for (java.awt.Component c : capas.getComponentsInLayer(JLayeredPane.POPUP_LAYER)) {
            if (c instanceof Notificacion) {
                capas.remove(c);
            }
        }
        Notificacion n = new Notificacion(mensaje, tipo);
        n.setLocation(capas.getWidth() - ANCHO - MARGEN, capas.getHeight() - ALTO - MARGEN);
        capas.add(n, JLayeredPane.POPUP_LAYER);
        capas.repaint();
        n.animar(capas);
    }

    private void animar(JLayeredPane capas) {
        long inicio = System.currentTimeMillis();
        Timer t = new Timer(16, null);
        t.addActionListener(e -> {
            long transcurrido = System.currentTimeMillis() - inicio;
            if (transcurrido < 200) {
                opacidad = transcurrido / 200f;
            } else if (transcurrido < DURACION_MS) {
                opacidad = 1f;
            } else if (transcurrido < DURACION_MS + 300) {
                opacidad = 1f - (transcurrido - DURACION_MS) / 300f;
            } else {
                t.stop();
                capas.remove(this);
                capas.repaint();
                return;
            }
            repaint();
        });
        t.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, opacidad))));
        // Sombra y cuerpo.
        g2.setColor(new Color(15, 23, 42, 30));
        g2.fillRoundRect(2, 4, ANCHO - 4, ALTO - 4, 14, 14);
        g2.setColor(Tema.TEXTO);
        g2.fillRoundRect(0, 0, ANCHO - 4, ALTO - 6, 14, 14);
        // Franja de color e icono.
        g2.setColor(tipo.color);
        g2.fillRoundRect(12, 13, 26, 26, 8, 8);
        new Icono(tipo.icono, 16, Color.WHITE).paintIcon(this, g2, 17, 18);
        // Mensaje.
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.fuente(Font.PLAIN, 13f));
        String texto = util.UtilTexto.recortar(mensaje, 46);
        int y = (ALTO - 6 - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
        g2.drawString(texto, 50, y);
        g2.dispose();
    }
}
