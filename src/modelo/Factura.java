package modelo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import modelo.descuento.Descuento;

/**
 * Factura emitida.
 *
 * <p>Es inmutable: una vez emitida no se modifica. Los totales se calculan una
 * sola vez al construirla, a partir de las líneas, el descuento y la tasa de
 * IVA, por lo que siempre son coherentes con su contenido. Para armar una
 * factura paso a paso se usa {@link BorradorFactura}.</p>
 */
public final class Factura {

    /** Formato del número de factura: prefijo {@code FAC-} y seis dígitos. */
    private static final Pattern PATRON_NUMERO = Pattern.compile("FAC-\\d{6}");

    private final String numero;
    private final LocalDateTime fechaEmision;
    private final Cliente cliente;
    private final List<LineaFactura> lineas;
    private final Descuento descuento;
    private final TasaIva tasaIva;
    private final Totales totales;

    /**
     * Crea una factura validando su contenido.
     *
     * @param numero       número consecutivo, p. ej. {@code FAC-000001}
     * @param fechaEmision fecha y hora de emisión
     * @param cliente      cliente facturado
     * @param lineas       líneas de la factura (al menos una)
     * @param descuento    descuento aplicado
     * @param tasaIva      tasa de IVA aplicada
     * @throws ExcepcionValidacion si el número no es válido o no hay líneas
     */
    public Factura(String numero, LocalDateTime fechaEmision, Cliente cliente,
                   List<LineaFactura> lineas, Descuento descuento, TasaIva tasaIva) {
        if (numero == null || !PATRON_NUMERO.matcher(numero).matches()) {
            throw new ExcepcionValidacion("Número de factura inválido: " + numero);
        }
        if (lineas == null || lineas.isEmpty()) {
            throw new ExcepcionValidacion("La factura debe tener al menos un producto.");
        }
        this.numero = numero;
        this.fechaEmision = Objects.requireNonNull(fechaEmision, "fechaEmision");
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.lineas = List.copyOf(lineas);
        this.descuento = Objects.requireNonNull(descuento, "descuento");
        this.tasaIva = Objects.requireNonNull(tasaIva, "tasaIva");
        this.totales = Totales.calcular(this.lineas, descuento, tasaIva);
    }

    /**
     * Construye el número de factura correspondiente a un consecutivo.
     *
     * @param consecutivo número secuencial (1 o más)
     * @return número con formato {@code FAC-000001}
     */
    public static String formatearNumero(int consecutivo) {
        if (consecutivo < 1 || consecutivo > 999_999) {
            throw new ExcepcionValidacion("Consecutivo de factura fuera de rango: " + consecutivo);
        }
        return String.format("FAC-%06d", consecutivo);
    }

    /**
     * Extrae el consecutivo de un número de factura.
     *
     * @param numero número con formato {@code FAC-000001}
     * @return consecutivo numérico
     */
    public static int extraerConsecutivo(String numero) {
        return Integer.parseInt(numero.substring(4));
    }

    /** @return número de la factura */
    public String getNumero() {
        return numero;
    }

    /** @return fecha y hora de emisión */
    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    /** @return cliente facturado */
    public Cliente getCliente() {
        return cliente;
    }

    /** @return líneas de la factura (lista inmodificable) */
    public List<LineaFactura> getLineas() {
        return lineas;
    }

    /** @return descuento aplicado */
    public Descuento getDescuento() {
        return descuento;
    }

    /** @return tasa de IVA aplicada */
    public TasaIva getTasaIva() {
        return tasaIva;
    }

    /** @return totales calculados */
    public Totales getTotales() {
        return totales;
    }

    /** @return total de unidades vendidas */
    public int getUnidades() {
        return lineas.stream().mapToInt(LineaFactura::cantidad).sum();
    }

    @Override
    public boolean equals(Object otro) {
        return this == otro || (otro instanceof Factura f && numero.equals(f.numero));
    }

    @Override
    public int hashCode() {
        return numero.hashCode();
    }

    @Override
    public String toString() {
        return numero;
    }
}
