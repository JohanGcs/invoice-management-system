package vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import modelo.Dinero;
import modelo.Factura;
import servicio.ExportadorFactura;
import servicio.ServicioFacturacion;
import util.Formato;
import util.UtilTexto;
import vista.componentes.BotonModerno;
import vista.componentes.CampoTexto;
import vista.componentes.EstadoVacio;
import vista.componentes.Icono;
import vista.componentes.Notificacion;
import vista.componentes.PanelTarjeta;
import vista.componentes.RenderizadorCelda;
import vista.componentes.Tema;

/**
 * Historial de facturas emitidas con búsqueda, ordenamiento y acceso al
 * detalle de cada factura.
 */
public class PanelHistorial extends PanelSeccion {

    private static final long serialVersionUID = 1L;

    private final transient ServicioFacturacion facturacion;
    private final transient ExportadorFactura exportador;

    private final ModeloFacturas modelo = new ModeloFacturas();
    private final JTable tabla = new JTable(modelo);
    private final CampoTexto buscador = new CampoTexto("Buscar por número, cliente o documento…", Icono.Tipo.BUSCAR);
    private final JLabel resumen = Tema.etiqueta(" ", Tema.fuentePequena(), Tema.TEXTO_SECUNDARIO);
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenedor = new JPanel(tarjetas);
    private final EstadoVacio vacio = new EstadoVacio(Icono.Tipo.HISTORIAL, "Sin facturas", "Aún no se ha emitido ninguna factura.");

    /**
     * @param facturacion servicio de facturación
     * @param exportador  generador del documento de la factura
     */
    public PanelHistorial(ServicioFacturacion facturacion, ExportadorFactura exportador) {
        super("Historial", "Consulta, imprime o exporta las facturas emitidas");
        this.facturacion = facturacion;
        this.exportador = exportador;

        BotonModerno ver = new BotonModerno("Ver factura", Icono.Tipo.OJO, BotonModerno.Variante.PRIMARIO);
        ver.addActionListener(e -> verSeleccionada());
        agregarAccion(ver);

        PanelTarjeta t = new PanelTarjeta(new BorderLayout(0, 14), 18);
        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setOpaque(false);
        buscador.setPreferredSize(new Dimension(380, Tema.ALTO_CONTROL));
        barra.add(buscador, BorderLayout.WEST);
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
        derecha.setOpaque(false);
        derecha.add(resumen);
        barra.add(derecha, BorderLayout.EAST);
        t.add(barra, BorderLayout.NORTH);

        Tema.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setCellRenderer(new RenderizadorCelda(SwingConstants.LEFT, true, Tema.PRIMARIO));
        tabla.getColumnModel().getColumn(1).setCellRenderer(new RenderizadorCelda(SwingConstants.LEFT, false, Tema.TEXTO_SECUNDARIO));
        tabla.getColumnModel().getColumn(2).setCellRenderer(new RenderizadorCelda(SwingConstants.LEFT, true, null));
        tabla.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorCelda(SwingConstants.LEFT, false, Tema.TEXTO_SECUNDARIO));
        tabla.getColumnModel().getColumn(4).setCellRenderer(new RenderizadorCelda(SwingConstants.CENTER));
        tabla.getColumnModel().getColumn(5).setCellRenderer(new RenderizadorCelda(SwingConstants.RIGHT, false, Tema.EXITO));
        tabla.getColumnModel().getColumn(6).setCellRenderer(new RenderizadorCelda(SwingConstants.RIGHT, true, null));
        int[] anchos = {110, 140, 220, 120, 70, 120, 140};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        tabla.setRowSorter(new TableRowSorter<>(modelo));
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.rowAtPoint(e.getPoint()) >= 0) {
                    verSeleccionada();
                }
            }
        });
        tabla.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "ver");
        tabla.getActionMap().put("ver", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                verSeleccionada();
            }
        });

        buscador.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                recargar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recargar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                recargar();
            }
        });

        contenedor.setOpaque(false);
        contenedor.add(Tema.desplazable(tabla), "datos");
        contenedor.add(vacio, "vacio");
        t.add(contenedor, BorderLayout.CENTER);
        setContenido(t);

        facturacion.getNotificador().suscribir(this::recargar);
        recargar();
    }

    @Override
    public void alMostrar() {
        recargar();
        buscador.requestFocusInWindow();
    }

    private void recargar() {
        List<Factura> facturas = facturacion.buscar(buscador.getText());
        modelo.setFacturas(facturas);
        BigDecimal suma = facturas.stream().map(f -> f.getTotales().total()).reduce(Dinero.CERO, BigDecimal::add);
        resumen.setText(facturas.size() + (facturas.size() == 1 ? " factura · " : " facturas · ") + Formato.moneda(suma));
        boolean hayFiltro = !UtilTexto.estaVacio(buscador.getText());
        if (hayFiltro) {
            vacio.setTextos("Sin resultados", "Ninguna factura coincide con la búsqueda.");
        } else {
            vacio.setTextos("Sin facturas", "Aún no se ha emitido ninguna factura.");
        }
        tarjetas.show(contenedor, facturas.isEmpty() ? "vacio" : "datos");
    }

    private void verSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Notificacion.mostrar(this, "Selecciona una factura de la lista", Notificacion.Tipo.ADVERTENCIA);
            return;
        }
        Factura f = modelo.get(tabla.convertRowIndexToModel(fila));
        new DialogoFactura(SwingUtilities.getWindowAncestor(this), f, exportador).setVisible(true);
    }

    /** Modelo de tabla de solo lectura del historial. */
    private static final class ModeloFacturas extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNAS = {"Número", "Fecha", "Cliente", "Documento", "Unid.", "Descuento", "Total"};

        private transient List<Factura> facturas = new ArrayList<>();

        void setFacturas(List<Factura> nuevas) {
            facturas = new ArrayList<>(nuevas);
            fireTableDataChanged();
        }

        Factura get(int fila) {
            return facturas.get(fila);
        }

        @Override
        public int getRowCount() {
            return facturas.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNAS.length;
        }

        @Override
        public String getColumnName(int columna) {
            return COLUMNAS[columna];
        }

        @Override
        public Class<?> getColumnClass(int columna) {
            return switch (columna) {
                case 1 -> java.time.LocalDateTime.class;
                case 4 -> Integer.class;
                case 5, 6 -> BigDecimal.class;
                default -> String.class;
            };
        }

        @Override
        public Object getValueAt(int fila, int columna) {
            Factura f = facturas.get(fila);
            return switch (columna) {
                case 0 -> f.getNumero();
                // Se entrega la fecha (no el texto) para que ordene cronológicamente;
                // el renderizador se encarga de darle formato.
                case 1 -> f.getFechaEmision();
                case 2 -> f.getCliente().nombre();
                case 3 -> f.getCliente().tieneDocumento() ? f.getCliente().documento() : "—";
                case 4 -> f.getUnidades();
                case 5 -> f.getTotales().descuento();
                default -> f.getTotales().total();
            };
        }
    }
}
