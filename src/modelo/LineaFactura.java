package modelo;

import java.math.BigDecimal;
import util.UtilTexto;

/**
 * Línea (renglón) de una factura.
 *
 * <p>Guarda una copia del código, nombre y precio del producto en el momento
 * de facturar. Así, si luego se edita o elimina el producto del catálogo, las
 * facturas ya emitidas conservan los valores originales.</p>
 *
 * @param codigoProducto código del producto facturado
 * @param nombreProducto nombre del producto al facturar
 * @param precioUnitario precio unitario al facturar
 * @param cantidad       unidades vendidas (1 a {@link #CANTIDAD_MAXIMA})
 */
public record LineaFactura(String codigoProducto, String nombreProducto,
                           BigDecimal precioUnitario, int cantidad) {

    /** Unidades máximas permitidas en una línea. */
    public static final int CANTIDAD_MAXIMA = 9999;

    /**
     * Valida los datos de la línea.
     *
     * @throws ExcepcionValidacion si algún dato es inválido
     */
    public LineaFactura {
        if (UtilTexto.estaVacio(codigoProducto)) {
            throw new ExcepcionValidacion("La línea debe indicar el código del producto.");
        }
        codigoProducto = codigoProducto.strip();
        nombreProducto = Producto.validarNombre(nombreProducto);
        precioUnitario = Producto.validarPrecio(precioUnitario);
        validarCantidad(cantidad);
    }

    /**
     * Crea una línea a partir de un producto del catálogo.
     *
     * @param producto producto a facturar
     * @param cantidad unidades
     * @return nueva línea
     */
    public static LineaFactura de(Producto producto, int cantidad) {
        return new LineaFactura(producto.getCodigo(), producto.getNombre(), producto.getPrecio(), cantidad);
    }

    /**
     * Verifica que una cantidad esté dentro del rango permitido.
     *
     * @param cantidad cantidad a validar
     * @throws ExcepcionValidacion si está fuera de rango
     */
    public static void validarCantidad(int cantidad) {
        if (cantidad < 1) {
            throw new ExcepcionValidacion("La cantidad debe ser al menos 1.");
        }
        if (cantidad > CANTIDAD_MAXIMA) {
            throw new ExcepcionValidacion("La cantidad máxima por producto es " + CANTIDAD_MAXIMA + ".");
        }
    }

    /**
     * Devuelve una copia de la línea con otra cantidad.
     *
     * @param nuevaCantidad cantidad deseada
     * @return nueva línea
     */
    public LineaFactura conCantidad(int nuevaCantidad) {
        return new LineaFactura(codigoProducto, nombreProducto, precioUnitario, nuevaCantidad);
    }

    /** @return precio unitario × cantidad, redondeado a dos decimales */
    public BigDecimal importe() {
        return Dinero.redondear(precioUnitario.multiply(BigDecimal.valueOf(cantidad)));
    }
}
