package vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import modelo.BorradorFactura;
import modelo.Cliente;
import modelo.ExcepcionValidacion;
import modelo.Factura;
import modelo.LineaFactura;
import modelo.Producto;
import modelo.TasaIva;
import modelo.Totales;
import modelo.descuento.Descuento;
import modelo.descuento.TipoDescuento;
import persistencia.ExcepcionPersistencia;
import servicio.ExportadorFactura;
import servicio.ServicioCatalogo;
import servicio.ServicioFacturacion;
import util.Formato;
import util.UtilTexto;
import vista.componentes.BotonModerno;
import vista.componentes.CampoTexto;
import vista.componentes.Combo;
import vista.componentes.Dialogos;
import vista.componentes.EstadoVacio;
import vista.componentes.FormularioCampo;
import vista.componentes.Icono;
import vista.componentes.Notificacion;
import vista.componentes.PanelTarjeta;
import vista.componentes.RenderizadorCelda;
import vista.componentes.SelectorCantidad;
import vista.componentes.Tema;

/**
 * Punto de venta: se eligen productos del catálogo, se ajustan cantidades,
 * se configuran cliente, descuento e IVA y se emite la factura.
 */
public class PanelFacturacion extends PanelSeccion {

    private static final long serialVersionUID = 1L;

    /** Índice de la columna con el botón para quitar la línea. */
    private static final int COLUMNA_QUITAR = 4;

    private final transient ServicioCatalogo catalogo;
    private final transient ServicioFacturacion facturacion;
    private final transient ExportadorFactura exportador;
    private final transient BorradorFactura borrador = new BorradorFactura();

    // Catálogo
    private final CampoTexto buscador = new CampoTexto("Buscar producto…", Icono.Tipo.BUSCAR);
    private final DefaultListModel<Producto> modeloCatalogo = new DefaultListModel<>();
    private final JList<Producto> listaCatalogo = new JList<>(modeloCatalogo);
    private final SelectorCantidad cantidad = new SelectorCantidad(1, LineaFactura.CANTIDAD_MAXIMA);
    private final CardLayout tarjetasCatalogo = new CardLayout();
    private final JPanel contenedorCatalogo = new JPanel(tarjetasCatalogo);
    private final EstadoVacio catalogoVacio = new EstadoVacio(Icono.Tipo.PRODUCTOS, "Catálogo vacío",
            "Registra productos en la sección Productos.");

    // Detalle
    private final ModeloLineas modeloLineas = new ModeloLineas();
    private final JTable tablaLineas = new JTable(modeloLineas);
    private final JLabel numeroFactura = Tema.etiqueta(" ", Tema.fuente(Font.BOLD, 12f), Tema.PRIMARIO);
    private final CardLayout tarjetasDetalle = new CardLayout();
    private final JPanel contenedorDetalle = new JPanel(tarjetasDetalle);

    // Resumen
    private final CampoTexto campoCliente = new CampoTexto(Cliente.NOMBRE_POR_DEFECTO, Icono.Tipo.USUARIO)
            .conLimite(Cliente.LONGITUD_MAXIMA_NOMBRE);
    private final CampoTexto campoDocumento = new CampoTexto("Cédula o NIT (opcional)", null)
            .conLimite(Cliente.LONGITUD_MAXIMA_DOCUMENTO);
    private final Combo<TipoDescuento> comboDescuento = new Combo<>(TipoDescuento.values());
    private final CampoTexto campoDescuento = new CampoTexto("Valor", null).conLimite(20);
    private final Combo<TasaIva> comboIva = new Combo<>(TasaIva.values());
    private final JLabel errorDescuento = Tema.etiqueta(" ", Tema.fuente(Font.PLAIN, 11.5f), Tema.PELIGRO);
    private final JLabel lblSubtotal = valorResumen();
    private final JLabel lblDescuento = valorResumen();
    private final JLabel lblBase = valorResumen();
    private final JLabel lblIva = valorResumen();
    private final JLabel lblIvaTitulo = Tema.etiqueta("IVA", Tema.fuenteNormal(), Tema.TEXTO_SECUNDARIO);
    private final JLabel lblTotal = Tema.etiqueta(Formato.moneda(BigDecimal.ZERO), Tema.fuente(Font.BOLD, 26f), Tema.TEXTO);
    private final JLabel lblUnidades = Tema.etiqueta(" ", Tema.fuentePequena(), Tema.TEXTO_SECUNDARIO);
    private final BotonModerno botonEmitir = new BotonModerno("Emitir factura", Icono.Tipo.CHECK, BotonModerno.Variante.EXITO);

    /** {@code true} si el descuento escrito no es válido y bloquea la emisión. */
    private boolean descuentoInvalido;

    /**
     * @param catalogo    servicio del catálogo
     * @param facturacion servicio de facturación
     * @param exportador  generador del documento de la factura
     */
    public PanelFacturacion(ServicioCatalogo catalogo, ServicioFacturacion facturacion, ExportadorFactura exportador) {
        super("Nueva factura", "Agrega productos, ajusta cantidades y emite la factura");
        this.catalogo = catalogo;
        this.facturacion = facturacion;
        this.exportador = exportador;

        BotonModerno vaciar = new BotonModerno("Vaciar factura", Icono.Tipo.REINICIAR, BotonModerno.Variante.SECUNDARIO);
        vaciar.addActionListener(e -> vaciar(true));
        agregarAccion(vaciar);

        JPanel cuerpo = new JPanel(new BorderLayout(18, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(crearCatalogo(), BorderLayout.WEST);
        cuerpo.add(crearDetalle(), BorderLayout.CENTER);
        cuerpo.add(crearResumen(), BorderLayout.EAST);
        setContenido(cuerpo);

        catalogo.getNotificador().suscribir(this::recargarCatalogo);
        facturacion.getNotificador().suscribir(this::actualizarNumero);
        recargarCatalogo();
        refrescar();
    }

    @Override
    public void alMostrar() {
        recargarCatalogo();
        actualizarNumero();
        buscador.requestFocusInWindow();
    }

    // ------------------------------------------------------------- catálogo

    private JComponent crearCatalogo() {
        PanelTarjeta t = new PanelTarjeta(new BorderLayout(0, 12), 18);
        t.setPreferredSize(new Dimension(310, 0));

        JPanel cabecera = new JPanel(new BorderLayout(0, 12));
        cabecera.setOpaque(false);
        cabecera.add(Tema.etiqueta("Catálogo", Tema.fuenteSubtitulo(), Tema.TEXTO), BorderLayout.NORTH);
        cabecera.add(buscador, BorderLayout.CENTER);
        t.add(cabecera, BorderLayout.NORTH);

        listaCatalogo.setCellRenderer(new RenderizadorProducto());
        listaCatalogo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaCatalogo.setFixedCellHeight(56);
        listaCatalogo.setBackground(Tema.SUPERFICIE);
        listaCatalogo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    agregarSeleccionado();
                }
            }
        });
        listaCatalogo.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "agregar");
        listaCatalogo.getActionMap().put("agregar", accion(this::agregarSeleccionado));

        // Desde el buscador: flechas para moverse por la lista y Enter para agregar.
        buscador.addActionListener(e -> agregarSeleccionado());
        buscador.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "bajar");
        buscador.getActionMap().put("bajar", accion(() -> moverSeleccion(1)));
        buscador.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "subir");
        buscador.getActionMap().put("subir", accion(() -> moverSeleccion(-1)));
        buscador.getDocument().addDocumentListener(alCambiar(this::recargarCatalogo));

        contenedorCatalogo.setOpaque(false);
        contenedorCatalogo.add(Tema.desplazable(listaCatalogo), "datos");
        contenedorCatalogo.add(catalogoVacio, "vacio");
        t.add(contenedorCatalogo, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(0, 10));
        pie.setOpaque(false);
        pie.setBorder(Tema.margen(6, 0, 0, 0));
        JPanel filaCantidad = new JPanel(new BorderLayout(10, 0));
        filaCantidad.setOpaque(false);
        filaCantidad.add(Tema.etiqueta("Cantidad", Tema.fuente(Font.BOLD, 12.5f), Tema.TEXTO), BorderLayout.WEST);
        filaCantidad.add(cantidad, BorderLayout.EAST);
        pie.add(filaCantidad, BorderLayout.NORTH);
        BotonModerno agregar = new BotonModerno("Agregar a la factura", Icono.Tipo.CARRITO, BotonModerno.Variante.PRIMARIO);
        agregar.addActionListener(e -> agregarSeleccionado());
        pie.add(agregar, BorderLayout.SOUTH);
        cantidad.getCampo().addActionListener(e -> agregarSeleccionado());
        t.add(pie, BorderLayout.SOUTH);
        return t;
    }

    private void recargarCatalogo() {
        Producto anterior = listaCatalogo.getSelectedValue();
        List<Producto> productos = catalogo.buscar(buscador.getText());
        modeloCatalogo.clear();
        productos.forEach(modeloCatalogo::addElement);
        if (anterior != null && modeloCatalogo.contains(anterior)) {
            listaCatalogo.setSelectedValue(anterior, true);
        } else if (!productos.isEmpty()) {
            listaCatalogo.setSelectedIndex(0);
        }
        if (catalogo.contar() == 0) {
            catalogoVacio.setTextos("Catálogo vacío", "Registra productos en la sección Productos.");
        } else {
            catalogoVacio.setTextos("Sin resultados", "Prueba con otro nombre o código.");
        }
        tarjetasCatalogo.show(contenedorCatalogo, productos.isEmpty() ? "vacio" : "datos");
    }

    private void moverSeleccion(int delta) {
        int n = modeloCatalogo.size();
        if (n == 0) {
            return;
        }
        int i = Math.max(0, Math.min(n - 1, listaCatalogo.getSelectedIndex() + delta));
        listaCatalogo.setSelectedIndex(i);
        listaCatalogo.ensureIndexIsVisible(i);
    }

    private void agregarSeleccionado() {
        Producto p = listaCatalogo.getSelectedValue();
        if (p == null) {
            Notificacion.mostrar(this, "Selecciona un producto del catálogo", Notificacion.Tipo.ADVERTENCIA);
            return;
        }
        try {
            borrador.agregar(p, cantidad.getValor());
            cantidad.setValor(1);
            refrescar();
            int fila = indiceLinea(p.getCodigo());
            if (fila >= 0) {
                tablaLineas.setRowSelectionInterval(fila, fila);
                tablaLineas.scrollRectToVisible(tablaLineas.getCellRect(fila, 0, true));
            }
        } catch (ExcepcionValidacion e) {
            Notificacion.mostrar(this, e.getMessage(), Notificacion.Tipo.ADVERTENCIA);
        }
    }

    // -------------------------------------------------------------- detalle

    private JComponent crearDetalle() {
        PanelTarjeta t = new PanelTarjeta(new BorderLayout(0, 12), 18);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(Tema.etiqueta("Detalle", Tema.fuenteSubtitulo(), Tema.TEXTO), BorderLayout.WEST);
        numeroFactura.setOpaque(true);
        numeroFactura.setBackground(Tema.PRIMARIO_SUAVE);
        numeroFactura.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        cabecera.add(numeroFactura, BorderLayout.EAST);
        t.add(cabecera, BorderLayout.NORTH);

        Tema.estilizarTabla(tablaLineas);
        tablaLineas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaLineas.getColumnModel().getColumn(0).setCellRenderer(new RenderizadorCelda(SwingConstants.LEFT, true, null));
        tablaLineas.getColumnModel().getColumn(1).setCellRenderer(new RenderizadorCelda(SwingConstants.RIGHT));
        tablaLineas.getColumnModel().getColumn(2).setCellRenderer(new RenderizadorCelda(SwingConstants.CENTER, true, Tema.PRIMARIO));
        tablaLineas.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorCelda(SwingConstants.RIGHT, true, null));
        tablaLineas.getColumnModel().getColumn(COLUMNA_QUITAR).setCellRenderer(new RenderizadorQuitar());
        tablaLineas.getColumnModel().getColumn(0).setPreferredWidth(240);
        tablaLineas.getColumnModel().getColumn(1).setPreferredWidth(120);
        tablaLineas.getColumnModel().getColumn(2).setPreferredWidth(80);
        tablaLineas.getColumnModel().getColumn(3).setPreferredWidth(130);
        tablaLineas.getColumnModel().getColumn(COLUMNA_QUITAR).setMaxWidth(48);
        tablaLineas.getColumnModel().getColumn(COLUMNA_QUITAR).setMinWidth(48);
        tablaLineas.setToolTipText("Doble clic en la cantidad para editarla");

        // Clic en la papelera: quita la línea.
        tablaLineas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tablaLineas.rowAtPoint(e.getPoint());
                int col = tablaLineas.columnAtPoint(e.getPoint());
                if (fila >= 0 && col == COLUMNA_QUITAR) {
                    quitarLinea(fila);
                }
            }
        });
        tablaLineas.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "quitar");
        tablaLineas.getActionMap().put("quitar", accion(() -> quitarLinea(tablaLineas.getSelectedRow())));

        contenedorDetalle.setOpaque(false);
        contenedorDetalle.add(Tema.desplazable(tablaLineas), "datos");
        contenedorDetalle.add(new EstadoVacio(Icono.Tipo.CARRITO, "La factura está vacía",
                "Elige un producto del catálogo y pulsa «Agregar»."), "vacio");
        t.add(contenedorDetalle, BorderLayout.CENTER);

        JLabel ayuda = Tema.etiqueta("Doble clic sobre la cantidad para editarla · Supr para quitar una línea",
                Tema.fuente(Font.PLAIN, 11.5f), Tema.TEXTO_TENUE);
        t.add(ayuda, BorderLayout.SOUTH);
        return t;
    }

    private void quitarLinea(int fila) {
        if (fila < 0 || fila >= borrador.getLineas().size()) {
            return;
        }
        if (tablaLineas.isEditing()) {
            tablaLineas.getCellEditor().cancelCellEditing();
        }
        borrador.quitar(fila);
        refrescar();
    }

    private int indiceLinea(String codigo) {
        List<LineaFactura> lineas = borrador.getLineas();
        for (int i = 0; i < lineas.size(); i++) {
            if (lineas.get(i).codigoProducto().equals(codigo)) {
                return i;
            }
        }
        return -1;
    }

    // -------------------------------------------------------------- resumen

    private JComponent crearResumen() {
        PanelTarjeta t = new PanelTarjeta(new BorderLayout(0, 0), 20);
        t.setPreferredSize(new Dimension(330, 0));

        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        JLabel titulo = Tema.etiqueta("Cliente y resumen", Tema.fuenteSubtitulo(), Tema.TEXTO);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        c.add(titulo);
        c.add(Box.createVerticalStrut(14));
        c.add(new FormularioCampo("Cliente", campoCliente, null));
        c.add(Box.createVerticalStrut(10));
        c.add(new FormularioCampo("Documento", campoDocumento, null));
        c.add(Box.createVerticalStrut(14));

        JPanel filaDescuento = new JPanel(new GridLayout(1, 2, 8, 0));
        filaDescuento.setOpaque(false);
        filaDescuento.add(comboDescuento);
        filaDescuento.add(campoDescuento);
        c.add(new FormularioCampo("Descuento", filaDescuento, null));
        errorDescuento.setAlignmentX(LEFT_ALIGNMENT);
        c.add(errorDescuento);
        c.add(Box.createVerticalStrut(6));
        comboIva.setSelectedItem(TasaIva.GENERAL);
        c.add(new FormularioCampo("Tarifa de IVA", comboIva, null));
        c.add(Box.createVerticalStrut(16));

        c.add(separador());
        c.add(Box.createVerticalStrut(12));
        c.add(filaResumen("Subtotal", lblSubtotal));
        c.add(filaResumen("Descuento", lblDescuento));
        c.add(filaResumen("Base gravable", lblBase));
        c.add(filaResumen(lblIvaTitulo, lblIva));
        c.add(Box.createVerticalStrut(10));
        c.add(separador());
        c.add(Box.createVerticalStrut(12));

        JPanel bloqueTotal = new JPanel(new BorderLayout());
        bloqueTotal.setOpaque(false);
        bloqueTotal.setAlignmentX(LEFT_ALIGNMENT);
        bloqueTotal.add(Tema.etiqueta("TOTAL A PAGAR", Tema.fuente(Font.BOLD, 11f), Tema.TEXTO_SECUNDARIO), BorderLayout.NORTH);
        bloqueTotal.add(lblTotal, BorderLayout.CENTER);
        bloqueTotal.add(lblUnidades, BorderLayout.SOUTH);
        bloqueTotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, bloqueTotal.getPreferredSize().height));
        c.add(bloqueTotal);
        t.add(c, BorderLayout.NORTH);

        botonEmitir.setPreferredSize(new Dimension(0, 46));
        botonEmitir.setFont(Tema.fuente(Font.BOLD, 14f));
        botonEmitir.addActionListener(e -> emitir());
        t.add(botonEmitir, BorderLayout.SOUTH);

        campoDescuento.setEnabled(false);
        comboDescuento.addActionListener(e -> {
            boolean conValor = comboDescuento.getSelectedItem() != TipoDescuento.NINGUNO;
            campoDescuento.setEnabled(conValor);
            if (!conValor) {
                campoDescuento.setText("");
            } else {
                campoDescuento.requestFocusInWindow();
            }
            aplicarDescuento();
        });
        campoDescuento.getDocument().addDocumentListener(alCambiar(this::aplicarDescuento));
        comboIva.addActionListener(e -> {
            borrador.setTasaIva((TasaIva) comboIva.getSelectedItem());
            refrescar();
        });
        return t;
    }

    /** Lee el descuento escrito y lo aplica al borrador, mostrando el error si lo hay. */
    private void aplicarDescuento() {
        TipoDescuento tipo = (TipoDescuento) comboDescuento.getSelectedItem();
        descuentoInvalido = false;
        errorDescuento.setText(" ");
        campoDescuento.setError(false);
        if (tipo == null || tipo == TipoDescuento.NINGUNO || UtilTexto.estaVacio(campoDescuento.getText())) {
            borrador.setDescuento(null);
        } else {
            try {
                borrador.setDescuento(Descuento.crear(tipo, UtilTexto.parsearDecimal(campoDescuento.getText())));
            } catch (NumberFormatException e) {
                marcarDescuentoInvalido("Escribe un número válido.");
            } catch (ExcepcionValidacion e) {
                marcarDescuentoInvalido(e.getMessage());
            }
        }
        refrescar();
    }

    private void marcarDescuentoInvalido(String mensaje) {
        descuentoInvalido = true;
        borrador.setDescuento(null);
        errorDescuento.setText(mensaje);
        campoDescuento.setError(true);
    }

    // ------------------------------------------------------------- acciones

    private void emitir() {
        if (tablaLineas.isEditing()) {
            tablaLineas.getCellEditor().stopCellEditing();
        }
        if (borrador.estaVacio()) {
            Notificacion.mostrar(this, "Agrega al menos un producto", Notificacion.Tipo.ADVERTENCIA);
            return;
        }
        if (descuentoInvalido) {
            Notificacion.mostrar(this, "Corrige el descuento antes de emitir", Notificacion.Tipo.ADVERTENCIA);
            campoDescuento.requestFocusInWindow();
            return;
        }
        try {
            borrador.setCliente(new Cliente(campoCliente.getText(), campoDocumento.getText()));
        } catch (ExcepcionValidacion e) {
            (e.getMessage().contains("documento") ? campoDocumento : campoCliente).setError(true);
            Notificacion.mostrar(this, e.getMessage(), Notificacion.Tipo.ADVERTENCIA);
            return;
        }
        Totales t = borrador.getTotales();
        boolean ok = Dialogos.confirmar(this, "Emitir factura",
                "<html>Se emitirá la factura <b>" + facturacion.siguienteNumero() + "</b> por <b>"
                        + Formato.moneda(t.total()) + "</b>.<br>Una vez emitida no se puede modificar.</html>",
                "Emitir");
        if (!ok) {
            return;
        }
        try {
            Factura f = facturacion.emitir(borrador);
            vaciar(false);
            Notificacion.mostrar(this, "Factura " + f.getNumero() + " emitida", Notificacion.Tipo.EXITO);
            new DialogoFactura(javax.swing.SwingUtilities.getWindowAncestor(this), f, exportador).setVisible(true);
        } catch (ExcepcionValidacion e) {
            Notificacion.mostrar(this, e.getMessage(), Notificacion.Tipo.ADVERTENCIA);
        } catch (ExcepcionPersistencia e) {
            Dialogos.error(this, "No se pudo guardar la factura",
                    e.getMessage() + "\nLa factura no fue emitida; tus datos siguen en pantalla.");
        }
    }

    private void vaciar(boolean preguntar) {
        if (preguntar && !borrador.estaVacio()
                && !Dialogos.confirmar(this, "Vaciar factura", "¿Quitar todos los productos de la factura?", "Vaciar")) {
            return;
        }
        if (tablaLineas.isEditing()) {
            tablaLineas.getCellEditor().cancelCellEditing();
        }
        borrador.limpiar();
        campoCliente.setText("");
        campoDocumento.setText("");
        campoCliente.setError(false);
        campoDocumento.setError(false);
        comboDescuento.setSelectedItem(TipoDescuento.NINGUNO);
        comboIva.setSelectedItem(TasaIva.GENERAL);
        cantidad.setValor(1);
        refrescar();
    }

    /** Vuelve a pintar el detalle y los totales a partir del borrador. */
    private void refrescar() {
        modeloLineas.fireTableDataChanged();
        tarjetasDetalle.show(contenedorDetalle, borrador.estaVacio() ? "vacio" : "datos");
        Totales t = borrador.getTotales();
        lblSubtotal.setText(Formato.moneda(t.subtotal()));
        lblDescuento.setText(t.descuento().signum() == 0 ? Formato.moneda(t.descuento()) : "- " + Formato.moneda(t.descuento()));
        lblDescuento.setForeground(t.descuento().signum() == 0 ? Tema.TEXTO : Tema.EXITO);
        lblBase.setText(Formato.moneda(t.baseGravable()));
        lblIvaTitulo.setText("IVA " + Formato.porcentaje(borrador.getTasaIva().getPorcentaje()));
        lblIva.setText(Formato.moneda(t.iva()));
        lblTotal.setText(Formato.moneda(t.total()));
        int unidades = borrador.getLineas().stream().mapToInt(LineaFactura::cantidad).sum();
        int lineas = borrador.getLineas().size();
        lblUnidades.setText(lineas == 0 ? "Sin productos"
                : lineas + (lineas == 1 ? " producto · " : " productos · ") + unidades + (unidades == 1 ? " unidad" : " unidades"));
        botonEmitir.setEnabled(!borrador.estaVacio());
        actualizarNumero();
    }

    private void actualizarNumero() {
        numeroFactura.setText(facturacion.siguienteNumero());
    }

    // ------------------------------------------------------------ utilidades

    private static JLabel valorResumen() {
        JLabel l = Tema.etiqueta(Formato.moneda(BigDecimal.ZERO), Tema.fuente(Font.BOLD, 13f), Tema.TEXTO);
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        return l;
    }

    private static JPanel filaResumen(String titulo, JLabel valor) {
        return filaResumen(Tema.etiqueta(titulo, Tema.fuenteNormal(), Tema.TEXTO_SECUNDARIO), valor);
    }

    private static JPanel filaResumen(JLabel titulo, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(Tema.margen(4, 0, 4, 0));
        p.add(titulo, BorderLayout.WEST);
        p.add(valor, BorderLayout.EAST);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        return p;
    }

    private static JComponent separador() {
        JPanel s = new JPanel();
        s.setBackground(Tema.BORDE);
        s.setAlignmentX(LEFT_ALIGNMENT);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        s.setPreferredSize(new Dimension(1, 1));
        return s;
    }

    private static AbstractAction accion(Runnable r) {
        return new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                r.run();
            }
        };
    }

    private static DocumentListener alCambiar(Runnable r) {
        return new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                r.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                r.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                r.run();
            }
        };
    }

    // --------------------------------------------------------- clases internas

    /** Modelo de la tabla de líneas; solo la cantidad es editable. */
    private final class ModeloLineas extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNAS = {"Producto", "Precio", "Cant.", "Importe", ""};

        @Override
        public int getRowCount() {
            return borrador.getLineas().size();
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
        public boolean isCellEditable(int fila, int columna) {
            return columna == 2;
        }

        @Override
        public Object getValueAt(int fila, int columna) {
            LineaFactura l = borrador.getLineas().get(fila);
            return switch (columna) {
                case 0 -> l.nombreProducto();
                case 1 -> l.precioUnitario();
                case 2 -> l.cantidad();
                case 3 -> l.importe();
                default -> "";
            };
        }

        @Override
        public void setValueAt(Object valor, int fila, int columna) {
            if (columna != 2 || fila >= borrador.getLineas().size()) {
                return;
            }
            try {
                int nueva = Integer.parseInt(String.valueOf(valor).trim());
                borrador.cambiarCantidad(fila, nueva);
            } catch (NumberFormatException e) {
                Notificacion.mostrar(tablaLineas, "La cantidad debe ser un número entero", Notificacion.Tipo.ADVERTENCIA);
            } catch (ExcepcionValidacion e) {
                Notificacion.mostrar(tablaLineas, e.getMessage(), Notificacion.Tipo.ADVERTENCIA);
            }
            javax.swing.SwingUtilities.invokeLater(PanelFacturacion.this::refrescar);
        }
    }

    /** Dibuja el icono de papelera en la última columna. */
    private static final class RenderizadorQuitar extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;
        private final Icono icono = new Icono(Icono.Tipo.ELIMINAR, 16, Tema.PELIGRO);

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, "", sel, false, fila, col);
            l.setIcon(icono);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setToolTipText("Quitar de la factura");
            l.setBackground(sel ? Tema.FILA_SELECCION : (fila % 2 == 0 ? Tema.SUPERFICIE : Tema.FILA_ALTERNA));
            return l;
        }
    }

    /** Celda de la lista del catálogo: nombre y código a la izquierda, precio a la derecha. */
    private static final class RenderizadorProducto extends JPanel implements ListCellRenderer<Producto> {

        private static final long serialVersionUID = 1L;
        private final JLabel nombre = Tema.etiqueta(" ", Tema.fuente(Font.BOLD, 13f), Tema.TEXTO);
        private final JLabel codigo = Tema.etiqueta(" ", Tema.fuente(Font.PLAIN, 11.5f), Tema.TEXTO_SECUNDARIO);
        private final JLabel precio = Tema.etiqueta(" ", Tema.fuente(Font.BOLD, 13f), Tema.PRIMARIO);

        RenderizadorProducto() {
            super(new BorderLayout(10, 0));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE), Tema.margen(8, 12, 8, 12)));
            JPanel textos = new JPanel(new GridLayout(2, 1));
            textos.setOpaque(false);
            textos.add(nombre);
            textos.add(codigo);
            add(textos, BorderLayout.CENTER);
            add(precio, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Producto> lista, Producto p, int indice,
                                                      boolean seleccionado, boolean foco) {
            nombre.setText(UtilTexto.recortar(p.getNombre(), 26));
            codigo.setText(p.getCodigo());
            precio.setText(Formato.moneda(p.getPrecio()));
            setBackground(seleccionado ? Tema.PRIMARIO_SUAVE : Tema.SUPERFICIE);
            setToolTipText(p.getNombre());
            return this;
        }
    }
}
