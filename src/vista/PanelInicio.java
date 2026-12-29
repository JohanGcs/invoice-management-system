package vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import modelo.Factura;
import servicio.Estadisticas;
import servicio.ServicioCatalogo;
import servicio.ServicioFacturacion;
import util.Formato;
import vista.componentes.BotonModerno;
import vista.componentes.EstadoVacio;
import vista.componentes.GraficoBarras;
import vista.componentes.Icono;
import vista.componentes.PanelTarjeta;
import vista.componentes.RenderizadorCelda;
import vista.componentes.TarjetaIndicador;
import vista.componentes.Tema;

/**
 * Panel de inicio: indicadores de ventas, productos más vendidos y últimas
 * facturas emitidas.
 */
public class PanelInicio extends PanelSeccion {

    private static final long serialVersionUID = 1L;

    /** Cantidad de facturas recientes mostradas. */
    private static final int RECIENTES = 7;

    private final transient ServicioCatalogo catalogo;
    private final transient ServicioFacturacion facturacion;

    private final TarjetaIndicador kpiVentas = new TarjetaIndicador("Ventas totales", Icono.Tipo.DINERO, Tema.PRIMARIO);
    private final TarjetaIndicador kpiHoy = new TarjetaIndicador("Ventas de hoy", Icono.Tipo.CALENDARIO, Tema.EXITO);
    private final TarjetaIndicador kpiTicket = new TarjetaIndicador("Ticket promedio", Icono.Tipo.GRAFICA, Tema.ADVERTENCIA);
    private final TarjetaIndicador kpiProductos = new TarjetaIndicador("Productos", Icono.Tipo.PRODUCTOS, Tema.INFO);

    private final GraficoBarras grafico = new GraficoBarras();
    private final CardLayout tarjetasGrafico = new CardLayout();
    private final JPanel contenedorGrafico = new JPanel(tarjetasGrafico);

    private final DefaultTableModel modeloRecientes = new DefaultTableModel(
            new Object[]{"Número", "Cliente", "Fecha", "Total"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final CardLayout tarjetasRecientes = new CardLayout();
    private final JPanel contenedorRecientes = new JPanel(tarjetasRecientes);

    /**
     * @param catalogo    servicio del catálogo
     * @param facturacion servicio de facturación
     * @param navegar     acción para cambiar de sección
     */
    public PanelInicio(ServicioCatalogo catalogo, ServicioFacturacion facturacion, Consumer<String> navegar) {
        super("Panel de control", Formato.fechaLarga(LocalDate.now()) + " · Resumen de tu negocio");
        this.catalogo = catalogo;
        this.facturacion = facturacion;

        BotonModerno nueva = new BotonModerno("Nueva factura", Icono.Tipo.AGREGAR, BotonModerno.Variante.PRIMARIO);
        nueva.addActionListener(e -> navegar.accept(VentanaPrincipal.FACTURAR));
        BotonModerno productos = new BotonModerno("Gestionar productos", Icono.Tipo.PRODUCTOS, BotonModerno.Variante.SECUNDARIO);
        productos.addActionListener(e -> navegar.accept(VentanaPrincipal.PRODUCTOS));
        agregarAccion(productos);
        agregarAccion(nueva);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 18));
        cuerpo.setOpaque(false);

        JPanel kpis = new JPanel(new GridLayout(1, 4, 16, 0));
        kpis.setOpaque(false);
        kpis.add(kpiVentas);
        kpis.add(kpiHoy);
        kpis.add(kpiTicket);
        kpis.add(kpiProductos);
        cuerpo.add(kpis, BorderLayout.NORTH);

        JPanel inferior = new JPanel(new GridLayout(1, 2, 16, 0));
        inferior.setOpaque(false);
        inferior.add(crearTarjetaGrafico());
        inferior.add(crearTarjetaRecientes());
        cuerpo.add(inferior, BorderLayout.CENTER);

        setContenido(cuerpo);

        catalogo.getNotificador().suscribir(this::refrescar);
        facturacion.getNotificador().suscribir(this::refrescar);
        refrescar();
    }

    @Override
    public void alMostrar() {
        refrescar();
    }

    private PanelTarjeta crearTarjetaGrafico() {
        PanelTarjeta t = new PanelTarjeta(new BorderLayout(0, 16), 20);
        t.add(tituloTarjeta("Productos más vendidos", "Por unidades facturadas"), BorderLayout.NORTH);
        contenedorGrafico.setOpaque(false);
        JPanel envoltura = new JPanel(new BorderLayout());
        envoltura.setOpaque(false);
        envoltura.add(grafico, BorderLayout.NORTH);
        contenedorGrafico.add(envoltura, "datos");
        contenedorGrafico.add(new EstadoVacio(Icono.Tipo.GRAFICA, "Aún no hay ventas",
                "Emite tu primera factura para ver el ranking."), "vacio");
        t.add(contenedorGrafico, BorderLayout.CENTER);
        return t;
    }

    private PanelTarjeta crearTarjetaRecientes() {
        PanelTarjeta t = new PanelTarjeta(new BorderLayout(0, 12), 20);
        t.add(tituloTarjeta("Últimas facturas", "Las más recientes primero"), BorderLayout.NORTH);

        JTable tabla = new JTable(modeloRecientes);
        Tema.estilizarTabla(tabla);
        tabla.setRowSelectionAllowed(false);
        tabla.getColumnModel().getColumn(0).setCellRenderer(new RenderizadorCelda(SwingConstants.LEFT, true, Tema.PRIMARIO));
        tabla.getColumnModel().getColumn(2).setCellRenderer(new RenderizadorCelda(SwingConstants.LEFT, false, Tema.TEXTO_SECUNDARIO));
        tabla.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorCelda(SwingConstants.RIGHT, true, null));
        tabla.getColumnModel().getColumn(0).setPreferredWidth(105);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(2).setMinWidth(140);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(115);

        contenedorRecientes.setOpaque(false);
        contenedorRecientes.add(Tema.desplazable(tabla), "datos");
        contenedorRecientes.add(new EstadoVacio(Icono.Tipo.FACTURA, "Sin facturas todavía",
                "Las facturas emitidas aparecerán aquí."), "vacio");
        t.add(contenedorRecientes, BorderLayout.CENTER);
        return t;
    }

    private static JPanel tituloTarjeta(String titulo, String subtitulo) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel t = Tema.etiqueta(titulo, Tema.fuenteSubtitulo(), Tema.TEXTO);
        JLabel s = Tema.etiqueta(subtitulo, Tema.fuente(Font.PLAIN, 12f), Tema.TEXTO_SECUNDARIO);
        p.add(t, BorderLayout.NORTH);
        p.add(s, BorderLayout.SOUTH);
        return p;
    }

    /** Recalcula los indicadores y vuelve a pintar las listas. */
    private void refrescar() {
        Estadisticas e = facturacion.estadisticas();
        kpiVentas.actualizar(Formato.moneda(e.ventasTotales()),
                e.facturasEmitidas() + (e.facturasEmitidas() == 1 ? " factura emitida" : " facturas emitidas"));
        kpiHoy.actualizar(Formato.moneda(e.ventasHoy()),
                e.facturasHoy() + (e.facturasHoy() == 1 ? " factura hoy" : " facturas hoy"));
        kpiTicket.actualizar(Formato.moneda(e.ticketPromedio()), "Valor medio por factura");
        int productos = catalogo.contar();
        kpiProductos.actualizar(String.valueOf(productos), productos == 1 ? "producto en catálogo" : "productos en catálogo");

        List<GraficoBarras.Barra> barras = e.masVendidos().stream()
                .map(p -> new GraficoBarras.Barra(p.nombre(), p.unidades(),
                        p.unidades() + " und. · " + Formato.moneda(p.importe())))
                .toList();
        grafico.setBarras(barras);
        tarjetasGrafico.show(contenedorGrafico, barras.isEmpty() ? "vacio" : "datos");

        modeloRecientes.setRowCount(0);
        List<Factura> recientes = facturacion.listar().stream().limit(RECIENTES).toList();
        for (Factura f : recientes) {
            BigDecimal total = f.getTotales().total();
            modeloRecientes.addRow(new Object[]{f.getNumero(), f.getCliente().nombre(),
                    Formato.fechaHora(f.getFechaEmision()), total});
        }
        tarjetasRecientes.show(contenedorRecientes, recientes.isEmpty() ? "vacio" : "datos");
    }
}
