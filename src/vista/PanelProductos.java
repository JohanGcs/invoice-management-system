package vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import modelo.ExcepcionValidacion;
import modelo.Producto;
import persistencia.ExcepcionPersistencia;
import servicio.ServicioCatalogo;
import util.UtilTexto;
import vista.componentes.BotonModerno;
import vista.componentes.CampoTexto;
import vista.componentes.Dialogos;
import vista.componentes.EstadoVacio;
import vista.componentes.FormularioCampo;
import vista.componentes.Icono;
import vista.componentes.Notificacion;
import vista.componentes.PanelTarjeta;
import vista.componentes.RenderizadorCelda;
import vista.componentes.Tema;

/**
 * Gestión del catálogo: listado con búsqueda en vivo y formulario para
 * registrar, editar y eliminar productos.
 */
public class PanelProductos extends PanelSeccion {

    private static final long serialVersionUID = 1L;

    private final transient ServicioCatalogo catalogo;

    private final ModeloProductos modelo = new ModeloProductos();
    private final JTable tabla = new JTable(modelo);
    private final CampoTexto buscador = new CampoTexto("Buscar por nombre o código…", Icono.Tipo.BUSCAR);
    private final JLabel contador = Tema.etiqueta(" ", Tema.fuentePequena(), Tema.TEXTO_SECUNDARIO);
    private final CardLayout tarjetasLista = new CardLayout();
    private final JPanel contenedorLista = new JPanel(tarjetasLista);
    private final EstadoVacio vacio = new EstadoVacio(Icono.Tipo.PRODUCTOS, "No hay productos",
            "Registra tu primer producto con el formulario.");

    private final JLabel tituloFormulario = Tema.etiqueta("Nuevo producto", Tema.fuenteSubtitulo(), Tema.TEXTO);
    private final JLabel codigoFormulario = Tema.etiqueta("Se asignará un código automáticamente",
            Tema.fuente(Font.PLAIN, 12f), Tema.TEXTO_SECUNDARIO);
    private final CampoTexto campoNombre = new CampoTexto("Ej. Café molido 500 g", Icono.Tipo.ETIQUETA)
            .conLimite(Producto.LONGITUD_MAXIMA_NOMBRE);
    private final CampoTexto campoPrecio = new CampoTexto("Ej. 12.500", Icono.Tipo.DINERO).conLimite(20);
    private final JLabel mensajeError = Tema.etiqueta(" ", Tema.fuente(Font.PLAIN, 12f), Tema.PELIGRO);
    private final BotonModerno botonGuardar = new BotonModerno("Registrar", Icono.Tipo.CHECK, BotonModerno.Variante.PRIMARIO);
    private final BotonModerno botonEliminar = new BotonModerno("Eliminar", Icono.Tipo.ELIMINAR, BotonModerno.Variante.PELIGRO);

    /** Código del producto en edición; {@code null} si se está creando uno nuevo. */
    private String codigoEnEdicion;

    /**
     * @param catalogo servicio del catálogo
     */
    public PanelProductos(ServicioCatalogo catalogo) {
        super("Productos", "Administra el catálogo y los precios de venta");
        this.catalogo = catalogo;

        BotonModerno nuevo = new BotonModerno("Nuevo producto", Icono.Tipo.AGREGAR, BotonModerno.Variante.PRIMARIO);
        nuevo.addActionListener(e -> prepararNuevo());
        agregarAccion(nuevo);

        JPanel cuerpo = new JPanel(new BorderLayout(18, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(crearListado(), BorderLayout.CENTER);
        cuerpo.add(crearFormulario(), BorderLayout.EAST);
        setContenido(cuerpo);

        catalogo.getNotificador().suscribir(this::recargar);
        recargar();
        prepararNuevo();
    }

    @Override
    public void alMostrar() {
        recargar();
        campoNombre.requestFocusInWindow();
    }

    // -------------------------------------------------------------- listado

    private JComponent crearListado() {
        PanelTarjeta tarjeta = new PanelTarjeta(new BorderLayout(0, 14), 18);

        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setOpaque(false);
        buscador.setPreferredSize(new Dimension(320, Tema.ALTO_CONTROL));
        barra.add(buscador, BorderLayout.WEST);
        barra.add(contador, BorderLayout.EAST);
        tarjeta.add(barra, BorderLayout.NORTH);

        Tema.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setCellRenderer(new RenderizadorCelda(SwingConstants.LEFT, false, Tema.TEXTO_SECUNDARIO));
        tabla.getColumnModel().getColumn(1).setCellRenderer(new RenderizadorCelda(SwingConstants.LEFT, true, null));
        tabla.getColumnModel().getColumn(2).setCellRenderer(new RenderizadorCelda(SwingConstants.RIGHT));
        tabla.getColumnModel().getColumn(0).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(0).setMaxWidth(120);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(320);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(150);
        TableRowSorter<ModeloProductos> ordenador = new TableRowSorter<>(modelo);
        ordenador.setComparator(1, (a, b) -> UtilTexto.claveBusqueda(a.toString())
                .compareTo(UtilTexto.claveBusqueda(b.toString())));
        tabla.setRowSorter(ordenador);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Producto p = seleccionado();
                // Si ya se está editando ese producto no se recarga, para no
                // descartar lo que el usuario esté escribiendo.
                if (p != null && !p.getCodigo().equals(codigoEnEdicion)) {
                    cargarEnFormulario(p);
                }
            }
        });
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    campoNombre.requestFocusInWindow();
                }
            }
        });
        tabla.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "eliminar");
        tabla.getActionMap().put("eliminar", accion(this::eliminar));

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

        contenedorLista.setOpaque(false);
        contenedorLista.add(Tema.desplazable(tabla), "datos");
        contenedorLista.add(vacio, "vacio");
        tarjeta.add(contenedorLista, BorderLayout.CENTER);
        return tarjeta;
    }

    // ----------------------------------------------------------- formulario

    private JComponent crearFormulario() {
        PanelTarjeta tarjeta = new PanelTarjeta(new BorderLayout(), 22);
        tarjeta.setPreferredSize(new Dimension(360, 0));

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        tituloFormulario.setAlignmentX(LEFT_ALIGNMENT);
        codigoFormulario.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(tituloFormulario);
        contenido.add(Box.createVerticalStrut(4));
        contenido.add(codigoFormulario);
        contenido.add(Box.createVerticalStrut(18));
        JPanel separador = new JPanel();
        separador.setBackground(Tema.BORDE);
        separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separador.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(separador);
        contenido.add(Box.createVerticalStrut(18));

        contenido.add(new FormularioCampo("Nombre del producto", campoNombre,
                "Máximo " + Producto.LONGITUD_MAXIMA_NOMBRE + " caracteres"));
        contenido.add(Box.createVerticalStrut(16));
        contenido.add(new FormularioCampo("Precio unitario (COP)", campoPrecio,
                "Acepta 12500, 12.500 o 12.500,50"));
        contenido.add(Box.createVerticalStrut(12));
        mensajeError.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(mensajeError);
        contenido.add(Box.createVerticalStrut(12));

        JPanel botones = new JPanel(new GridLayout(1, 2, 10, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(LEFT_ALIGNMENT);
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, Tema.ALTO_CONTROL));
        BotonModerno cancelar = new BotonModerno("Limpiar", Icono.Tipo.REINICIAR, BotonModerno.Variante.SECUNDARIO);
        cancelar.addActionListener(e -> prepararNuevo());
        botones.add(cancelar);
        botones.add(botonGuardar);
        contenido.add(botones);
        contenido.add(Box.createVerticalStrut(10));

        botonEliminar.setAlignmentX(LEFT_ALIGNMENT);
        botonEliminar.setMaximumSize(new Dimension(Integer.MAX_VALUE, Tema.ALTO_CONTROL));
        contenido.add(botonEliminar);

        botonGuardar.addActionListener(e -> guardar());
        botonEliminar.addActionListener(e -> eliminar());
        campoNombre.addActionListener(e -> campoPrecio.requestFocusInWindow());
        campoPrecio.addActionListener(e -> guardar());

        tarjeta.add(contenido, BorderLayout.NORTH);
        return tarjeta;
    }

    // ------------------------------------------------------------- acciones

    private void prepararNuevo() {
        codigoEnEdicion = null;
        tabla.clearSelection();
        tituloFormulario.setText("Nuevo producto");
        codigoFormulario.setText("Se asignará un código automáticamente");
        botonGuardar.setText("Registrar");
        botonEliminar.setVisible(false);
        campoNombre.setText("");
        campoPrecio.setText("");
        limpiarErrores();
        campoNombre.requestFocusInWindow();
    }

    private void cargarEnFormulario(Producto p) {
        codigoEnEdicion = p.getCodigo();
        tituloFormulario.setText("Editar producto");
        codigoFormulario.setText("Código " + p.getCodigo());
        botonGuardar.setText("Guardar");
        botonEliminar.setVisible(true);
        campoNombre.setText(p.getNombre());
        campoPrecio.setText(util.Formato.numero(p.getPrecio()));
        limpiarErrores();
    }

    private void guardar() {
        limpiarErrores();
        BigDecimal precio;
        try {
            precio = UtilTexto.parsearDecimal(campoPrecio.getText());
        } catch (NumberFormatException e) {
            mostrarError(campoPrecio, "Escribe un precio válido, por ejemplo 12.500");
            return;
        }
        try {
            if (codigoEnEdicion == null) {
                Producto p = catalogo.registrar(campoNombre.getText(), precio);
                Notificacion.mostrar(this, "Producto «" + p.getNombre() + "» registrado", Notificacion.Tipo.EXITO);
                prepararNuevo();
            } else {
                Producto p = catalogo.actualizar(codigoEnEdicion, campoNombre.getText(), precio);
                Notificacion.mostrar(this, "Cambios guardados en «" + p.getNombre() + "»", Notificacion.Tipo.EXITO);
                seleccionar(p.getCodigo());
            }
        } catch (ExcepcionValidacion e) {
            boolean dePrecio = e.getMessage().toLowerCase().contains("precio");
            mostrarError(dePrecio ? campoPrecio : campoNombre, e.getMessage());
        } catch (ExcepcionPersistencia e) {
            Dialogos.error(this, "No se pudo guardar", e.getMessage());
        }
    }

    private void eliminar() {
        if (codigoEnEdicion == null) {
            return;
        }
        String nombre = campoNombre.getText();
        boolean ok = Dialogos.confirmar(this, "Eliminar producto",
                "<html>¿Eliminar <b>" + UtilTexto.escaparHtml(nombre) + "</b> del catálogo?<br>"
                        + "Las facturas ya emitidas no se verán afectadas.</html>", "Eliminar");
        if (!ok) {
            return;
        }
        try {
            catalogo.eliminar(codigoEnEdicion);
            Notificacion.mostrar(this, "Producto eliminado", Notificacion.Tipo.INFO);
            prepararNuevo();
        } catch (ExcepcionValidacion | ExcepcionPersistencia e) {
            Dialogos.error(this, "No se pudo eliminar", e.getMessage());
        }
    }

    private void recargar() {
        String codigoSeleccionado = codigoEnEdicion;
        List<Producto> productos = catalogo.buscar(buscador.getText());
        modelo.setProductos(productos);
        int total = catalogo.contar();
        contador.setText(productos.size() == total
                ? total + (total == 1 ? " producto" : " productos")
                : productos.size() + " de " + total);
        if (total == 0) {
            vacio.setTextos("No hay productos", "Registra tu primer producto con el formulario.");
        } else {
            vacio.setTextos("Sin resultados", "Ningún producto coincide con «" + UtilTexto.recortar(buscador.getText(), 30) + "».");
        }
        tarjetasLista.show(contenedorLista, productos.isEmpty() ? "vacio" : "datos");
        if (codigoSeleccionado != null) {
            seleccionar(codigoSeleccionado);
        }
    }

    private void seleccionar(String codigo) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (modelo.get(i).getCodigo().equals(codigo)) {
                int vista = tabla.convertRowIndexToView(i);
                if (vista >= 0) {
                    tabla.setRowSelectionInterval(vista, vista);
                    tabla.scrollRectToVisible(tabla.getCellRect(vista, 0, true));
                }
                return;
            }
        }
    }

    private Producto seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : modelo.get(tabla.convertRowIndexToModel(fila));
    }

    private void mostrarError(CampoTexto campo, String mensaje) {
        campo.setError(true);
        mensajeError.setText(mensaje);
        campo.requestFocusInWindow();
    }

    private void limpiarErrores() {
        campoNombre.setError(false);
        campoPrecio.setError(false);
        mensajeError.setText(" ");
    }

    private static javax.swing.Action accion(Runnable r) {
        return new javax.swing.AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                r.run();
            }
        };
    }

    /** Modelo de tabla de solo lectura para el listado de productos. */
    private static final class ModeloProductos extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNAS = {"Código", "Nombre", "Precio"};

        private transient List<Producto> productos = new ArrayList<>();

        void setProductos(List<Producto> nuevos) {
            productos = new ArrayList<>(nuevos);
            fireTableDataChanged();
        }

        Producto get(int fila) {
            return productos.get(fila);
        }

        @Override
        public int getRowCount() {
            return productos.size();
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
            return columna == 2 ? BigDecimal.class : String.class;
        }

        @Override
        public Object getValueAt(int fila, int columna) {
            Producto p = productos.get(fila);
            return switch (columna) {
                case 0 -> p.getCodigo();
                case 1 -> p.getNombre();
                default -> p.getPrecio();
            };
        }
    }
}
