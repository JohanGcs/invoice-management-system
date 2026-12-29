package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.print.PrinterException;
import java.io.File;
import java.nio.file.Path;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;
import modelo.Factura;
import persistencia.ExcepcionPersistencia;
import servicio.ExportadorFactura;
import vista.componentes.BotonModerno;
import vista.componentes.Dialogos;
import vista.componentes.Icono;
import vista.componentes.Notificacion;
import vista.componentes.PanelTarjeta;
import vista.componentes.Tema;

/**
 * Vista previa de una factura emitida, con opciones para imprimirla o
 * guardarla como archivo HTML.
 */
public class DialogoFactura extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient Factura factura;
    private final transient ExportadorFactura exportador;
    private final JEditorPane documento = new JEditorPane();

    /**
     * @param padre      ventana sobre la que se centra el diálogo
     * @param factura    factura a mostrar
     * @param exportador generador del documento
     */
    public DialogoFactura(Window padre, Factura factura, ExportadorFactura exportador) {
        super(padre, "Factura " + factura.getNumero(), ModalityType.APPLICATION_MODAL);
        this.factura = factura;
        this.exportador = exportador;

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Tema.FONDO);
        raiz.setBorder(Tema.margen(18, 18, 18, 18));

        documento.setContentType("text/html");
        documento.setEditable(false);
        documento.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        documento.setText(exportador.aHtml(factura));
        documento.setCaretPosition(0);

        PanelTarjeta hoja = new PanelTarjeta(new BorderLayout(), 6);
        hoja.add(Tema.desplazable(documento), BorderLayout.CENTER);
        raiz.add(hoja, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        BotonModerno imprimir = new BotonModerno("Imprimir", Icono.Tipo.IMPRIMIR, BotonModerno.Variante.SECUNDARIO);
        BotonModerno guardar = new BotonModerno("Guardar HTML", Icono.Tipo.GUARDAR, BotonModerno.Variante.SECUNDARIO);
        BotonModerno cerrar = new BotonModerno("Cerrar", null, BotonModerno.Variante.PRIMARIO);
        imprimir.addActionListener(e -> imprimir());
        guardar.addActionListener(e -> guardar());
        cerrar.addActionListener(e -> dispose());
        botones.add(imprimir);
        botones.add(guardar);
        botones.add(cerrar);
        raiz.add(botones, BorderLayout.SOUTH);

        setContentPane(raiz);
        getRootPane().setDefaultButton(cerrar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(new Dimension(760, 760));
        setMinimumSize(new Dimension(560, 480));
        setLocationRelativeTo(padre);
    }

    private void imprimir() {
        try {
            documento.print();
        } catch (PrinterException e) {
            Dialogos.error(this, "No se pudo imprimir", e.getMessage());
        }
    }

    private void guardar() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar factura");
        selector.setFileFilter(new FileNameExtensionFilter("Documento HTML (*.html)", "html"));
        selector.setSelectedFile(new File(factura.getNumero() + ".html"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File elegido = selector.getSelectedFile();
        if (!elegido.getName().toLowerCase().endsWith(".html")) {
            elegido = new File(elegido.getParentFile(), elegido.getName() + ".html");
        }
        if (elegido.exists() && !Dialogos.confirmar(this, "Reemplazar archivo",
                "El archivo " + elegido.getName() + " ya existe. ¿Deseas reemplazarlo?", "Reemplazar")) {
            return;
        }
        try {
            Path destino = elegido.toPath();
            exportador.guardarHtml(factura, destino);
            Notificacion.mostrar(this, "Factura guardada en " + destino.getFileName(), Notificacion.Tipo.EXITO);
        } catch (ExcepcionPersistencia e) {
            Dialogos.error(this, "No se pudo guardar", e.getMessage());
        }
    }
}
