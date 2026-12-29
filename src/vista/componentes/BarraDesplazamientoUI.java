package vista.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Barra de desplazamiento delgada con pulgar redondeado y sin flechas.
 */
public class BarraDesplazamientoUI extends BasicScrollBarUI {

    private static final Color PULGAR = new Color(0xCBD5E1);
    private static final Color PULGAR_ACTIVO = new Color(0x94A3B8);

    @Override
    protected void configureScrollBarColors() {
        trackColor = new Color(0, 0, 0, 0);
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return botonInvisible();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return botonInvisible();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        // Pista transparente: solo se dibuja el pulgar.
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.setColor(isDragging || isThumbRollover() ? PULGAR_ACTIVO : PULGAR);
        int margen = 2;
        int ancho = r.width - margen * 2;
        int alto = r.height - margen * 2;
        int arco = Math.min(ancho, alto);
        g2.fillRoundRect(r.x + margen, r.y + margen, ancho, alto, arco, arco);
        g2.dispose();
    }

    private static JButton botonInvisible() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }
}
