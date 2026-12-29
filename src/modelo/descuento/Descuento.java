package modelo.descuento;

import java.math.BigDecimal;

/**
 * Regla de descuento aplicable al subtotal de una factura.
 *
 * <p>Es una interfaz sellada: solo existen las variantes conocidas, lo que
 * permite a la persistencia y a la interfaz tratarlas de forma exhaustiva.
 * Toda implementación garantiza que el monto calculado está entre cero y el
 * subtotal, de modo que el total nunca resulta negativo.</p>
 */
public sealed interface Descuento permits SinDescuento, DescuentoFijo, DescuentoPorcentual {

    /**
     * Calcula el monto a descontar.
     *
     * @param subtotal suma de las líneas antes de descuento (no negativa)
     * @return monto de descuento, entre cero y {@code subtotal}, con dos decimales
     */
    BigDecimal calcular(BigDecimal subtotal);

    /** @return descripción legible, p. ej. "10 %" o "$ 5.000,00" */
    String descripcion();

    /** @return tipo de descuento, usado en la persistencia y en la interfaz */
    TipoDescuento tipo();

    /** @return valor configurado (monto fijo o porcentaje; cero si no hay descuento) */
    BigDecimal valor();

    /**
     * Construye el descuento correspondiente a un tipo y un valor.
     *
     * @param tipo  tipo de descuento
     * @param valor monto o porcentaje; se ignora si el tipo es {@link TipoDescuento#NINGUNO}
     * @return descuento creado
     */
    static Descuento crear(TipoDescuento tipo, BigDecimal valor) {
        return switch (tipo) {
            case NINGUNO -> SinDescuento.INSTANCIA;
            case FIJO -> new DescuentoFijo(valor);
            case PORCENTUAL -> new DescuentoPorcentual(valor);
        };
    }
}
