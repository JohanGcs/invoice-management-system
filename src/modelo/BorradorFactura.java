package modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import modelo.descuento.Descuento;
import modelo.descuento.SinDescuento;

/**
 * Factura en construcción.
 *
 * <p>Permite agregar productos (agrupando las unidades del mismo código en una
 * sola línea), cambiar cantidades, quitar líneas y configurar descuento e IVA.
 * Cuando está lista, {@link #emitir(String, LocalDateTime)} produce la
 * {@link Factura} inmutable definitiva.</p>
 *
 * <p>No es segura entre hilos; se usa únicamente desde la interfaz gráfica.</p>
 */
public final class BorradorFactura {

    /** Cantidad máxima de líneas distintas por factura. */
    public static final int LINEAS_MAXIMAS = 200;

    private final List<LineaFactura> lineas = new ArrayList<>();
    private Cliente cliente = Cliente.CONSUMIDOR_FINAL;
    private Descuento descuento = SinDescuento.INSTANCIA;
    private TasaIva tasaIva = TasaIva.GENERAL;

    /**
     * Agrega unidades de un producto. Si ya existe una línea con el mismo
     * código, suma la cantidad a esa línea.
     *
     * @param producto producto del catálogo
     * @param cantidad unidades a agregar
     * @throws ExcepcionValidacion si la cantidad resultante es inválida o se
     *                             supera el número máximo de líneas
     */
    public void agregar(Producto producto, int cantidad) {
        Objects.requireNonNull(producto, "producto");
        LineaFactura.validarCantidad(cantidad);
        int indice = indiceDe(producto.getCodigo());
        if (indice >= 0) {
            LineaFactura actual = lineas.get(indice);
            lineas.set(indice, actual.conCantidad(actual.cantidad() + cantidad));
            return;
        }
        if (lineas.size() >= LINEAS_MAXIMAS) {
            throw new ExcepcionValidacion("Una factura admite como máximo " + LINEAS_MAXIMAS + " productos distintos.");
        }
        lineas.add(LineaFactura.de(producto, cantidad));
    }

    /**
     * Cambia la cantidad de una línea.
     *
     * @param indice   posición de la línea
     * @param cantidad nueva cantidad
     */
    public void cambiarCantidad(int indice, int cantidad) {
        Objects.checkIndex(indice, lineas.size());
        lineas.set(indice, lineas.get(indice).conCantidad(cantidad));
    }

    /**
     * Quita una línea.
     *
     * @param indice posición de la línea
     */
    public void quitar(int indice) {
        Objects.checkIndex(indice, lineas.size());
        lineas.remove(indice);
    }

    /** Vacía el borrador y restablece cliente, descuento e IVA. */
    public void limpiar() {
        lineas.clear();
        cliente = Cliente.CONSUMIDOR_FINAL;
        descuento = SinDescuento.INSTANCIA;
        tasaIva = TasaIva.GENERAL;
    }

    /**
     * Genera la factura definitiva.
     *
     * @param numero número asignado
     * @param fecha  fecha de emisión
     * @return factura inmutable
     * @throws ExcepcionValidacion si el borrador está vacío
     */
    public Factura emitir(String numero, LocalDateTime fecha) {
        return new Factura(numero, fecha, cliente, lineas, descuento, tasaIva);
    }

    /** @return totales calculados con el contenido actual */
    public Totales getTotales() {
        return Totales.calcular(lineas, descuento, tasaIva);
    }

    /** @return líneas actuales (vista inmodificable) */
    public List<LineaFactura> getLineas() {
        return Collections.unmodifiableList(lineas);
    }

    /** @return {@code true} si no hay líneas */
    public boolean estaVacio() {
        return lineas.isEmpty();
    }

    /** @return cliente asignado */
    public Cliente getCliente() {
        return cliente;
    }

    /** @param cliente cliente de la factura (no {@code null}) */
    public void setCliente(Cliente cliente) {
        this.cliente = Objects.requireNonNull(cliente, "cliente");
    }

    /** @return descuento configurado */
    public Descuento getDescuento() {
        return descuento;
    }

    /** @param descuento descuento a aplicar ({@code null} equivale a ninguno) */
    public void setDescuento(Descuento descuento) {
        this.descuento = descuento == null ? SinDescuento.INSTANCIA : descuento;
    }

    /** @return tasa de IVA configurada */
    public TasaIva getTasaIva() {
        return tasaIva;
    }

    /** @param tasaIva tasa de IVA (no {@code null}) */
    public void setTasaIva(TasaIva tasaIva) {
        this.tasaIva = Objects.requireNonNull(tasaIva, "tasaIva");
    }

    private int indiceDe(String codigo) {
        for (int i = 0; i < lineas.size(); i++) {
            if (lineas.get(i).codigoProducto().equals(codigo)) {
                return i;
            }
        }
        return -1;
    }
}
