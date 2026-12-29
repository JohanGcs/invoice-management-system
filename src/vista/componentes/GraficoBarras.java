package vista.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import util.UtilTexto;

/**
 * Gráfico de barras horizontales para rankings cortos (p. ej. productos más
 * vendidos). Cada barra muestra una etiqueta, un valor y una nota.
 */
public class GraficoBarras extends JComponent {

    private static final long serialVersionUID = 1L;

    /**
     * Dato de una barra.
     *
     * @param etiqueta nombre mostrado
     * @param valor    magnitud de la barra (no negativa)
     * @param texto    texto mostrado a la derecha (p. ej. "12 und.")
     */
    public record Barra(String etiqueta, double valor, String texto) {
    }

    private static final int ALTO_BARRA = 50;

    private List<Barra> barras = new ArrayList<>();

    /** Crea un gráfico vacío. */
    public GraficoBarras() {
        setOpaque(false);
    }

    /**
     * Reemplaza los datos del gráfico.
     *
     * @param nuevas barras a mostrar
     */
    public void setBarras(List<Barra> nuevas) {
        this.barras = List.copyOf(nuevas);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(320, Math.max(1, barras.size()) * ALTO_BARRA);
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (barras.isEmpty()) {
            return;
        }
        Graphics2D g2 = Tema.suavizar(g.create());
        double maximo = barras.stream().mapToDouble(Barra::valor).max().orElse(1);
        int ancho = getWidth();
        Font fEtiqueta = Tema.fuente(Font.PLAIN, 13f);
        Font fValor = Tema.fuente(Font.BOLD, 12.5f);
        for (int i = 0; i < barras.size(); i++) {
            Barra b = barras.get(i);
            int y = i * ALTO_BARRA;

            g2.setFont(fValor);
            FontMetrics mv = g2.getFontMetrics();
            int anchoValor = mv.stringWidth(b.texto());
            g2.setColor(Tema.TEXTO);
            g2.drawString(b.texto(), ancho - anchoValor, y + 16);

            g2.setFont(fEtiqueta);
            g2.setColor(Tema.TEXTO);
            g2.drawString(UtilTexto.recortar(b.etiqueta(), 40), 0, y + 16);

            int yBarra = y + 26;
            g2.setColor(new Color(0xEEF2F7));
            g2.fillRoundRect(0, yBarra, ancho, 8, 8, 8);
            int largo = maximo <= 0 ? 0 : (int) Math.max(8, Math.round(ancho * (b.valor() / maximo)));
            g2.setPaint(new GradientPaint(0, 0, Tema.PRIMARIO, Math.max(1, largo), 0, Tema.ACENTO));
            g2.fillRoundRect(0, yBarra, largo, 8, 8, 8);
        }
        g2.dispose();
    }
}
