package modelo.descuento;

import java.math.BigDecimal;
import modelo.Dinero;
import modelo.ExcepcionValidacion;
import util.Formato;

/**
 * Descuento que resta un porcentaje del subtotal (10 significa 10 %).
 *
 * @param porcentaje porcentaje en el rango (0, 100]
 */
public record DescuentoPorcentual(BigDecimal porcentaje) implements Descuento {

    /**
     * Valida el porcentaje.
     *
     * @throws ExcepcionValidacion si está fuera del rango (0, 100]
     */
    public DescuentoPorcentual {
        if (porcentaje == null || porcentaje.signum() <= 0) {
            throw new ExcepcionValidacion("El porcentaje de descuento debe ser mayor que cero.");
        }
        if (porcentaje.compareTo(Dinero.CIEN) > 0) {
            throw new ExcepcionValidacion("El porcentaje de descuento no puede superar el 100 %.");
        }
        porcentaje = Dinero.redondear(porcentaje);
    }

    @Override
    public BigDecimal calcular(BigDecimal subtotal) {
        if (subtotal == null || subtotal.signum() <= 0) {
            return Dinero.CERO;
        }
        return Dinero.redondear(subtotal.multiply(porcentaje).divide(Dinero.CIEN, Dinero.ESCALA + 4, Dinero.REDONDEO));
    }

    @Override
    public String descripcion() {
        return Formato.porcentaje(porcentaje);
    }

    @Override
    public TipoDescuento tipo() {
        return TipoDescuento.PORCENTUAL;
    }

    @Override
    public BigDecimal valor() {
        return porcentaje;
    }
}
