package servicio;

import java.math.BigDecimal;
import java.util.List;

/**
 * Indicadores de ventas mostrados en el panel de inicio.
 *
 * @param facturasEmitidas cantidad total de facturas
 * @param ventasTotales    suma de los totales de todas las facturas
 * @param ventasHoy        suma de los totales de las facturas de hoy
 * @param facturasHoy      cantidad de facturas emitidas hoy
 * @param ticketPromedio   valor promedio por factura
 * @param masVendidos      productos con más unidades vendidas (máximo cinco)
 */
public record Estadisticas(int facturasEmitidas, BigDecimal ventasTotales, BigDecimal ventasHoy,
                           int facturasHoy, BigDecimal ticketPromedio, List<ProductoVendido> masVendidos) {

    /**
     * Resumen de ventas de un producto.
     *
     * @param nombre   nombre del producto
     * @param unidades unidades vendidas
     * @param importe  valor vendido antes de descuentos e impuestos
     */
    public record ProductoVendido(String nombre, int unidades, BigDecimal importe) {
    }
}
