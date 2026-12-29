package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Selector numérico de cantidad con botones − y +. Solo admite dígitos y
 * mantiene el valor entre un mínimo y un máximo.
 */
public class SelectorCantidad extends JPanel {

    private static final long serialVersionUID = 1L;

    private final int minimo;
    private final int maximo;
    private final CampoTexto campo = new CampoTexto(null, null);

    /**
     * @param minimo valor mínimo permitido
     * @param maximo valor máximo permitido
     */
    public SelectorCantidad(int minimo, int maximo) {
        super(new BorderLayout(6, 0));
        this.minimo = minimo;
        this.maximo = maximo;
        setOpaque(false);

        BotonModerno menos = new BotonModerno("", Icono.Tipo.MENOS, BotonModerno.Variante.SECUNDARIO);
        BotonModerno mas = new BotonModerno("", Icono.Tipo.AGREGAR, BotonModerno.Variante.SECUNDARIO);
        menos.setToolTipText("Disminuir");
        mas.setToolTipText("Aumentar");
        menos.addActionListener(e -> setValor(getValor() - 1));
        mas.addActionListener(e -> setValor(getValor() + 1));

        campo.setHorizontalAlignment(SwingConstants.CENTER);
        campo.setFont(Tema.fuente(Font.BOLD, 13f));
        campo.setPreferredSize(new Dimension(64, Tema.ALTO_CONTROL));
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new SoloDigitos(String.valueOf(maximo).length()));
        campo.setText(String.valueOf(minimo));

        add(menos, BorderLayout.WEST);
        add(campo, BorderLayout.CENTER);
        add(mas, BorderLayout.EAST);
    }

    /** @return valor actual, ajustado al rango permitido */
    public int getValor() {
        try {
            return Math.max(minimo, Math.min(maximo, Integer.parseInt(campo.getText().trim())));
        } catch (NumberFormatException e) {
            return minimo;
        }
    }

    /** @param valor nuevo valor (se ajusta al rango permitido) */
    public void setValor(int valor) {
        campo.setText(String.valueOf(Math.max(minimo, Math.min(maximo, valor))));
    }

    /** @return campo de texto interno (para registrar atajos de teclado) */
    public CampoTexto getCampo() {
        return campo;
    }

    /** Filtro que solo deja escribir dígitos, hasta una longitud máxima. */
    private static final class SoloDigitos extends DocumentFilter {

        private final int largoMaximo;

        SoloDigitos(int largoMaximo) {
            this.largoMaximo = largoMaximo;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, texto, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int largo, String texto, AttributeSet attr)
                throws BadLocationException {
            String limpio = texto == null ? "" : texto.replaceAll("\\D", "");
            int disponible = largoMaximo - (fb.getDocument().getLength() - largo);
            if (limpio.length() > disponible) {
                limpio = limpio.substring(0, Math.max(0, disponible));
            }
            fb.replace(offset, largo, limpio, attr);
        }
    }
}
