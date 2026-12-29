package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Reglas comunes para manejar valores monetarios.
 *
 * <p>Todos los importes se representan con {@link BigDecimal} (nunca con
 * {@code double}, que introduce errores de redondeo) y se redondean a dos
 * decimales con redondeo comercial {@link RoundingMode#HALF_UP}.</p>
 */
public final class Dinero {

    /** Cantidad de decimales de los importes. */
    public static final int ESCALA = 2;

    /** Modo de redondeo comercial. */
    public static final RoundingMode REDONDEO = RoundingMode.HALF_UP;

    /** Cero con la escala monetaria. */
    public static final BigDecimal CERO = BigDecimal.ZERO.setScale(ESCALA, REDONDEO);

    /** Cien, usado en cálculos de porcentajes. */
    public static final BigDecimal CIEN = new BigDecimal("100");

    private Dinero() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Redondea un valor a la escala monetaria.
     *
     * @param valor valor a redondear (no {@code null})
     * @return valor con dos decimales
     */
    public static BigDecimal redondear(BigDecimal valor) {
        return Objects.requireNonNull(valor, "valor").setScale(ESCALA, REDONDEO);
    }
}
