package modelo;

import java.math.BigDecimal;

/**
 * Tarifas de IVA vigentes en Colombia.
 */
public enum TasaIva {

    /** Bienes exentos o excluidos. */
    EXENTO("0", "Exento (0 %)"),

    /** Tarifa diferencial. */
    REDUCIDA("5", "Reducida (5 %)"),

    /** Tarifa general. */
    GENERAL("19", "General (19 %)");

    private final BigDecimal porcentaje;
    private final String etiqueta;

    TasaIva(String porcentaje, String etiqueta) {
        this.porcentaje = new BigDecimal(porcentaje);
        this.etiqueta = etiqueta;
    }

    /** @return porcentaje en escala 0–100 */
    public BigDecimal getPorcentaje() {
        return porcentaje;
    }

    /**
     * Calcula el impuesto sobre una base gravable.
     *
     * @param base base gravable
     * @return impuesto redondeado a dos decimales
     */
    public BigDecimal liquidar(BigDecimal base) {
        return Dinero.redondear(base.multiply(porcentaje).divide(Dinero.CIEN, Dinero.ESCALA + 4, Dinero.REDONDEO));
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
