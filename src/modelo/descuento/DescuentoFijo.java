package modelo.descuento;

import java.math.BigDecimal;
import modelo.Dinero;
import modelo.ExcepcionValidacion;
import util.Formato;

/**
 * Descuento que resta un monto fijo en pesos al subtotal.
 *
 * <p>Si el monto supera el subtotal, el descuento se limita al subtotal para
 * que el total nunca sea negativo.</p>
 *
 * @param monto monto a restar (mayor que cero)
 */
public record DescuentoFijo(BigDecimal monto) implements Descuento {

    /**
     * Valida el monto.
     *
     * @throws ExcepcionValidacion si el monto es nulo o no es positivo
     */
    public DescuentoFijo {
        if (monto == null || monto.signum() <= 0) {
            throw new ExcepcionValidacion("El descuento fijo debe ser mayor que cero.");
        }
        monto = Dinero.redondear(monto);
    }

    @Override
    public BigDecimal calcular(BigDecimal subtotal) {
        if (subtotal == null || subtotal.signum() <= 0) {
            return Dinero.CERO;
        }
        return Dinero.redondear(monto.min(subtotal));
    }

    @Override
    public String descripcion() {
        return Formato.moneda(monto);
    }

    @Override
    public TipoDescuento tipo() {
        return TipoDescuento.FIJO;
    }

    @Override
    public BigDecimal valor() {
        return monto;
    }
}
