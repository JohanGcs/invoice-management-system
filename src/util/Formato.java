package util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formateo de valores para mostrar al usuario: moneda colombiana, números,
 * porcentajes y fechas.
 *
 * <p>{@link DecimalFormat} no es seguro entre hilos, por eso cada hilo usa su
 * propia instancia mediante {@link ThreadLocal}.</p>
 */
public final class Formato {

    /** Configuración regional de Colombia. */
    public static final Locale LOCALE_CO = Locale.forLanguageTag("es-CO");

    private static final ThreadLocal<DecimalFormat> MONEDA =
            ThreadLocal.withInitial(() -> crear("$ #,##0.00"));

    private static final ThreadLocal<DecimalFormat> NUMERO =
            ThreadLocal.withInitial(() -> crear("#,##0.##"));

    private static final DateTimeFormatter FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", LOCALE_CO);

    private static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", LOCALE_CO);

    private Formato() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Formatea un valor como moneda, p. ej. {@code $ 12.500,00}.
     *
     * @param valor valor a formatear ({@code null} se muestra como cero)
     * @return texto con formato de moneda
     */
    public static String moneda(BigDecimal valor) {
        return MONEDA.get().format(valor == null ? BigDecimal.ZERO : valor);
    }

    /**
     * Formatea un número con separador de miles y hasta dos decimales.
     *
     * @param valor valor a formatear
     * @return texto formateado
     */
    public static String numero(BigDecimal valor) {
        return NUMERO.get().format(valor == null ? BigDecimal.ZERO : valor);
    }

    /**
     * Formatea un porcentaje, p. ej. {@code 12,5 %}.
     *
     * @param valor porcentaje en escala 0–100
     * @return texto formateado
     */
    public static String porcentaje(BigDecimal valor) {
        return numero(valor) + " %";
    }

    /**
     * Formatea fecha y hora en formato corto {@code dd/MM/yyyy HH:mm}.
     *
     * @param fecha fecha a formatear
     * @return texto formateado, o cadena vacía si es {@code null}
     */
    public static String fechaHora(LocalDateTime fecha) {
        return fecha == null ? "" : FECHA_HORA.format(fecha);
    }

    /**
     * Formatea una fecha en formato largo, p. ej. "lunes, 4 de mayo de 2026",
     * con la primera letra en mayúscula.
     *
     * @param fecha fecha a formatear
     * @return texto formateado
     */
    public static String fechaLarga(LocalDate fecha) {
        String texto = FECHA_LARGA.format(fecha);
        return texto.isEmpty() ? texto : Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    private static DecimalFormat crear(String patron) {
        DecimalFormatSymbols simbolos = DecimalFormatSymbols.getInstance(LOCALE_CO);
        simbolos.setDecimalSeparator(',');
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat(patron, simbolos);
        formato.setRoundingMode(RoundingMode.HALF_UP);
        return formato;
    }
}
