package servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import modelo.BorradorFactura;
import modelo.Dinero;
import modelo.Factura;
import modelo.LineaFactura;
import persistencia.RepositorioFacturas;
import servicio.Estadisticas.ProductoVendido;
import util.UtilTexto;

/**
 * Casos de uso de facturación: emitir facturas, consultar el historial y
 * calcular los indicadores de ventas.
 */
public final class ServicioFacturacion {

    /** Cantidad de productos incluidos en el ranking de más vendidos. */
    private static final int TOP_PRODUCTOS = 5;

    private final RepositorioFacturas repositorio;
    private final Clock reloj;
    private final Notificador notificador = new Notificador();

    /**
     * Crea el servicio con el reloj del sistema.
     *
     * @param repositorio almacenamiento de facturas
     */
    public ServicioFacturacion(RepositorioFacturas repositorio) {
        this(repositorio, Clock.systemDefaultZone());
    }

    /**
     * Crea el servicio con un reloj específico (útil en pruebas).
     *
     * @param repositorio almacenamiento de facturas
     * @param reloj       fuente de la fecha y hora actuales
     */
    public ServicioFacturacion(RepositorioFacturas repositorio, Clock reloj) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio");
        this.reloj = Objects.requireNonNull(reloj, "reloj");
    }

    /** @return notificador de cambios del historial */
    public Notificador getNotificador() {
        return notificador;
    }

    /**
     * Emite una factura a partir de un borrador, asignándole el siguiente
     * número consecutivo y la fecha actual.
     *
     * @param borrador factura en construcción (no vacía)
     * @return factura emitida y guardada
     * @throws modelo.ExcepcionValidacion si el borrador está vacío
     * @throws persistencia.ExcepcionPersistencia si no se pudo guardar
     */
    public synchronized Factura emitir(BorradorFactura borrador) {
        Objects.requireNonNull(borrador, "borrador");
        LocalDateTime ahora = LocalDateTime.now(reloj).truncatedTo(ChronoUnit.SECONDS);
        Factura factura = borrador.emitir(siguienteNumero(), ahora);
        repositorio.agregar(factura);
        notificador.notificar();
        return factura;
    }

    /** @return número que recibirá la próxima factura */
    public synchronized String siguienteNumero() {
        int mayor = repositorio.listar().stream()
                .mapToInt(f -> Factura.extraerConsecutivo(f.getNumero()))
                .max()
                .orElse(0);
        return Factura.formatearNumero(mayor + 1);
    }

    /** @return facturas de la más reciente a la más antigua */
    public List<Factura> listar() {
        return repositorio.listar().stream()
                .sorted(Comparator.comparing(Factura::getNumero).reversed())
                .toList();
    }

    /**
     * Filtra el historial por número, cliente o documento.
     *
     * @param filtro texto buscado (vacío devuelve todo)
     * @return facturas que coinciden, de la más reciente a la más antigua
     */
    public List<Factura> buscar(String filtro) {
        return listar().stream()
                .filter(f -> UtilTexto.contiene(f.getNumero(), filtro)
                        || UtilTexto.contiene(f.getCliente().nombre(), filtro)
                        || UtilTexto.contiene(f.getCliente().documento(), filtro))
                .toList();
    }

    /** @return indicadores de ventas calculados sobre todo el historial */
    public Estadisticas estadisticas() {
        List<Factura> facturas = repositorio.listar();
        LocalDate hoy = LocalDate.now(reloj);

        BigDecimal total = Dinero.CERO;
        BigDecimal totalHoy = Dinero.CERO;
        int cantidadHoy = 0;
        Map<String, ProductoVendido> porProducto = new LinkedHashMap<>();

        for (Factura f : facturas) {
            BigDecimal valor = f.getTotales().total();
            total = total.add(valor);
            if (f.getFechaEmision().toLocalDate().equals(hoy)) {
                totalHoy = totalHoy.add(valor);
                cantidadHoy++;
            }
            for (LineaFactura l : f.getLineas()) {
                porProducto.merge(l.codigoProducto(),
                        new ProductoVendido(l.nombreProducto(), l.cantidad(), l.importe()),
                        (a, b) -> new ProductoVendido(b.nombre(), a.unidades() + b.unidades(),
                                a.importe().add(b.importe())));
            }
        }

        BigDecimal promedio = facturas.isEmpty()
                ? Dinero.CERO
                : total.divide(BigDecimal.valueOf(facturas.size()), Dinero.ESCALA, RoundingMode.HALF_UP);

        List<ProductoVendido> top = porProducto.values().stream()
                .sorted(Comparator.comparingInt(ProductoVendido::unidades).reversed()
                        .thenComparing(ProductoVendido::importe, Comparator.reverseOrder()))
                .limit(TOP_PRODUCTOS)
                .toList();

        return new Estadisticas(facturas.size(), total, totalHoy, cantidadHoy, promedio, top);
    }
}
