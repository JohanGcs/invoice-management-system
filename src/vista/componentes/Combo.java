package vista.componentes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/**
 * Lista desplegable con el mismo aspecto redondeado de {@link CampoTexto}.
 *
 * @param <T> tipo de los elementos
 */
public class Combo<T> extends JComboBox<T> {

    private static final long serialVersionUID = 1L;

    /**
     * @param opciones elementos disponibles (p. ej. {@code MiEnum.values()})
     */
    public Combo(T[] opciones) {
        super(opciones);
        setUI(new UiCombo());
        setFont(Tema.fuenteNormal());
        setForeground(Tema.TEXTO);
        setBackground(Tema.SUPERFICIE);
        setOpaque(false);
        setBorder(new BordeRedondeado(12));
        setPreferredSize(new Dimension(180, Tema.ALTO_CONTROL));
        setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean seleccionado, boolean foco) {
                JLabel l = (JLabel) super.getListCellRendererComponent(lista, valor, indice, seleccionado, false);
                l.setFont(Tema.fuenteNormal());
                if (indice < 0) {
                    // Celda mostrada dentro del propio combo (no en la lista).
                    l.setBorder(BorderFactory.createEmptyBorder());
                    l.setOpaque(false);
                    l.setForeground(Combo.this.isEnabled() ? Tema.TEXTO : Tema.TEXTO_TENUE);
                } else {
                    l.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                    l.setBackground(seleccionado ? Tema.PRIMARIO_SUAVE : Tema.SUPERFICIE);
                    l.setForeground(seleccionado ? Tema.PRIMARIO_OSCURO : Tema.TEXTO);
                }
                return l;
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.setColor(isEnabled() ? Tema.SUPERFICIE : Tema.SUPERFICIE_SUAVE);
        g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, Tema.RADIO_CONTROL, Tema.RADIO_CONTROL);
        g2.dispose();
        super.paintComponent(g);
    }

    /** Interfaz del combo: sin fondo propio y con una flecha minimalista. */
    private static final class UiCombo extends BasicComboBoxUI {

        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Tema.suavizar(g.create());
                    g2.setColor(Tema.TEXTO_SECUNDARIO);
                    g2.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND,
                            java.awt.BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    Path2D p = new Path2D.Double();
                    p.moveTo(cx - 4, cy - 2);
                    p.lineTo(cx, cy + 2);
                    p.lineTo(cx + 4, cy - 2);
                    g2.draw(p);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusable(false);
            b.setPreferredSize(new Dimension(28, 28));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            // El fondo lo dibuja el propio combo.
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
            popup.getList().setSelectionBackground(Tema.PRIMARIO_SUAVE);
            popup.getList().setBackground(Color.WHITE);
            return popup;
        }
    }
}
