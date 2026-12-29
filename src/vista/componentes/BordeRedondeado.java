package vista.componentes;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import javax.swing.border.AbstractBorder;

/**
 * Borde redondeado para campos de entrada. Cambia de color cuando el
 * componente tiene el foco o cuando se marca como inválido.
 */
public class BordeRedondeado extends AbstractBorder {

    private static final long serialVersionUID = 1L;

    /** Propiedad de cliente que, con valor {@code true}, pinta el borde de error. */
    public static final String PROPIEDAD_ERROR = "campo.error";

    private final Insets relleno;

    /**
     * @param izquierda relleno izquierdo (deja sitio para un icono)
     */
    public BordeRedondeado(int izquierda) {
        this.relleno = new Insets(8, izquierda, 8, 12);
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = Tema.suavizar(g.create());
        boolean error = Boolean.TRUE.equals(((javax.swing.JComponent) c).getClientProperty(PROPIEDAD_ERROR));
        boolean foco = c.isFocusOwner();
        int r = Tema.RADIO_CONTROL;
        if (foco || error) {
            // Halo exterior de enfoque.
            java.awt.Color base = error ? Tema.PELIGRO : Tema.PRIMARIO;
            g2.setColor(new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), 40));
            g2.setStroke(new java.awt.BasicStroke(3f));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, r, r);
        }
        g2.setStroke(new java.awt.BasicStroke(1f));
        g2.setColor(error ? Tema.PELIGRO : foco ? Tema.BORDE_FOCO : Tema.BORDE);
        g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, r, r);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(relleno.top, relleno.left, relleno.bottom, relleno.right);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(relleno.top, relleno.left, relleno.bottom, relleno.right);
        return insets;
    }
}
