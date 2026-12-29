package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import vista.componentes.Tema;

/**
 * Base de las secciones de la ventana principal.
 *
 * <p>Aporta el encabezado común (título, subtítulo y acciones a la derecha) y
 * el ciclo de vida {@link #alMostrar()}, invocado cada vez que el usuario
 * navega a la sección.</p>
 */
public abstract class PanelSeccion extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

    /**
     * @param titulo    título de la sección
     * @param subtitulo descripción breve
     */
    protected PanelSeccion(String titulo, String subtitulo) {
        super(new BorderLayout(0, 20));
        setBackground(Tema.FONDO);
        setBorder(Tema.margen(28, 32, 28, 32));

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Tema.etiqueta(titulo, Tema.fuenteTitulo(), Tema.TEXTO));
        textos.add(javax.swing.Box.createVerticalStrut(4));
        textos.add(Tema.etiqueta(subtitulo, Tema.fuenteNormal(), Tema.TEXTO_SECUNDARIO));
        encabezado.add(textos, BorderLayout.WEST);
        acciones.setOpaque(false);
        encabezado.add(acciones, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);
    }

    /**
     * Añade un componente al área de acciones del encabezado.
     *
     * @param accion botón u otro control
     */
    protected void agregarAccion(JComponent accion) {
        acciones.add(accion);
    }

    /**
     * Coloca el contenido principal de la sección.
     *
     * @param contenido componente central
     */
    protected void setContenido(JComponent contenido) {
        add(contenido, BorderLayout.CENTER);
    }

    /** Se invoca cada vez que la sección se hace visible. */
    public void alMostrar() {
        // Por defecto no hace nada.
    }
}
