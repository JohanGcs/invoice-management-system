package modelo.descuento;

/**
 * Tipos de descuento soportados por la facturación.
 */
public enum TipoDescuento {

    /** La factura no tiene descuento. */
    NINGUNO("Sin descuento"),

    /** Se resta un monto fijo en pesos. */
    FIJO("Valor fijo ($)"),

    /** Se resta un porcentaje del subtotal. */
    PORCENTUAL("Porcentaje (%)");

    private final String etiqueta;

    TipoDescuento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return texto mostrado en la interfaz */
    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
