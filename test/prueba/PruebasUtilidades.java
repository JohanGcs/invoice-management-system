package prueba;

import static prueba.Afirmar.d;
import static prueba.Afirmar.igual;
import static prueba.Afirmar.lanza;
import static prueba.Afirmar.verdadero;

import java.util.List;
import persistencia.CodificadorTexto;
import util.Formato;
import util.UtilTexto;

/** Pruebas de {@link UtilTexto}, {@link Formato} y {@link CodificadorTexto}. */
final class PruebasUtilidades {

    private PruebasUtilidades() {
    }

    static List<EjecutarPruebas.Caso> casos() {
        return List.of(
                new EjecutarPruebas.Caso("parsearDecimal acepta formatos colombianos e internacionales", () -> {
                    igual(d("12500"), UtilTexto.parsearDecimal("12500"));
                    igual(d("12500"), UtilTexto.parsearDecimal("12.500"));
                    igual(d("1250000"), UtilTexto.parsearDecimal("$ 1.250.000"));
                    igual(d("12500.5"), UtilTexto.parsearDecimal("12.500,50"));
                    igual(d("12500.5"), UtilTexto.parsearDecimal("12,500.50"));
                    igual(d("12.5"), UtilTexto.parsearDecimal("12,5"));
                    igual(d("12.5"), UtilTexto.parsearDecimal("12.5"));
                    igual(d("10"), UtilTexto.parsearDecimal("10 %"));
                }),
                new EjecutarPruebas.Caso("parsearDecimal rechaza texto inválido", () -> {
                    lanza(NumberFormatException.class, () -> UtilTexto.parsearDecimal(""));
                    lanza(NumberFormatException.class, () -> UtilTexto.parsearDecimal("abc"));
                    lanza(NumberFormatException.class, () -> UtilTexto.parsearDecimal("1e9"));
                    lanza(NumberFormatException.class, () -> UtilTexto.parsearDecimal("1..2"));
                }),
                new EjecutarPruebas.Caso("Búsqueda ignora mayúsculas y tildes", () -> {
                    verdadero(UtilTexto.contiene("Café Molido", "cafe"), "debería coincidir sin tilde");
                    verdadero(UtilTexto.contiene("Arroz", ""), "filtro vacío coincide siempre");
                    verdadero(!UtilTexto.contiene("Arroz", "leche"), "no debería coincidir");
                }),
                new EjecutarPruebas.Caso("Escape HTML evita inyección de etiquetas", () ->
                        igual("&lt;b&gt;x&amp;y&lt;/b&gt;", UtilTexto.escaparHtml("<b>x&y</b>"))),
                new EjecutarPruebas.Caso("Formato de moneda colombiano", () ->
                        igual("$ 1.250.000,50", Formato.moneda(d("1250000.5")))),
                new EjecutarPruebas.Caso("Codificador: ida y vuelta con caracteres especiales", () -> {
                    String[] campos = {"a\tb", "línea 1\nlínea 2", "barra \\ final\\", "", "retorno\r"};
                    List<String> vuelta = CodificadorTexto.decodificar(CodificadorTexto.codificar(campos));
                    igual(List.of(campos), vuelta);
                }),
                new EjecutarPruebas.Caso("Codificador rechaza escapes inválidos", () -> {
                    lanza(IllegalArgumentException.class, () -> CodificadorTexto.decodificar("abc\\"));
                    lanza(IllegalArgumentException.class, () -> CodificadorTexto.decodificar("a\\xb"));
                })
        );
    }
}
