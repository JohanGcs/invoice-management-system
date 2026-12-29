package persistencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import modelo.Factura;

/**
 * Historial de facturas en memoria, sin persistencia. Útil para pruebas.
 */
public final class RepositorioFacturasMemoria implements RepositorioFacturas {

    private final List<Factura> facturas = new ArrayList<>();

    @Override
    public synchronized List<Factura> listar() {
        return List.copyOf(facturas);
    }

    @Override
    public synchronized void agregar(Factura factura) {
        Objects.requireNonNull(factura, "factura");
        if (facturas.contains(factura)) {
            throw new IllegalArgumentException("Ya existe la factura " + factura.getNumero());
        }
        facturas.add(factura);
    }
}
