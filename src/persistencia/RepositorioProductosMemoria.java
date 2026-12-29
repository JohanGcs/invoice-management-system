package persistencia;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import modelo.Producto;

/**
 * Catálogo de productos en memoria, sin persistencia. Útil para pruebas.
 */
public final class RepositorioProductosMemoria implements RepositorioProductos {

    private final Map<String, Producto> productos = new LinkedHashMap<>();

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
        productos.put(producto.getCodigo(), producto);
    }

    @Override
    public synchronized boolean eliminar(String codigo) {
        return productos.remove(codigo) != null;
    }
}
