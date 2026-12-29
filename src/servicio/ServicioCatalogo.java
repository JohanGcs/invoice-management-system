package servicio;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import modelo.ExcepcionValidacion;
import modelo.Producto;
import persistencia.RepositorioProductos;
import util.UtilTexto;

/**
 * Casos de uso del catálogo de productos: registrar, editar, eliminar y
 * buscar.
 *
 * <p>Aplica las reglas que involucran a varios productos (códigos
 * consecutivos y nombres únicos) y avisa a las vistas de cada cambio.</p>
 */
public final class ServicioCatalogo {

    /** Formato de los códigos generados automáticamente. */
    private static final Pattern PATRON_CODIGO_AUTO = Pattern.compile("P-(\\d+)");

    private final RepositorioProductos repositorio;
    private final Notificador notificador = new Notificador();

    /**
     * @param repositorio almacenamiento del catálogo
     */
    public ServicioCatalogo(RepositorioProductos repositorio) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio");
    }

    /** @return notificador de cambios del catálogo */
    public Notificador getNotificador() {
        return notificador;
    }

    /** @return productos ordenados alfabéticamente por nombre */
    public List<Producto> listar() {
        return repositorio.listar().stream()
                .sorted(Comparator.comparing(p -> UtilTexto.claveBusqueda(p.getNombre())))
                .toList();
    }

    /**
     * Filtra productos por código o nombre, sin distinguir mayúsculas ni tildes.
     *
     * @param filtro texto buscado (vacío devuelve todo el catálogo)
     * @return productos que coinciden
     */
    public List<Producto> buscar(String filtro) {
        return listar().stream()
                .filter(p -> UtilTexto.contiene(p.getNombre(), filtro) || UtilTexto.contiene(p.getCodigo(), filtro))
                .toList();
    }

    /** @return cantidad de productos del catálogo */
    public int contar() {
        return repositorio.listar().size();
    }

    /**
     * Registra un producto nuevo con un código consecutivo.
     *
     * @param nombre nombre del producto
     * @param precio precio unitario
     * @return producto creado
     * @throws ExcepcionValidacion si los datos son inválidos o el nombre ya existe
     */
    public synchronized Producto registrar(String nombre, BigDecimal precio) {
        String nombreValido = Producto.validarNombre(nombre);
        verificarNombreUnico(nombreValido, null);
        Producto producto = new Producto(siguienteCodigo(), nombreValido, precio);
        repositorio.guardar(producto);
        notificador.notificar();
        return producto;
    }

    /**
     * Modifica nombre y precio de un producto existente. Las facturas ya
     * emitidas no cambian, porque guardan su propia copia de los datos.
     *
     * @param codigo código del producto
     * @param nombre nuevo nombre
     * @param precio nuevo precio
     * @return producto actualizado
     * @throws ExcepcionValidacion si el producto no existe, los datos son
     *                             inválidos o el nombre pertenece a otro producto
     */
    public synchronized Producto actualizar(String codigo, String nombre, BigDecimal precio) {
        if (repositorio.buscarPorCodigo(codigo).isEmpty()) {
            throw new ExcepcionValidacion("El producto " + codigo + " ya no existe.");
        }
        String nombreValido = Producto.validarNombre(nombre);
        verificarNombreUnico(nombreValido, codigo);
        Producto actualizado = new Producto(codigo, nombreValido, precio);
        repositorio.guardar(actualizado);
        notificador.notificar();
        return actualizado;
    }

    /**
     * Elimina un producto del catálogo.
     *
     * @param codigo código del producto
     * @throws ExcepcionValidacion si el producto no existe
     */
    public synchronized void eliminar(String codigo) {
        if (!repositorio.eliminar(codigo)) {
            throw new ExcepcionValidacion("El producto " + codigo + " ya no existe.");
        }
        notificador.notificar();
    }

    private void verificarNombreUnico(String nombre, String codigoPropio) {
        String clave = UtilTexto.claveBusqueda(nombre);
        boolean repetido = repositorio.listar().stream()
                .anyMatch(p -> !p.getCodigo().equals(codigoPropio)
                        && UtilTexto.claveBusqueda(p.getNombre()).equals(clave));
        if (repetido) {
            throw new ExcepcionValidacion("Ya existe un producto llamado «" + nombre + "».");
        }
    }

    private String siguienteCodigo() {
        int mayor = 0;
        for (Producto p : repositorio.listar()) {
            Matcher m = PATRON_CODIGO_AUTO.matcher(p.getCodigo());
            if (m.matches()) {
                try {
                    mayor = Math.max(mayor, Integer.parseInt(m.group(1)));
                } catch (NumberFormatException ignorado) {
                    // Código con demasiados dígitos: no participa en el consecutivo.
                }
            }
        }
        return String.format("P-%04d", mayor + 1);
    }
}
