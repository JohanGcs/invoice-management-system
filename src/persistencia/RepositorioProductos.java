package persistencia;

import java.util.List;
import java.util.Optional;
import modelo.Producto;

/**
 * Almacenamiento del catálogo de productos.
 *
 * <p>Las capas superiores dependen de esta interfaz y no de una tecnología
 * concreta, lo que permite cambiar el archivo de texto por una base de datos
 * o usar una implementación en memoria en las pruebas.</p>
 */
public interface RepositorioProductos {

    /** @return todos los productos, en orden de registro */
    List<Producto> listar();

    /**
     * @param codigo código buscado
     * @return el producto, si existe
     */
    Optional<Producto> buscarPorCodigo(String codigo);

    /**
     * Inserta un producto nuevo o reemplaza el existente con el mismo código.
     *
     * @param producto producto a guardar
     * @throws ExcepcionPersistencia si no se pudo guardar
     */
    void guardar(Producto producto);

    /**
     * Elimina un producto.
     *
     * @param codigo código del producto
     * @return {@code true} si existía y fue eliminado
     * @throws ExcepcionPersistencia si no se pudo guardar el cambio
     */
    boolean eliminar(String codigo);
}
