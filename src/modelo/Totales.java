package modelo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import modelo.descuento.Descuento;

/**
 * Resultado del cálculo de una factura.
 *
 * <p>Orden de cálculo:</p>
 * <ol>
 *   <li>{@code subtotal} = suma de los importes de las líneas.</li>
 *   <li>{@code descuento} = regla de descuento aplicada al subtotal.</li>
 *   <li>{@code baseGravable} = subtotal − descuento.</li>
 *   <li>{@code iva} = baseGravable × tasa de IVA.</li>
 *   <li>{@code total} = baseGravable + iva.</li>
 * </ol>
 *
 * @param subtotal     suma de las líneas
 * @param descuento    monto descontado
 * @param baseGravable valor sobre el que se liquida el IVA
 * @param iva          impuesto liquidado
 * @param total        valor a pagar
 */
public record Totales(BigDecimal subtotal, BigDecimal descuento, BigDecimal baseGravable,
                      BigDecimal iva, BigDecimal total) {

    /** Totales de una factura sin líneas. */
    public static final Totales VACIOS =
            new Totales(Dinero.CERO, Dinero.CERO, Dinero.CERO, Dinero.CERO, Dinero.CERO);

    /**
     * Calcula los totales de un conjunto de líneas.
     *
     * @param lineas    líneas de la factura
     * @param descuento regla de descuento (no {@code null})
     * @param tasaIva   tasa de IVA aplicada
     * @return totales calculados
     */
    public static Totales calcular(List<LineaFactura> lineas, Descuento descuento, TasaIva tasaIva) {
        Objects.requireNonNull(lineas, "lineas");
        Objects.requireNonNull(descuento, "descuento");
        Objects.requireNonNull(tasaIva, "tasaIva");

        BigDecimal subtotal = Dinero.CERO;
        for (LineaFactura linea : lineas) {
            subtotal = subtotal.add(linea.importe());
        }
        BigDecimal montoDescuento = descuento.calcular(subtotal);
        BigDecimal base = Dinero.redondear(subtotal.subtract(montoDescuento));
        BigDecimal iva = tasaIva.liquidar(base);
        BigDecimal total = Dinero.redondear(base.add(iva));
        return new Totales(Dinero.redondear(subtotal), montoDescuento, base, iva, total);
    }
}
