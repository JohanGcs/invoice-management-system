package persistencia;

import java.util.ArrayList;
import java.util.List;

/**
 * Codifica y decodifica registros de texto separados por tabulador.
 *
 * <p>Los campos se escapan para que un tabulador, un salto de línea o una
 * barra invertida dentro de un nombre no rompan el formato del archivo:</p>
 * <ul>
 *   <li>{@code \} se guarda como {@code \\}</li>
 *   <li>tabulador se guarda como {@code \t}</li>
 *   <li>salto de línea se guarda como {@code \n}</li>
 *   <li>retorno de carro se guarda como {@code \r}</li>
 * </ul>
 */
public final class CodificadorTexto {

    /** Separador de campos. */
    public static final char SEPARADOR = '\t';

    private CodificadorTexto() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Une varios campos en una línea, escapando cada uno.
     *
     * @param campos valores a unir ({@code null} se guarda vacío)
     * @return línea codificada
     */
    public static String codificar(String... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            escapar(campos[i] == null ? "" : campos[i], sb);
        }
        return sb.toString();
    }

    /**
     * Separa una línea en sus campos y deshace el escape.
     *
     * @param linea línea codificada
     * @return campos decodificados
     * @throws IllegalArgumentException si la línea contiene una secuencia de
     *                                  escape inválida
     */
    public static List<String> decodificar(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == SEPARADOR) {
                campos.add(actual.toString());
                actual.setLength(0);
            } else if (c == '\\') {
                if (i + 1 >= linea.length()) {
                    throw new IllegalArgumentException("Escape incompleto al final de la línea.");
                }
                char siguiente = linea.charAt(++i);
                actual.append(switch (siguiente) {
                    case '\\' -> '\\';
                    case 't' -> '\t';
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    default -> throw new IllegalArgumentException("Secuencia de escape inválida: \\" + siguiente);
                });
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString());
        return campos;
    }

    private static void escapar(String valor, StringBuilder destino) {
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            switch (c) {
                case '\\' -> destino.append("\\\\");
                case '\t' -> destino.append("\\t");
                case '\n' -> destino.append("\\n");
                case '\r' -> destino.append("\\r");
                default -> destino.append(c);
            }
        }
    }
}
