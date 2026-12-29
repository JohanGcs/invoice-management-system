package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Barra de navegación lateral oscura con el logotipo de la aplicación y los
 * accesos a cada sección.
 */
public class BarraLateral extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JPanel menu = new JPanel();
    private final List<Elemento> elementos = new ArrayList<>();
    private final Consumer<String> alSeleccionar;

    /**
     * @param titulo        nombre de la aplicación
     * @param subtitulo     texto bajo el nombre
     * @param alSeleccionar acción invocada con la clave de la sección elegida
     */
    public BarraLateral(String titulo, String subtitulo, Consumer<String> alSeleccionar) {
        super(new BorderLayout());
        this.alSeleccionar = alSeleccionar;
        setBackground(Tema.LATERAL);
        setPreferredSize(new Dimension(236, 0));

        JPanel marca = new JPanel(new BorderLayout(12, 0));
        marca.setOpaque(false);
        marca.setBorder(Tema.margen(24, 20, 28, 16));
        marca.add(new Logotipo(), BorderLayout.WEST);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Tema.etiqueta(titulo, Tema.fuente(Font.BOLD, 16f), Color.WHITE));
        textos.add(Tema.etiqueta(subtitulo, Tema.fuente(Font.PLAIN, 11.5f), new Color(0x94A3B8)));
        marca.add(textos, BorderLayout.CENTER);
        add(marca, BorderLayout.NORTH);

        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(Tema.margen(0, 12, 0, 12));
        add(menu, BorderLayout.CENTER);
    }

    /**
     * Añade un título de grupo al menú.
     *
     * @param texto nombre del grupo
     */
    public void agregarGrupo(String texto) {
        JLabel l = Tema.etiqueta(texto.toUpperCase(), Tema.fuente(Font.BOLD, 10.5f), new Color(0x64748B));
        l.setBorder(Tema.margen(menu.getComponentCount() == 0 ? 0 : 18, 12, 8, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(l);
    }

    /**
     * Añade un acceso al menú.
     *
     * @param clave identificador de la sección
     * @param texto texto visible
     * @param icono icono del acceso
     * @param atajo texto del atajo de teclado (p. ej. "Ctrl+1")
     */
    public void agregar(String clave, String texto, Icono.Tipo icono, String atajo) {
        Elemento e = new Elemento(clave, texto, icono, atajo);
        e.setAlignmentX(LEFT_ALIGNMENT);
        elementos.add(e);
        menu.add(e);
        menu.add(Box.createVerticalStrut(4));
    }

    /**
     * Añade un componente fijo al pie de la barra.
     *
     * @param pie componente a mostrar
     */
    public void setPie(JComponent pie) {
        add(pie, BorderLayout.SOUTH);
    }

    /**
     * Marca como activa la sección indicada (no dispara la acción).
     *
     * @param clave clave de la sección
     */
    public void marcar(String clave) {
        for (Elemento e : elementos) {
            e.activo = e.clave.equals(clave);
            e.repaint();
        }
    }

    /** Logotipo: cuadrado con degradado de marca y el icono de factura. */
    private static final class Logotipo extends JComponent {

        private static final long serialVersionUID = 1L;
        private final Icono icono = new Icono(Icono.Tipo.FACTURA, 20, Color.WHITE);

        Logotipo() {
            setPreferredSize(new Dimension(40, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g.create());
            int y = (getHeight() - 40) / 2;
            g2.setPaint(new GradientPaint(0, y, Tema.PRIMARIO, 40, y + 40, Tema.ACENTO));
            g2.fillRoundRect(0, y, 40, 40, 12, 12);
            icono.paintIcon(this, g2, 10, y + 10);
            g2.dispose();
        }
    }

    /** Acceso individual del menú. */
    private final class Elemento extends JComponent {

        private static final long serialVersionUID = 1L;

        private final String clave;
        private final String texto;
        private final String atajo;
        private final Icono iconoNormal;
        private final Icono iconoActivo;
        private boolean activo;
        private boolean hover;

        Elemento(String clave, String texto, Icono.Tipo icono, String atajo) {
            this.clave = clave;
            this.texto = texto;
            this.atajo = atajo;
            this.iconoNormal = new Icono(icono, 18, Tema.LATERAL_TEXTO);
            this.iconoActivo = new Icono(icono, 18, Color.WHITE);
            setPreferredSize(new Dimension(212, 42));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(atajo == null ? null : texto + " (" + atajo + ")");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    alSeleccionar.accept(clave);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g.create());
            int w = getWidth();
            int h = getHeight();
            if (activo) {
                g2.setPaint(new GradientPaint(0, 0, Tema.PRIMARIO, w, h, Tema.ACENTO));
                g2.fillRoundRect(0, 0, w, h, 12, 12);
            } else if (hover) {
                g2.setColor(Tema.LATERAL_HOVER);
                g2.fillRoundRect(0, 0, w, h, 12, 12);
            }
            Icono icono = activo ? iconoActivo : iconoNormal;
            icono.paintIcon(this, g2, 14, (h - icono.getIconHeight()) / 2);
            g2.setFont(Tema.fuente(activo ? Font.BOLD : Font.PLAIN, 13.5f));
            g2.setColor(activo ? Color.WHITE : Tema.LATERAL_TEXTO);
            int base = (h - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(texto, 44, base);
            if (atajo != null) {
                g2.setFont(Tema.fuente(Font.PLAIN, 10.5f));
                g2.setColor(activo ? new Color(255, 255, 255, 170) : new Color(0x64748B));
                int ancho = g2.getFontMetrics().stringWidth(atajo);
                g2.drawString(atajo, w - ancho - 12, base);
            }
            g2.dispose();
        }
    }
}
