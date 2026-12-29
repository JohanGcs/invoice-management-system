package persistencia;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import modelo.Producto;

/**
 * Catálogo de productos guardado en un archivo de texto UTF-8.
 *
 * <p>Formato: una línea por producto con los campos
 * {@code codigo TAB nombre TAB precio}. Las líneas vacías y las que empiezan
 * por {@code #} se ignoran. Los datos se mantienen en memoria y el archivo se
 * reescribe de forma atómica después de cada cambio; si la escritura falla,
 * el cambio en memoria se revierte para no quedar desincronizado.</p>
 *
 * <p>Los métodos son {@code synchronized}, por lo que la clase es segura entre
 * hilos.</p>
 */
public final class RepositorioProductosArchivo implements RepositorioProductos {

    private static final Logger LOG = Logger.getLogger(RepositorioProductosArchivo.class.getName());

    private static final String CABECERA = "# Catálogo de productos — codigo<TAB>nombre<TAB>precio";

    private final Path archivo;
    private final Map<String, Producto> productos = new LinkedHashMap<>();

    /**
     * Abre el catálogo y carga su contenido.
     *
     * @param archivo ruta del archivo (se crea al guardar si no existe)
     * @throws ExcepcionPersistencia si el archivo existe pero no se puede leer
     */
    public RepositorioProductosArchivo(Path archivo) {
        this.archivo = Objects.requireNonNull(archivo, "archivo");
        cargar();
    }

    @Override
    public synchronized List<Producto> listar() {
        return List.copyOf(productos.values());
    }

    @Override
    public synchronized Optional<Producto> buscarPorCodigo(String codigo) {
        return Optional.ofNullable(productos.get(codigo));
    }

    @Override
    public synchronized void guardar(Producto producto) {
        Objects.requireNonNull(producto, "producto");
        Producto anterior = productos.put(producto.getCodigo(), producto);
        try {
            escribir();
        } catch (ExcepcionPersistencia e) {
            if (anterior == null) {
                productos.remove(producto.getCodigo());
            } else {
                productos.put(anterior.getCodigo(), anterior);
            }
            throw e;
        }
    }

    @Override
    public synchronized boolean eliminar(String codigo) {
        Map<String, Producto> copia = new LinkedHashMap<>(productos);
        if (productos.remove(codigo) == null) {
            return false;
        }
        try {
            escribir();
        } catch (ExcepcionPersistencia e) {
            productos.clear();
            productos.putAll(copia);
            throw e;
        }
        return true;
    }

    private void cargar() {
        List<String> lineas = ArchivoTexto.leerLineas(archivo);
        int invalidas = 0;
        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea.isBlank() || linea.startsWith("#")) {
                continue;
            }
            try {
                List<String> c = CodificadorTexto.decodificar(linea);
                if (c.size() != 3) {
                    throw new IllegalArgumentException("Se esperaban 3 campos y hay " + c.size());
                }
                Producto p = new Producto(c.get(0), c.get(1), new BigDecimal(c.get(2)));
                productos.put(p.getCodigo(), p);
            } catch (RuntimeException e) {
                invalidas++;
                int numeroLinea = i + 1;
                LOG.warning(() -> "Línea " + numeroLinea + " de " + archivo + " ignorada: " + e.getMessage());
            }
        }
        if (invalidas > 0) {
            ArchivoTexto.respaldar(archivo);
        }
    }

    private void escribir() {
        List<String> lineas = new ArrayList<>(productos.size() + 1);
        lineas.add(CABECERA);
        for (Producto p : productos.values()) {
            lineas.add(CodificadorTexto.codificar(p.getCodigo(), p.getNombre(), p.getPrecio().toPlainString()));
        }
        ArchivoTexto.escribirLineas(archivo, lineas);
    }
}
