package vista.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.Timer;

/**
 * Botón plano con esquinas redondeadas, transición suave al pasar el ratón e
 * icono vectorial opcional.
 */
public class BotonModerno extends JButton {

    private static final long serialVersionUID = 1L;

    /** Estilos visuales disponibles. */
    public enum Variante {
        /** Acción principal de la pantalla. */
        PRIMARIO,
        /** Acción secundaria con borde. */
        SECUNDARIO,
        /** Acción destructiva. */
        PELIGRO,
        /** Acción discreta sin fondo. */
        FANTASMA,
        /** Acción de confirmación positiva. */
        EXITO
    }

    private final Variante variante;
    private float hover;
    private boolean presionado;
    private final Timer animacion;
    private boolean entrando;

    /**
     * @param texto    texto del botón (puede ser vacío si solo lleva icono)
     * @param icono    icono, o {@code null}
     * @param variante estilo visual
     */
    public BotonModerno(String texto, Icono.Tipo icono, Variante variante) {
        super(texto);
        this.variante = variante;
        setFont(Tema.fuente(Font.BOLD, 13f));
        setForeground(colorTexto());
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setIconTextGap(8);
        setMargin(new java.awt.Insets(0, 16, 0, 16));
        if (icono != null) {
            setIcon(new Icono(icono, 16, colorTexto()));
            setDisabledIcon(new Icono(icono, 16, Tema.TEXTO_TENUE));
        }
        boolean soloIcono = texto == null || texto.isEmpty();
        Dimension preferida = getPreferredSize();
        int ancho = soloIcono ? Tema.ALTO_CONTROL : Math.max(preferida.width + 12, 96);
        setPreferredSize(new Dimension(ancho, Tema.ALTO_CONTROL));

        // Interpolación de 0 a 1 del estado "hover" en ~120 ms.
        animacion = new Timer(15, e -> {
            hover += entrando ? 0.15f : -0.15f;
            if (hover >= 1f || hover <= 0f) {
                hover = Math.max(0f, Math.min(1f, hover));
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                entrando = true;
                animacion.restart();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                entrando = false;
                presionado = false;
                animacion.restart();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                presionado = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                presionado = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        int w = getWidth();
        int h = getHeight();
        int r = Tema.RADIO_CONTROL;
        Color fondo = colorFondo();
        if (fondo != null) {
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, w - 1, h - 1, r, r);
        }
        if (variante == Variante.SECUNDARIO) {
            g2.setColor(isEnabled() ? Tema.mezclar(Tema.BORDE, Tema.BORDE_FOCO, hover) : Tema.BORDE);
            g2.drawRoundRect(0, 0, w - 1, h - 1, r, r);
        }
        if (isFocusOwner()) {
            g2.setColor(new Color(Tema.PRIMARIO.getRed(), Tema.PRIMARIO.getGreen(), Tema.PRIMARIO.getBlue(), 90));
            g2.drawRoundRect(1, 1, w - 3, h - 3, r, r);
        }
        g2.dispose();
        setForeground(isEnabled() ? colorTexto() : Tema.TEXTO_TENUE);
        super.paintComponent(g);
    }

    private Color colorFondo() {
        if (!isEnabled()) {
            return variante == Variante.FANTASMA ? null : new Color(0xF1F5F9);
        }
        float h = presionado ? 1f : hover;
        return switch (variante) {
            case PRIMARIO -> Tema.mezclar(Tema.PRIMARIO, Tema.PRIMARIO_OSCURO, h);
            case PELIGRO -> Tema.mezclar(Tema.PELIGRO, new Color(0xDC2626), h);
            case EXITO -> Tema.mezclar(Tema.EXITO, new Color(0x059669), h);
            case SECUNDARIO -> Tema.mezclar(Tema.SUPERFICIE, Tema.SUPERFICIE_SUAVE, h);
            case FANTASMA -> h <= 0f ? null : Tema.mezclar(new Color(0, 0, 0, 0), Tema.PRIMARIO_SUAVE, h);
        };
    }

    private Color colorTexto() {
        return switch (variante) {
            case PRIMARIO, PELIGRO, EXITO -> Color.WHITE;
            case SECUNDARIO -> Tema.TEXTO;
            case FANTASMA -> Tema.PRIMARIO;
        };
    }
}
