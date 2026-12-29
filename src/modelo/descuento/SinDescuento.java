package modelo.descuento;

import java.math.BigDecimal;
import modelo.Dinero;

/**
 * Ausencia de descuento (patrón <em>Null Object</em>): evita manejar
 * referencias {@code null} en el cálculo de la factura.
 */
public enum SinDescuento implements Descuento {

    /** Única instancia. */
    INSTANCIA;

    @Override
    public BigDecimal calcular(BigDecimal subtotal) {
        return Dinero.CERO;
    }

    @Override
    public String descripcion() {
        return "Sin descuento";
    }

    @Override
    public TipoDescuento tipo() {
        return TipoDescuento.NINGUNO;
    }

    @Override
    public BigDecimal valor() {
        return Dinero.CERO;
    }
}
