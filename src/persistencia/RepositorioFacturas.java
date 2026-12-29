package persistencia;

import java.util.List;
import modelo.Factura;

/**
 * Almacenamiento de las facturas emitidas.
 *
 * <p>Las facturas emitidas no se modifican ni se eliminan; solo se agregan.</p>
 */
public interface RepositorioFacturas {

    /** @return todas las facturas, en orden de emisión */
    List<Factura> listar();

    /**
     * Agrega una factura emitida.
     *
     * @param factura factura nueva
     * @throws ExcepcionPersistencia si no se pudo guardar
     * @throws IllegalArgumentException si ya existe una factura con ese número
     */
    void agregar(Factura factura);
}
