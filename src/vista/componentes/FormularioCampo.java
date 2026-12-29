package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Agrupa una etiqueta, un control de entrada y una ayuda opcional, apilados
 * verticalmente como en los formularios web modernos.
 */
public class FormularioCampo extends JPanel {

    private static final long serialVersionUID = 1L;

    /**
     * @param etiqueta texto de la etiqueta
     * @param control  control de entrada
     * @param ayuda    texto de ayuda bajo el control, o {@code null}
     */
    public FormularioCampo(String etiqueta, JComponent control, String ayuda) {
        super(new BorderLayout(0, 6));
        setOpaque(false);
        JLabel l = Tema.etiqueta(etiqueta, Tema.fuente(Font.BOLD, 12.5f), Tema.TEXTO);
        l.setLabelFor(control);
        add(l, BorderLayout.NORTH);
        add(control, BorderLayout.CENTER);
        if (ayuda != null) {
            add(Tema.etiqueta(ayuda, Tema.fuente(Font.PLAIN, 11.5f), Tema.TEXTO_TENUE), BorderLayout.SOUTH);
        }
        setAlignmentX(LEFT_ALIGNMENT);
        setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, getPreferredSize().height));
    }
}
