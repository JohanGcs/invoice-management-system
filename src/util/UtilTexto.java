package util;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Utilidades de texto compartidas por todas las capas de la aplicación.
 *
 * <p>Centraliza la normalización de entradas del usuario, la comparación de
 * textos sin distinguir mayúsculas ni tildes y la lectura de números escritos
 * con las convenciones colombianas (punto para miles y coma para decimales).</p>
 */
public final class UtilTexto {

    /** Número con punto como separador de miles, p. ej. {@code 1.250.000}. */
    private static final Pattern MILES_CON_PUNTO = Pattern.compile("-?\\d{1,3}(\\.\\d{3})+");

    /** Número con coma como separador de miles, p. ej. {@code 1,250,000}. */
    private static final Pattern MILES_CON_COMA = Pattern.compile("-?\\d{1,3}(,\\d{3})+");

    /** Número decimal canónico, ya sin separadores de miles. */
    private static final Pattern DECIMAL_CANONICO = Pattern.compile("-?\\d+(\\.\\d+)?");

    private UtilTexto() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Elimina espacios al inicio y al final y colapsa los espacios internos.
     *
     * @param texto texto a normalizar (puede ser {@code null})
     * @return el texto normalizado; nunca {@code null}
     */
    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.strip().replaceAll("\\s+", " ");
    }

    /**
     * Indica si el texto es {@code null} o solo contiene espacios.
     *
     * @param texto texto a evaluar
     * @return {@code true} si no hay contenido útil
     */
    public static boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    /**
     * Genera una clave de comparación en minúsculas y sin tildes, de modo que
     * "Café" y "cafe" se consideren iguales.
     *
     * @param texto texto original
     * @return clave de búsqueda
     */
    public static String claveBusqueda(String texto) {
        String descompuesto = Normalizer.normalize(normalizar(texto), Normalizer.Form.NFD);
        return descompuesto.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /**
     * Indica si {@code texto} contiene {@code filtro} sin distinguir
     * mayúsculas ni tildes. Un filtro vacío coincide con cualquier texto.
     *
     * @param texto  texto donde buscar
     * @param filtro texto buscado
     * @return {@code true} si hay coincidencia
     */
    public static boolean contiene(String texto, String filtro) {
        return claveBusqueda(texto).contains(claveBusqueda(filtro));
    }

    /**
     * Convierte a {@link BigDecimal} un número escrito por el usuario.
     *
     * <p>Acepta el símbolo {@code $}, el signo {@code %} y espacios. Reglas:</p>
     * <ul>
     *   <li>Con punto y coma, el último separador que aparece es el decimal
     *       ({@code 1.250,50} y {@code 1,250.50} valen 1250.5).</li>
     *   <li>Con una sola coma, la coma es decimal ({@code 12,5}).</li>
     *   <li>Con puntos agrupando de a tres cifras, son miles ({@code 12.500}).</li>
     *   <li>En otro caso, el punto es decimal ({@code 12.5}).</li>
     * </ul>
     *
     * @param texto texto ingresado
     * @return valor numérico
     * @throws NumberFormatException si el texto está vacío o no es un número
     */
    public static BigDecimal parsearDecimal(String texto) {
        if (estaVacio(texto)) {
            throw new NumberFormatException("El valor está vacío.");
        }
        String t = texto.strip()
                .replace("$", "")
                .replace("%", "")
                .replaceAll("[\\s\\u00A0]", "");

        int puntos = contar(t, '.');
        int comas = contar(t, ',');
        if (puntos > 0 && comas > 0) {
            t = t.lastIndexOf(',') > t.lastIndexOf('.')
                    ? t.replace(".", "").replace(',', '.')
                    : t.replace(",", "");
        } else if (comas == 1) {
            t = t.replace(',', '.');
        } else if (comas > 1 && MILES_CON_COMA.matcher(t).matches()) {
            t = t.replace(",", "");
        } else if (puntos > 0 && MILES_CON_PUNTO.matcher(t).matches()) {
            t = t.replace(".", "");
        }

        if (!DECIMAL_CANONICO.matcher(t).matches()) {
            throw new NumberFormatException("Formato numérico inválido: " + texto);
        }
        return new BigDecimal(t);
    }

    /**
     * Escapa los caracteres especiales de HTML para mostrar texto del usuario
     * dentro de etiquetas Swing con formato HTML.
     *
     * @param texto texto plano
     * @return texto seguro para HTML
     */
    public static String escaparHtml(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("\n", "<br>");
    }

    /**
     * Recorta un texto a una longitud máxima añadiendo puntos suspensivos.
     *
     * @param texto  texto original
     * @param maximo longitud máxima (mínimo 1)
     * @return texto recortado
     */
    public static String recortar(String texto, int maximo) {
        String t = texto == null ? "" : texto;
        if (t.length() <= maximo) {
            return t;
        }
        return t.substring(0, Math.max(0, maximo - 1)) + "…";
    }

    private static int contar(String texto, char caracter) {
        int total = 0;
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) == caracter) {
                total++;
            }
        }
        return total;
    }
}
