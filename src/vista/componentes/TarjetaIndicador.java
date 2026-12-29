package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Tarjeta de indicador clave (KPI): icono en una burbuja de color, título,
 * valor destacado y una nota inferior.
 */
public class TarjetaIndicador extends PanelTarjeta {

    private static final long serialVersionUID = 1L;

    private final JLabel valor;
    private final JLabel nota;

    /**
     * @param titulo nombre del indicador
     * @param icono  icono representativo
     * @param color  color de acento del indicador
     */
    public TarjetaIndicador(String titulo, Icono.Tipo icono, Color color) {
        super(new BorderLayout(14, 0), 16);

        add(new Burbuja(new Icono(icono, 20, color), color), BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel lblTitulo = Tema.etiqueta(titulo, Tema.fuente(Font.PLAIN, 12.5f), Tema.TEXTO_SECUNDARIO);
        valor = Tema.etiqueta("—", Tema.fuente(Font.BOLD, 21f), Tema.TEXTO);
        nota = Tema.etiqueta(" ", Tema.fuente(Font.PLAIN, 11.5f), Tema.TEXTO_TENUE);
        textos.add(lblTitulo);
        textos.add(javax.swing.Box.createVerticalStrut(2));
        textos.add(valor);
        textos.add(javax.swing.Box.createVerticalStrut(2));
        textos.add(nota);
        add(textos, BorderLayout.CENTER);
    }

    /**
     * Actualiza los textos del indicador.
     *
     * @param nuevoValor valor principal
     * @param nuevaNota  texto secundario
     */
    public void actualizar(String nuevoValor, String nuevaNota) {
        valor.setText(nuevoValor);
        valor.setToolTipText(nuevoValor);
        nota.setText(nuevaNota == null || nuevaNota.isEmpty() ? " " : nuevaNota);
    }

    /** Círculo de color suave con un icono centrado. */
    private static final class Burbuja extends JComponent {

        private static final long serialVersionUID = 1L;
        private static final int LADO = 46;

        private final Icono icono;
        private final Color fondo;

        Burbuja(Icono icono, Color color) {
            this.icono = icono;
            this.fondo = new Color(color.getRed(), color.getGreen(), color.getBlue(), 28);
            setPreferredSize(new Dimension(LADO, LADO));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g.create());
            int y = (getHeight() - LADO) / 2;
            g2.setColor(fondo);
            g2.fillRoundRect(0, y, LADO, LADO, 14, 14);
            icono.paintIcon(this, g2, (LADO - icono.getIconWidth()) / 2, y + (LADO - icono.getIconHeight()) / 2);
            g2.dispose();
        }
    }
}
