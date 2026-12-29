package modelo;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Pattern;
import util.UtilTexto;

/**
 * Producto del catálogo: código único, nombre y precio unitario.
 *
 * <p>Es inmutable: para modificar un producto se crea una instancia nueva con
 * el mismo código. Todas las reglas de validación viven aquí para que ninguna
 * capa pueda construir un producto inválido.</p>
 */
public final class Producto {

    /** Longitud máxima permitida para el nombre. */
    public static final int LONGITUD_MAXIMA_NOMBRE = 80;

    /** Precio unitario máximo aceptado. */
    public static final BigDecimal PRECIO_MAXIMO = new BigDecimal("999999999999.99");

    /** Formato válido de código: letras, números y guiones (1 a 20). */
    private static final Pattern PATRON_CODIGO = Pattern.compile("[A-Za-z0-9-]{1,20}");

    private final String codigo;
    private final String nombre;
    private final BigDecimal precio;

    /**
     * Crea un producto validando todos sus datos.
     *
     * @param codigo código único, p. ej. {@code P-0001}
     * @param nombre nombre visible del producto
     * @param precio precio unitario mayor que cero
     * @throws ExcepcionValidacion si algún dato es inválido
     */
    public Producto(String codigo, String nombre, BigDecimal precio) {
        this.codigo = validarCodigo(codigo);
        this.nombre = validarNombre(nombre);
        this.precio = validarPrecio(precio);
    }

    /**
     * Valida y normaliza un código de producto.
     *
     * @param codigo código a validar
     * @return código sin espacios sobrantes
     * @throws ExcepcionValidacion si el formato no es válido
     */
    public static String validarCodigo(String codigo) {
        String c = UtilTexto.normalizar(codigo);
        if (!PATRON_CODIGO.matcher(c).matches()) {
            throw new ExcepcionValidacion("El código de producto «" + c + "» no es válido.");
        }
        return c;
    }

    /**
     * Valida y normaliza el nombre de un producto.
     *
     * @param nombre nombre a validar
     * @return nombre normalizado
     * @throws ExcepcionValidacion si está vacío o es demasiado largo
     */
    public static String validarNombre(String nombre) {
        String n = UtilTexto.normalizar(nombre);
        if (n.isEmpty()) {
            throw new ExcepcionValidacion("El nombre del producto es obligatorio.");
        }
        if (n.length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new ExcepcionValidacion(
                    "El nombre no puede superar " + LONGITUD_MAXIMA_NOMBRE + " caracteres.");
        }
        return n;
    }

    /**
     * Valida un precio y lo redondea a dos decimales.
     *
     * @param precio precio a validar
     * @return precio redondeado
     * @throws ExcepcionValidacion si es nulo, no positivo o excesivo
     */
    public static BigDecimal validarPrecio(BigDecimal precio) {
        if (precio == null) {
            throw new ExcepcionValidacion("El precio es obligatorio.");
        }
        BigDecimal redondeado = Dinero.redondear(precio);
        if (redondeado.signum() <= 0) {
            throw new ExcepcionValidacion("El precio debe ser mayor que cero.");
        }
        if (redondeado.compareTo(PRECIO_MAXIMO) > 0) {
            throw new ExcepcionValidacion("El precio supera el máximo permitido.");
        }
        return redondeado;
    }

    /** @return código único del producto */
    public String getCodigo() {
        return codigo;
    }

    /** @return nombre del producto */
    public String getNombre() {
        return nombre;
    }

    /** @return precio unitario con dos decimales */
    public BigDecimal getPrecio() {
        return precio;
    }

    /** Dos productos son iguales si comparten código. */
    @Override
    public boolean equals(Object otro) {
        return this == otro || (otro instanceof Producto p && codigo.equals(p.codigo));
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    /** Devuelve el nombre, útil para listas y combos de la interfaz. */
    @Override
    public String toString() {
        return nombre;
    }
}
