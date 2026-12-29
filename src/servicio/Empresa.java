package servicio;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import util.UtilTexto;

/**
 * Datos del negocio que emite las facturas (encabezado del documento).
 *
 * <p>Se leen del archivo {@code empresa.properties} de la carpeta de datos. Si
 * el archivo no existe o le faltan claves, se usan valores de ejemplo. Claves
 * reconocidas: {@code nombre}, {@code nit}, {@code direccion}, {@code telefono},
 * {@code correo}.</p>
 *
 * @param nombre    razón social
 * @param nit       número de identificación tributaria
 * @param direccion dirección comercial
 * @param telefono  teléfono de contacto
 * @param correo    correo electrónico
 */
public record Empresa(String nombre, String nit, String direccion, String telefono, String correo) {

    private static final Logger LOG = Logger.getLogger(Empresa.class.getName());

    /** Datos usados cuando no hay configuración. */
    public static final Empresa POR_DEFECTO = new Empresa(
            "Mi Negocio S.A.S.", "900.000.000-0", "Calle 1 # 2-3, Bogotá D.C.",
            "(601) 000 0000", "contacto@minegocio.co");

    /**
     * Carga los datos de la empresa desde un archivo de propiedades UTF-8.
     *
     * @param archivo ruta de {@code empresa.properties}
     * @return datos leídos, completando con los valores por defecto
     */
    public static Empresa cargar(Path archivo) {
        if (!Files.exists(archivo)) {
            return POR_DEFECTO;
        }
        Properties p = new Properties();
        try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            p.load(lector);
        } catch (IOException | IllegalArgumentException e) {
            LOG.log(Level.WARNING, "No se pudo leer " + archivo + "; se usan datos por defecto", e);
            return POR_DEFECTO;
        }
        return new Empresa(
                valor(p, "nombre", POR_DEFECTO.nombre()),
                valor(p, "nit", POR_DEFECTO.nit()),
                valor(p, "direccion", POR_DEFECTO.direccion()),
                valor(p, "telefono", POR_DEFECTO.telefono()),
                valor(p, "correo", POR_DEFECTO.correo()));
    }

    private static String valor(Properties p, String clave, String defecto) {
        String v = UtilTexto.normalizar(p.getProperty(clave));
        return v.isEmpty() ? defecto : v;
    }
}
