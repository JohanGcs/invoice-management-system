package vista.componentes;

import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Mensaje centrado que se muestra en lugar de una lista o tabla vacía.
 */
public class EstadoVacio extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel titulo;
    private final JLabel detalle;

    /**
     * @param icono   icono ilustrativo
     * @param titulo  mensaje principal
     * @param detalle sugerencia para el usuario
     */
    public EstadoVacio(Icono.Tipo icono, String titulo, String detalle) {
        super(new GridBagLayout());
        setOpaque(false);
        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));

        JLabel lblIcono = new JLabel(new Icono(icono, 44, Tema.mezclar(Tema.TEXTO_TENUE, Tema.SUPERFICIE, 0.3f)));
        this.titulo = Tema.etiqueta(titulo, Tema.fuente(Font.BOLD, 15f), Tema.TEXTO);
        this.detalle = Tema.etiqueta(detalle, Tema.fuentePequena(), Tema.TEXTO_SECUNDARIO);
        for (JLabel l : new JLabel[]{lblIcono, this.titulo, this.detalle}) {
            l.setAlignmentX(CENTER_ALIGNMENT);
        }
        caja.add(lblIcono);
        caja.add(javax.swing.Box.createVerticalStrut(12));
        caja.add(this.titulo);
        caja.add(javax.swing.Box.createVerticalStrut(4));
        caja.add(this.detalle);
        add(caja);
    }

    /**
     * Cambia los textos mostrados.
     *
     * @param nuevoTitulo  mensaje principal
     * @param nuevoDetalle sugerencia
     */
    public void setTextos(String nuevoTitulo, String nuevoDetalle) {
        titulo.setText(nuevoTitulo);
        detalle.setText(nuevoDetalle);
    }
}
