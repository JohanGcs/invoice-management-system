package persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Operaciones seguras de lectura y escritura de archivos de texto UTF-8.
 *
 * <p>La escritura es <strong>atómica</strong>: se escribe primero un archivo
 * temporal y luego se renombra sobre el original. Si el programa se cierra a
 * mitad de la escritura, el archivo original queda intacto.</p>
 */
final class ArchivoTexto {

    private static final Logger LOG = Logger.getLogger(ArchivoTexto.class.getName());

    private static final DateTimeFormatter SELLO = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private ArchivoTexto() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Lee todas las líneas de un archivo. Si no existe, devuelve una lista vacía.
     *
     * @param archivo ruta del archivo
     * @return líneas leídas
     * @throws ExcepcionPersistencia si el archivo existe pero no se puede leer
     */
    static List<String> leerLineas(Path archivo) {
        if (!Files.exists(archivo)) {
            return List.of();
        }
        try {
            return Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ExcepcionPersistencia("No se pudo leer el archivo " + archivo.toAbsolutePath(), e);
        }
    }

    /**
     * Reemplaza el contenido de un archivo de forma atómica.
     *
     * @param archivo ruta del archivo
     * @param lineas  contenido a escribir
     * @throws ExcepcionPersistencia si no se pudo escribir
     */
    static void escribirLineas(Path archivo, List<String> lineas) {
        Path destino = archivo.toAbsolutePath();
        try {
            Files.createDirectories(destino.getParent());
            Path temporal = Files.createTempFile(destino.getParent(), destino.getFileName().toString(), ".tmp");
            try {
                Files.write(temporal, lineas, StandardCharsets.UTF_8);
                mover(temporal, destino);
            } finally {
                Files.deleteIfExists(temporal);
            }
        } catch (IOException e) {
            throw new ExcepcionPersistencia("No se pudo guardar el archivo " + destino, e);
        }
    }

    /**
     * Copia un archivo dañado junto al original con un sello de fecha, para que
     * el usuario no pierda información cuando se descartan registros inválidos.
     *
     * @param archivo archivo a respaldar
     */
    static void respaldar(Path archivo) {
        Path copia = archivo.resolveSibling(
                archivo.getFileName() + ".respaldo-" + SELLO.format(LocalDateTime.now()));
        try {
            Files.copy(archivo, copia, StandardCopyOption.REPLACE_EXISTING);
            LOG.warning(() -> "Se encontraron registros inválidos. Copia de seguridad: " + copia.toAbsolutePath());
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "No se pudo respaldar " + archivo, e);
        }
    }

    private static void mover(Path origen, Path destino) throws IOException {
        try {
            Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
