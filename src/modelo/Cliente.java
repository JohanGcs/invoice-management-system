package modelo;

import java.util.regex.Pattern;
import util.UtilTexto;

/**
 * Datos del cliente al que se emite una factura.
 *
 * <p>Si no se indica nombre se usa "Consumidor final". El documento (cédula o
 * NIT) es opcional.</p>
 *
 * @param nombre    nombre o razón social
 * @param documento documento de identidad; cadena vacía si no se indicó
 */
public record Cliente(String nombre, String documento) {

    /** Formato permitido del documento: letras, números, puntos y guiones. */
    private static final Pattern PATRON_DOCUMENTO = Pattern.compile("[0-9A-Za-z.\\-]*");

    /** Nombre usado cuando no se identifica al cliente. */
    public static final String NOMBRE_POR_DEFECTO = "Consumidor final";

    /** Longitud máxima del nombre. */
    public static final int LONGITUD_MAXIMA_NOMBRE = 100;

    /** Longitud máxima del documento. */
    public static final int LONGITUD_MAXIMA_DOCUMENTO = 20;

    /** Cliente genérico sin identificar. */
    public static final Cliente CONSUMIDOR_FINAL = new Cliente(NOMBRE_POR_DEFECTO, "");

    /**
     * Normaliza y valida los datos del cliente.
     *
     * @throws ExcepcionValidacion si el nombre o el documento son inválidos
     */
    public Cliente {
        nombre = UtilTexto.normalizar(nombre);
        documento = UtilTexto.normalizar(documento).replace(" ", "");
        if (nombre.isEmpty()) {
            nombre = NOMBRE_POR_DEFECTO;
        }
        if (nombre.length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new ExcepcionValidacion(
                    "El nombre del cliente no puede superar " + LONGITUD_MAXIMA_NOMBRE + " caracteres.");
        }
        if (documento.length() > LONGITUD_MAXIMA_DOCUMENTO) {
            throw new ExcepcionValidacion(
                    "El documento no puede superar " + LONGITUD_MAXIMA_DOCUMENTO + " caracteres.");
        }
        if (!PATRON_DOCUMENTO.matcher(documento).matches()) {
            throw new ExcepcionValidacion("El documento solo admite letras, números, puntos y guiones.");
        }
    }

    /** @return {@code true} si el cliente tiene documento registrado */
    public boolean tieneDocumento() {
        return !documento.isEmpty();
    }
}
