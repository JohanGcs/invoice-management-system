package vista.componentes;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Panel blanco con esquinas redondeadas, borde fino y una sombra suave.
 *
 * <p>Reserva un margen exterior para la sombra; el contenido se coloca dentro
 * del área de la tarjeta con el relleno indicado.</p>
 */
public class PanelTarjeta extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Espacio reservado alrededor de la tarjeta para dibujar la sombra. */
    private static final int SOMBRA = 4;

    private Color fondo = Tema.SUPERFICIE;

    /**
     * @param layout  administrador de diseño del contenido
     * @param relleno margen interior en píxeles
     */
    public PanelTarjeta(LayoutManager layout, int relleno) {
        super(layout);
        setOpaque(false);
        int r = relleno + SOMBRA;
        setBorder(new EmptyBorder(r, r, r + 1, r));
    }

    /**
     * Cambia el color de fondo de la tarjeta.
     *
     * @param color nuevo color
     */
    public void setFondo(Color color) {
        this.fondo = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        Insets s = new Insets(SOMBRA, SOMBRA, SOMBRA, SOMBRA);
        int w = getWidth() - s.left - s.right;
        int h = getHeight() - s.top - s.bottom;
        int r = Tema.RADIO_TARJETA;

        // Sombra: varias capas concéntricas casi transparentes.
        for (int i = SOMBRA; i > 0; i--) {
            g2.setColor(new Color(15, 23, 42, 5 + (SOMBRA - i) * 2));
            g2.fillRoundRect(s.left - i, s.top - i + 2, w + i * 2, h + i * 2, r + i * 2, r + i * 2);
        }
        g2.setColor(fondo);
        g2.fillRoundRect(s.left, s.top, w, h, r, r);
        g2.setColor(Tema.BORDE);
        g2.drawRoundRect(s.left, s.top, w - 1, h - 1, r, r);
        g2.dispose();
    }
}
