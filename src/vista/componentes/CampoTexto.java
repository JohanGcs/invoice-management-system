package vista.componentes;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Campo de texto con esquinas redondeadas, texto indicativo (placeholder),
 * icono opcional a la izquierda, límite de longitud y estado de error.
 */
public class CampoTexto extends JTextField {

    private static final long serialVersionUID = 1L;

    private final String indicacion;
    private final Icono icono;

    /**
     * @param indicacion texto gris mostrado mientras el campo está vacío
     * @param icono      icono a la izquierda, o {@code null}
     */
    public CampoTexto(String indicacion, Icono.Tipo icono) {
        this.indicacion = indicacion;
        this.icono = icono == null ? null : new Icono(icono, 16, Tema.TEXTO_TENUE);
        setFont(Tema.fuenteNormal());
        setForeground(Tema.TEXTO);
        setCaretColor(Tema.PRIMARIO);
        setBackground(Tema.SUPERFICIE);
        setOpaque(false);
        setBorder(new BordeRedondeado(icono == null ? 12 : 36));
        setPreferredSize(new Dimension(200, Tema.ALTO_CONTROL));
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
        // Al escribir se quita automáticamente la marca de error.
        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                setError(false);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                setError(false);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // Sin cambios de texto.
            }
        });
    }

    /**
     * Limita la cantidad de caracteres que se pueden escribir.
     *
     * @param maximo longitud máxima
     * @return este mismo campo, para encadenar llamadas
     */
    public CampoTexto conLimite(int maximo) {
        ((AbstractDocument) getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attr)
                    throws BadLocationException {
                replace(fb, offset, 0, texto, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int largo, String texto, AttributeSet attr)
                    throws BadLocationException {
                String nuevo = texto == null ? "" : texto;
                int disponible = maximo - (fb.getDocument().getLength() - largo);
                if (disponible <= 0) {
                    return;
                }
                fb.replace(offset, largo, nuevo.length() > disponible ? nuevo.substring(0, disponible) : nuevo, attr);
            }
        });
        return this;
    }

    /**
     * Marca o desmarca el campo como inválido (borde rojo).
     *
     * @param error {@code true} para resaltar el error
     */
    public void setError(boolean error) {
        putClientProperty(BordeRedondeado.PROPIEDAD_ERROR, error);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.setColor(isEnabled() ? getBackground() : Tema.SUPERFICIE_SUAVE);
        g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, Tema.RADIO_CONTROL, Tema.RADIO_CONTROL);
        if (icono != null) {
            icono.paintIcon(this, g2, 12, (getHeight() - icono.getIconHeight()) / 2);
        }
        g2.dispose();
        super.paintComponent(g);
        if (getText().isEmpty() && indicacion != null) {
            Graphics2D gp = Tema.suavizar(g.create());
            Insets in = getInsets();
            gp.setColor(Tema.TEXTO_TENUE);
            gp.setFont(getFont());
            int y = (getHeight() - gp.getFontMetrics().getHeight()) / 2 + gp.getFontMetrics().getAscent();
            gp.drawString(indicacion, in.left, y);
            gp.dispose();
        }
    }
}
