package vista.componentes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import util.Formato;

/**
 * Renderizador de celdas con márgenes cómodos, filas alternas y formato
 * automático de importes.
 *
 * <p>Los valores {@link BigDecimal} se muestran como moneda. Se puede
 * configurar la alineación, el peso de la fuente y un color de texto.</p>
 */
public class RenderizadorCelda extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    private final boolean negrita;
    private final Color color;

    /**
     * @param alineacion alineación horizontal ({@link SwingConstants})
     */
    public RenderizadorCelda(int alineacion) {
        this(alineacion, false, null);
    }

    /**
     * @param alineacion alineación horizontal ({@link SwingConstants})
     * @param negrita    si el texto se dibuja en negrita
     * @param color      color del texto, o {@code null} para el color por defecto
     */
    public RenderizadorCelda(int alineacion, boolean negrita, Color color) {
        this.negrita = negrita;
        this.color = color;
        setHorizontalAlignment(alineacion);
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                   boolean foco, int fila, int columna) {
        Object mostrado;
        if (valor instanceof BigDecimal importe) {
            mostrado = Formato.moneda(importe);
        } else if (valor instanceof LocalDateTime fecha) {
            mostrado = Formato.fechaHora(fecha);
        } else {
            mostrado = valor;
        }
        JLabel l = (JLabel) super.getTableCellRendererComponent(tabla, mostrado, seleccionada, false, fila, columna);
        l.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        l.setFont(negrita ? Tema.fuente(Font.BOLD, 13f) : Tema.fuenteNormal());
        if (seleccionada) {
            l.setBackground(Tema.FILA_SELECCION);
            l.setForeground(Tema.TEXTO);
        } else {
            l.setBackground(fila % 2 == 0 ? Tema.SUPERFICIE : Tema.FILA_ALTERNA);
            l.setForeground(color != null ? color : Tema.TEXTO);
        }
        return l;
    }
}
