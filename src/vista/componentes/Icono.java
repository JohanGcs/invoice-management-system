package vista.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Objects;
import javax.swing.Icon;

/**
 * Iconos vectoriales de trazo dibujados con Java2D.
 *
 * <p>Se dibujan sobre una rejilla de 24×24 unidades y se escalan al tamaño
 * pedido, así se ven nítidos en cualquier resolución y no dependen de
 * archivos de imagen externos.</p>
 */
public final class Icono implements Icon {

    /** Catálogo de iconos disponibles. */
    public enum Tipo {
        INICIO, PRODUCTOS, FACTURA, HISTORIAL, AGREGAR, ELIMINAR, EDITAR, BUSCAR, DINERO,
        GRAFICA, IMPRIMIR, GUARDAR, USUARIO, CERRAR, CHECK, ALERTA, INFO, CARRITO,
        REINICIAR, OJO, CALENDARIO, ETIQUETA, MENOS
    }

    private final Tipo tipo;
    private final int tamano;
    private final Color color;

    /**
     * @param tipo   icono a dibujar
     * @param tamano lado en píxeles
     * @param color  color del trazo
     */
    public Icono(Tipo tipo, int tamano, Color color) {
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.tamano = tamano;
        this.color = Objects.requireNonNull(color, "color");
    }

    /**
     * Devuelve el mismo icono con otro color.
     *
     * @param nuevoColor color deseado
     * @return icono nuevo
     */
    public Icono conColor(Color nuevoColor) {
        return new Icono(tipo, tamano, nuevoColor);
    }

    @Override
    public int getIconWidth() {
        return tamano;
    }

    @Override
    public int getIconHeight() {
        return tamano;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.translate(x, y);
        double escala = tamano / 24.0;
        g2.scale(escala, escala);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dibujar(g2);
        g2.dispose();
    }

    private void dibujar(Graphics2D g) {
        switch (tipo) {
            case INICIO -> {
                g.draw(ruta(3, 10, 12, 3, 21, 10));
                g.draw(ruta(5, 9, 5, 21, 19, 21, 19, 9));
                g.draw(ruta(10, 21, 10, 14, 14, 14, 14, 21));
            }
            case PRODUCTOS -> {
                g.draw(ruta(12, 3, 21, 7.5, 21, 16.5, 12, 21, 3, 16.5, 3, 7.5, 12, 3));
                g.draw(ruta(3, 7.5, 12, 12, 21, 7.5));
                g.draw(new Line2D.Double(12, 12, 12, 21));
            }
            case FACTURA -> {
                g.draw(ruta(5, 3, 19, 3, 19, 21, 16.5, 19.5, 14, 21, 12, 19.5, 10, 21, 7.5, 19.5, 5, 21, 5, 3));
                g.draw(new Line2D.Double(9, 8, 15, 8));
                g.draw(new Line2D.Double(9, 12, 15, 12));
                g.draw(new Line2D.Double(9, 16, 12, 16));
            }
            case HISTORIAL -> {
                g.draw(new Arc2D.Double(3, 3, 18, 18, 200, -320, Arc2D.OPEN));
                g.draw(ruta(3, 5, 3.6, 9.2, 7.6, 8.4));
                g.draw(ruta(12, 7.5, 12, 12, 15, 14));
            }
            case AGREGAR -> {
                g.draw(new Line2D.Double(12, 5, 12, 19));
                g.draw(new Line2D.Double(5, 12, 19, 12));
            }
            case MENOS -> g.draw(new Line2D.Double(5, 12, 19, 12));
            case ELIMINAR -> {
                g.draw(new Line2D.Double(4, 6.5, 20, 6.5));
                g.draw(ruta(9, 6.5, 9, 4, 15, 4, 15, 6.5));
                g.draw(ruta(6, 6.5, 7, 20, 17, 20, 18, 6.5));
                g.draw(new Line2D.Double(10, 10.5, 10, 16));
                g.draw(new Line2D.Double(14, 10.5, 14, 16));
            }
            case EDITAR -> {
                g.draw(ruta(16.5, 3.5, 20.5, 7.5, 9, 19, 4, 20, 5, 15, 16.5, 3.5));
                g.draw(new Line2D.Double(14, 6, 18, 10));
            }
            case BUSCAR -> {
                g.draw(new Ellipse2D.Double(4, 4, 13, 13));
                g.draw(new Line2D.Double(15.5, 15.5, 20, 20));
            }
            case DINERO -> {
                g.draw(new RoundRectangle2D.Double(2.5, 6, 19, 12, 3, 3));
                g.draw(new Ellipse2D.Double(9.5, 9.5, 5, 5));
                g.draw(new Line2D.Double(6, 12, 6.01, 12));
                g.draw(new Line2D.Double(18, 12, 18.01, 12));
            }
            case GRAFICA -> {
                g.draw(ruta(3, 3, 3, 21, 21, 21));
                g.draw(ruta(7, 15, 11, 11, 14, 14, 20, 7));
                g.draw(ruta(16, 7, 20, 7, 20, 11));
            }
            case IMPRIMIR -> {
                g.draw(ruta(6, 9, 6, 3, 18, 3, 18, 9));
                g.draw(ruta(6, 17, 4, 17, 4, 9, 20, 9, 20, 17, 18, 17));
                g.draw(new RoundRectangle2D.Double(6, 14, 12, 7, 1, 1));
            }
            case GUARDAR -> {
                g.draw(ruta(12, 3, 12, 15));
                g.draw(ruta(7, 10, 12, 15, 17, 10));
                g.draw(ruta(4, 15, 4, 20, 20, 20, 20, 15));
            }
            case USUARIO -> {
                g.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                g.draw(new Arc2D.Double(4, 13.5, 16, 14, 0, 180, Arc2D.OPEN));
            }
            case CERRAR -> {
                g.draw(new Line2D.Double(6, 6, 18, 18));
                g.draw(new Line2D.Double(18, 6, 6, 18));
            }
            case CHECK -> g.draw(ruta(5, 12.5, 10, 17.5, 19, 7));
            case ALERTA -> {
                g.draw(ruta(12, 3.5, 21.5, 20, 2.5, 20, 12, 3.5));
                g.draw(new Line2D.Double(12, 9.5, 12, 14));
                g.draw(new Line2D.Double(12, 17, 12, 17.01));
            }
            case INFO -> {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.draw(new Line2D.Double(12, 11, 12, 16.5));
                g.draw(new Line2D.Double(12, 7.8, 12, 7.81));
            }
            case CARRITO -> {
                g.draw(ruta(2.5, 3.5, 5.5, 3.5, 7.8, 15, 18.5, 15, 20.5, 7, 6.4, 7));
                g.draw(new Ellipse2D.Double(8, 17.5, 3, 3));
                g.draw(new Ellipse2D.Double(15.5, 17.5, 3, 3));
            }
            case REINICIAR -> {
                g.draw(new Arc2D.Double(4, 4, 16, 16, 90, 290, Arc2D.OPEN));
                g.draw(ruta(12, 1.5, 12, 4, 9.5, 6));
            }
            case OJO -> {
                Path2D p = new Path2D.Double();
                p.moveTo(2, 12);
                p.quadTo(12, 2, 22, 12);
                p.quadTo(12, 22, 2, 12);
                g.draw(p);
                g.draw(new Ellipse2D.Double(9, 9, 6, 6));
            }
            case CALENDARIO -> {
                g.draw(new RoundRectangle2D.Double(3.5, 5, 17, 15.5, 3, 3));
                g.draw(new Line2D.Double(3.5, 10, 20.5, 10));
                g.draw(new Line2D.Double(8, 3, 8, 7));
                g.draw(new Line2D.Double(16, 3, 16, 7));
            }
            case ETIQUETA -> {
                g.draw(ruta(3, 3, 12, 3, 21, 12, 12, 21, 3, 12, 3, 3));
                g.draw(new Ellipse2D.Double(6.5, 6.5, 3, 3));
            }
        }
    }

    /** Construye un trazo abierto a partir de pares de coordenadas. */
    private static Path2D ruta(double... puntos) {
        Path2D p = new Path2D.Double();
        p.moveTo(puntos[0], puntos[1]);
        for (int i = 2; i < puntos.length; i += 2) {
            p.lineTo(puntos[i], puntos[i + 1]);
        }
        return p;
    }
}
