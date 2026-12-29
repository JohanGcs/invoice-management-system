package vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import servicio.Empresa;
import servicio.ExportadorFactura;
import servicio.ServicioCatalogo;
import servicio.ServicioFacturacion;
import util.UtilTexto;
import vista.componentes.BarraLateral;
import vista.componentes.Icono;
import vista.componentes.Tema;

/**
 * Ventana principal: barra lateral de navegación y área de trabajo que
 * alterna entre las secciones de la aplicación.
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Clave de la sección de inicio. */
    public static final String INICIO = "inicio";
    /** Clave de la sección de facturación. */
    public static final String FACTURAR = "facturar";
    /** Clave de la sección de productos. */
    public static final String PRODUCTOS = "productos";
    /** Clave de la sección de historial. */
    public static final String HISTORIAL = "historial";

    /** Versión mostrada en la interfaz. */
    public static final String VERSION = "2.0.0";

    private final CardLayout tarjetas = new CardLayout();
    private final JPanel area = new JPanel(tarjetas);
    private final Map<String, PanelSeccion> secciones = new LinkedHashMap<>();
    private final BarraLateral lateral;

    /**
     * @param catalogo    servicio del catálogo
     * @param facturacion servicio de facturación
     * @param empresa     datos del emisor
     */
    public VentanaPrincipal(ServicioCatalogo catalogo, ServicioFacturacion facturacion, Empresa empresa) {
        super("Sistema de Facturación · " + empresa.nombre());
        ExportadorFactura exportador = new ExportadorFactura(empresa);

        lateral = new BarraLateral("Facturación", UtilTexto.recortar(empresa.nombre(), 26), this::navegar);
        lateral.agregarGrupo("General");
        lateral.agregar(INICIO, "Inicio", Icono.Tipo.INICIO, "Ctrl+1");
        lateral.agregarGrupo("Ventas");
        lateral.agregar(FACTURAR, "Nueva factura", Icono.Tipo.FACTURA, "Ctrl+2");
        lateral.agregar(HISTORIAL, "Historial", Icono.Tipo.HISTORIAL, "Ctrl+3");
        lateral.agregarGrupo("Inventario");
        lateral.agregar(PRODUCTOS, "Productos", Icono.Tipo.PRODUCTOS, "Ctrl+4");
        lateral.setPie(crearPie());

        registrar(INICIO, new PanelInicio(catalogo, facturacion, this::navegar));
        registrar(FACTURAR, new PanelFacturacion(catalogo, facturacion, exportador));
        registrar(HISTORIAL, new PanelHistorial(facturacion, exportador));
        registrar(PRODUCTOS, new PanelProductos(catalogo));

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(lateral, BorderLayout.WEST);
        area.setBackground(Tema.FONDO);
        raiz.add(area, BorderLayout.CENTER);
        setContentPane(raiz);

        atajo(KeyEvent.VK_1, INICIO);
        atajo(KeyEvent.VK_2, FACTURAR);
        atajo(KeyEvent.VK_3, HISTORIAL);
        atajo(KeyEvent.VK_4, PRODUCTOS);

        setIconImage(crearIconoVentana());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1440, pantalla.width - 80), Math.min(880, pantalla.height - 80));
        setLocationRelativeTo(null);
        navegar(INICIO);
    }

    /**
     * Muestra una sección.
     *
     * @param clave clave de la sección
     */
    public final void navegar(String clave) {
        PanelSeccion seccion = secciones.get(clave);
        if (seccion == null) {
            return;
        }
        tarjetas.show(area, clave);
        lateral.marcar(clave);
        seccion.alMostrar();
    }

    private void registrar(String clave, PanelSeccion seccion) {
        secciones.put(clave, seccion);
        area.add(seccion, clave);
    }

    private void atajo(int tecla, String clave) {
        int modificador = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        getRootPane().registerKeyboardAction(e -> navegar(clave),
                KeyStroke.getKeyStroke(tecla, modificador), JComponent.WHEN_IN_FOCUSED_WINDOW);
        // Atajo alternativo con Alt para teclados donde Ctrl+número esté ocupado.
        getRootPane().registerKeyboardAction(e -> navegar(clave),
                KeyStroke.getKeyStroke(tecla, InputEvent.ALT_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private static JComponent crearPie() {
        JPanel pie = new JPanel();
        pie.setOpaque(false);
        pie.setLayout(new BoxLayout(pie, BoxLayout.Y_AXIS));
        pie.setBorder(Tema.margen(16, 24, 22, 16));
        JLabel version = Tema.etiqueta("Versión " + VERSION, Tema.fuente(Font.BOLD, 11f), new java.awt.Color(0x94A3B8));
        JLabel autor = Tema.etiqueta("Johan Camilo Garavito Hormaza", Tema.fuente(Font.PLAIN, 11f), new java.awt.Color(0x64748B));
        pie.add(version);
        pie.add(autor);
        return pie;
    }

    /** Dibuja el icono de la ventana con el mismo estilo del logotipo. */
    private static java.awt.Image crearIconoVentana() {
        int lado = 64;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(lado, lado, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = Tema.suavizar(img.createGraphics());
        g.setPaint(new java.awt.GradientPaint(0, 0, Tema.PRIMARIO, lado, lado, Tema.ACENTO));
        g.fillRoundRect(0, 0, lado, lado, 18, 18);
        new Icono(Icono.Tipo.FACTURA, 36, java.awt.Color.WHITE).paintIcon(null, g, 14, 14);
        g.dispose();
        return img;
    }
}
