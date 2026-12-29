package vista.componentes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Sistema de diseño de la aplicación: paleta de colores, tipografía,
 * medidas comunes y configuración global de Swing.
 *
 * <p>Todas las vistas toman sus colores y fuentes de aquí, de modo que el
 * aspecto se puede ajustar desde un solo lugar.</p>
 */
public final class Tema {

    // ------------------------------------------------------------- paleta

    /** Fondo general del área de trabajo. */
    public static final Color FONDO = new Color(0xF1F5F9);
    /** Superficie de tarjetas y paneles. */
    public static final Color SUPERFICIE = Color.WHITE;
    /** Superficie atenuada para zonas secundarias. */
    public static final Color SUPERFICIE_SUAVE = new Color(0xF8FAFC);
    /** Bordes y divisores. */
    public static final Color BORDE = new Color(0xE2E8F0);
    /** Borde de controles con foco. */
    public static final Color BORDE_FOCO = new Color(0x818CF8);

    /** Texto principal. */
    public static final Color TEXTO = new Color(0x0F172A);
    /** Texto secundario. */
    public static final Color TEXTO_SECUNDARIO = new Color(0x64748B);
    /** Texto tenue para pistas. */
    public static final Color TEXTO_TENUE = new Color(0x94A3B8);

    /** Color de marca principal (índigo). */
    public static final Color PRIMARIO = new Color(0x4F46E5);
    /** Variante oscura del color de marca, para estados presionados. */
    public static final Color PRIMARIO_OSCURO = new Color(0x4338CA);
    /** Variante clara del color de marca, para fondos y selecciones. */
    public static final Color PRIMARIO_SUAVE = new Color(0xEEF2FF);
    /** Segundo color del degradado de marca (violeta). */
    public static final Color ACENTO = new Color(0x7C3AED);

    /** Éxito. */
    public static final Color EXITO = new Color(0x10B981);
    /** Fondo suave de éxito. */
    public static final Color EXITO_SUAVE = new Color(0xD1FAE5);
    /** Peligro. */
    public static final Color PELIGRO = new Color(0xEF4444);
    /** Fondo suave de peligro. */
    public static final Color PELIGRO_SUAVE = new Color(0xFEE2E2);
    /** Advertencia. */
    public static final Color ADVERTENCIA = new Color(0xF59E0B);
    /** Fondo suave de advertencia. */
    public static final Color ADVERTENCIA_SUAVE = new Color(0xFEF3C7);
    /** Información. */
    public static final Color INFO = new Color(0x0EA5E9);
    /** Fondo suave de información. */
    public static final Color INFO_SUAVE = new Color(0xE0F2FE);

    /** Fondo de la barra lateral. */
    public static final Color LATERAL = new Color(0x0F172A);
    /** Fondo de un elemento de la barra lateral al pasar el ratón. */
    public static final Color LATERAL_HOVER = new Color(0x1E293B);
    /** Texto de la barra lateral. */
    public static final Color LATERAL_TEXTO = new Color(0xCBD5E1);

    /** Fila alterna de tablas. */
    public static final Color FILA_ALTERNA = new Color(0xF8FAFC);
    /** Fila seleccionada de tablas. */
    public static final Color FILA_SELECCION = new Color(0xE0E7FF);

    // ------------------------------------------------------------- medidas

    /** Radio de esquina de tarjetas. */
    public static final int RADIO_TARJETA = 16;
    /** Radio de esquina de botones y campos. */
    public static final int RADIO_CONTROL = 10;
    /** Alto estándar de botones y campos. */
    public static final int ALTO_CONTROL = 38;
    /** Alto de filas de tablas. */
    public static final int ALTO_FILA = 40;

    // ------------------------------------------------------------- tipografía

    /** Familia tipográfica elegida según las fuentes instaladas. */
    private static final String FAMILIA = elegirFamilia();

    private static boolean instalado;

    private Tema() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Devuelve una fuente de la familia del tema.
     *
     * @param estilo {@link Font#PLAIN} o {@link Font#BOLD}
     * @param tamano tamaño en puntos
     * @return fuente
     */
    public static Font fuente(int estilo, float tamano) {
        return new Font(FAMILIA, estilo, Math.round(tamano)).deriveFont(tamano);
    }

    /** @return fuente para títulos de pantalla */
    public static Font fuenteTitulo() {
        return fuente(Font.BOLD, 22f);
    }

    /** @return fuente para subtítulos de tarjetas */
    public static Font fuenteSubtitulo() {
        return fuente(Font.BOLD, 15f);
    }

    /** @return fuente del texto normal */
    public static Font fuenteNormal() {
        return fuente(Font.PLAIN, 13f);
    }

    /** @return fuente pequeña para etiquetas */
    public static Font fuentePequena() {
        return fuente(Font.PLAIN, 12f);
    }

    /**
     * Instala una sola vez la configuración global de Swing: suavizado de
     * texto, apariencia del sistema y fuentes por defecto.
     */
    public static synchronized void instalar() {
        if (instalado) {
            return;
        }
        instalado = true;
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Si falla, Swing conserva el aspecto por defecto (Metal).
        }
        FontUIResource base = new FontUIResource(fuenteNormal());
        for (String clave : new String[]{
                "Label.font", "Button.font", "TextField.font", "TextArea.font", "ComboBox.font",
                "List.font", "Table.font", "TableHeader.font", "Spinner.font", "FormattedTextField.font",
                "OptionPane.messageFont", "OptionPane.buttonFont", "ToolTip.font", "CheckBox.font",
                "RadioButton.font", "Menu.font", "MenuItem.font", "PopupMenu.font", "EditorPane.font"}) {
            UIManager.put(clave, base);
        }
        UIManager.put("OptionPane.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("Panel.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXTO));
        UIManager.put("TextField.selectionBackground", new ColorUIResource(FILA_SELECCION));
        UIManager.put("TextField.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.background", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.border", new javax.swing.plaf.BorderUIResource(
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        UIManager.put("ScrollBar.width", 10);
    }

    /**
     * Activa el suavizado de bordes y texto en un contexto gráfico.
     *
     * @param g contexto gráfico
     * @return el mismo contexto convertido a {@link Graphics2D}
     */
    public static Graphics2D suavizar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    /**
     * Mezcla dos colores.
     *
     * @param a     color inicial
     * @param b     color final
     * @param ratio proporción de {@code b} (0 a 1)
     * @return color intermedio
     */
    public static Color mezclar(Color a, Color b, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * r),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * r),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * r),
                Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * r));
    }

    /**
     * Crea una etiqueta con fuente y color del tema.
     *
     * @param texto  contenido
     * @param fuente fuente
     * @param color  color del texto
     * @return etiqueta
     */
    public static JLabel etiqueta(String texto, Font fuente, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente);
        l.setForeground(color);
        return l;
    }

    /**
     * Crea un margen vacío.
     *
     * @param arriba    margen superior
     * @param izquierda margen izquierdo
     * @param abajo     margen inferior
     * @param derecha   margen derecho
     * @return borde vacío
     */
    public static Border margen(int arriba, int izquierda, int abajo, int derecha) {
        return BorderFactory.createEmptyBorder(arriba, izquierda, abajo, derecha);
    }

    /**
     * Aplica el estilo del tema a una tabla: filas altas, sin rejilla vertical,
     * cabecera plana y colores de selección de marca.
     *
     * @param tabla tabla a estilizar
     */
    public static void estilizarTabla(JTable tabla) {
        tabla.setRowHeight(ALTO_FILA);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(BORDE);
        tabla.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tabla.setSelectionBackground(FILA_SELECCION);
        tabla.setSelectionForeground(TEXTO);
        tabla.setForeground(TEXTO);
        tabla.setBackground(SUPERFICIE);
        tabla.setFillsViewportHeight(true);
        tabla.setFont(fuenteNormal());
        tabla.setFocusable(true);
        tabla.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        JTableHeader cabecera = tabla.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setPreferredSize(new java.awt.Dimension(0, 38));
        cabecera.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                           boolean foco, int fila, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, valor, false, false, fila, col);
                l.setFont(fuente(Font.BOLD, 11.5f));
                l.setForeground(TEXTO_SECUNDARIO);
                l.setBackground(SUPERFICIE_SUAVE);
                l.setOpaque(true);
                l.setText(valor == null ? "" : valor.toString().toUpperCase());
                int alineacion = t.getColumnModel().getColumn(col).getCellRenderer() instanceof RenderizadorCelda r
                        ? r.getHorizontalAlignment() : SwingConstants.LEFT;
                l.setHorizontalAlignment(alineacion);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE), margen(0, 14, 0, 14)));
                return l;
            }
        });
        tabla.setDefaultRenderer(Object.class, new RenderizadorCelda(SwingConstants.LEFT));
    }

    /**
     * Crea un panel de desplazamiento sin bordes, con barras finas.
     *
     * @param contenido componente a desplazar
     * @return panel de desplazamiento
     */
    public static JScrollPane desplazable(JComponent contenido) {
        JScrollPane sp = new JScrollPane(contenido);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(SUPERFICIE);
        sp.getVerticalScrollBar().setUI(new BarraDesplazamientoUI());
        sp.getHorizontalScrollBar().setUI(new BarraDesplazamientoUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setOpaque(false);
        sp.setOpaque(false);
        return sp;
    }

    private static String elegirFamilia() {
        Set<String> disponibles;
        try {
            disponibles = Arrays.stream(GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames()).collect(Collectors.toSet());
        } catch (RuntimeException e) {
            return Font.SANS_SERIF;
        }
        for (String candidata : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Roboto", "Arial"}) {
            if (disponibles.contains(candidata)) {
                return candidata;
            }
        }
        return Font.SANS_SERIF;
    }
}
