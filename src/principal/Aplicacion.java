package principal;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import persistencia.ExcepcionPersistencia;
import persistencia.RepositorioFacturasArchivo;
import persistencia.RepositorioProductosArchivo;
import servicio.Empresa;
import servicio.ServicioCatalogo;
import servicio.ServicioFacturacion;
import vista.VentanaPrincipal;
import vista.componentes.Dialogos;
import vista.componentes.Tema;

/**
 * Punto de entrada de la aplicación.
 *
 * <p>Se encarga de la composición (crear repositorios, servicios y vistas y
 * conectarlos), de configurar el registro de eventos y de capturar cualquier
 * error no previsto para mostrarlo al usuario en lugar de cerrar el programa.</p>
 *
 * <p>La carpeta de datos es {@code datos/} dentro del directorio de trabajo.
 * Se puede cambiar con la propiedad del sistema {@code facturacion.datos}, por
 * ejemplo {@code java -Dfacturacion.datos=C:\Facturas -jar Facturacion.jar}.</p>
 */
public final class Aplicacion {

    private static final Logger LOG = Logger.getLogger(Aplicacion.class.getName());

    /** Propiedad del sistema que permite elegir la carpeta de datos. */
    public static final String PROPIEDAD_DATOS = "facturacion.datos";

    private Aplicacion() {
        // Clase de arranque: no se instancia.
    }

    /**
     * Inicia la aplicación.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        Path datos = Paths.get(System.getProperty(PROPIEDAD_DATOS, "datos")).toAbsolutePath().normalize();
        configurarRegistro(datos);
        Thread.setDefaultUncaughtExceptionHandler(Aplicacion::errorInesperado);

        SwingUtilities.invokeLater(() -> {
            Tema.instalar();
            try {
                Path archivoProductos = datos.resolve("productos.txt");
                boolean primerUso = !Files.exists(archivoProductos);

                ServicioCatalogo catalogo = new ServicioCatalogo(new RepositorioProductosArchivo(archivoProductos));
                ServicioFacturacion facturacion = new ServicioFacturacion(
                        new RepositorioFacturasArchivo(datos.resolve("facturas.txt")));
                Empresa empresa = Empresa.cargar(datos.resolve("empresa.properties"));

                if (primerUso) {
                    cargarProductosDeEjemplo(catalogo);
                }
                new VentanaPrincipal(catalogo, facturacion, empresa).setVisible(true);
                LOG.info(() -> "Aplicación iniciada. Datos en " + datos);
            } catch (ExcepcionPersistencia e) {
                LOG.log(Level.SEVERE, "No se pudieron cargar los datos", e);
                Dialogos.error(null, "Error al iniciar",
                        e.getMessage() + "\n\nVerifica los permisos de la carpeta:\n" + datos);
                System.exit(1);
            }
        });
    }

    /**
     * Registra algunos productos para que la aplicación no arranque vacía la
     * primera vez. Solo se ejecuta si todavía no existe el archivo del catálogo.
     */
    private static void cargarProductosDeEjemplo(ServicioCatalogo catalogo) {
        String[][] ejemplos = {
                {"Café molido 500 g", "18900"},
                {"Chocolate de mesa 250 g", "7450"},
                {"Arroz premium 1 kg", "5200"},
                {"Aceite de girasol 1 L", "13990"},
                {"Panela orgánica 1 kg", "6300"},
                {"Leche entera 1 L", "4650"},
        };
        for (String[] e : ejemplos) {
            catalogo.registrar(e[0], new BigDecimal(e[1]));
        }
        LOG.info("Primer uso: se registraron productos de ejemplo.");
    }

    /** Envía el registro de eventos a {@code datos/facturacion.log}. */
    private static void configurarRegistro(Path datos) {
        try {
            Files.createDirectories(datos);
            FileHandler archivo = new FileHandler(datos.resolve("facturacion.log").toString(), 1_000_000, 2, true);
            archivo.setFormatter(new SimpleFormatter());
            archivo.setEncoding("UTF-8");
            Logger.getLogger("").addHandler(archivo);
        } catch (IOException | SecurityException e) {
            LOG.log(Level.WARNING, "No se pudo crear el archivo de registro; se usará solo la consola", e);
        }
    }

    /** Muestra al usuario cualquier excepción no capturada y la deja registrada. */
    private static void errorInesperado(Thread hilo, Throwable error) {
        LOG.log(Level.SEVERE, "Error no controlado en el hilo " + hilo.getName(), error);
        Runnable aviso = () -> JOptionPane.showMessageDialog(null,
                "Ocurrió un error inesperado:\n" + error + "\n\nEl detalle quedó en el archivo facturacion.log.",
                "Error inesperado", JOptionPane.ERROR_MESSAGE);
        if (SwingUtilities.isEventDispatchThread()) {
            aviso.run();
        } else {
            SwingUtilities.invokeLater(aviso);
        }
    }
}
