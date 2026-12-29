package prueba;

import static prueba.Afirmar.d;
import static prueba.Afirmar.igual;
import static prueba.Afirmar.lanza;

import java.time.LocalDateTime;
import java.util.List;
import modelo.BorradorFactura;
import modelo.Cliente;
import modelo.ExcepcionValidacion;
import modelo.Factura;
import modelo.LineaFactura;
import modelo.Producto;
import modelo.TasaIva;
import modelo.Totales;
import modelo.descuento.DescuentoFijo;
import modelo.descuento.DescuentoPorcentual;
import modelo.descuento.SinDescuento;

/** Pruebas de las reglas de negocio del paquete {@code modelo}. */
final class PruebasModelo {

    private PruebasModelo() {
    }

    static List<EjecutarPruebas.Caso> casos() {
        return List.of(
                new EjecutarPruebas.Caso("Producto normaliza nombre y redondea precio", () -> {
                    Producto p = new Producto("P-0001", "  Café   molido ", d("1000.005"));
                    igual("Café molido", p.getNombre());
                    igual(d("1000.01"), p.getPrecio());
                }),
                new EjecutarPruebas.Caso("Producto convierte tabuladores y saltos de línea en espacios", () ->
                        igual("Pan de bono", new Producto("P-1", "Pan\tde\nbono", d("1")).getNombre())),
                new EjecutarPruebas.Caso("Producto rechaza precio cero, negativo o nombre vacío", () -> {
                    lanza(ExcepcionValidacion.class, () -> new Producto("P-1", "X", d("0")));
                    lanza(ExcepcionValidacion.class, () -> new Producto("P-1", "X", d("-5")));
                    lanza(ExcepcionValidacion.class, () -> new Producto("P-1", "   ", d("5")));
                    lanza(ExcepcionValidacion.class, () -> new Producto("con espacio", "X", d("5")));
                }),
                new EjecutarPruebas.Caso("Descuento fijo no supera el subtotal", () -> {
                    igual(d("100"), new DescuentoFijo(d("500")).calcular(d("100")));
                    igual(d("30"), new DescuentoFijo(d("30")).calcular(d("100")));
                    lanza(ExcepcionValidacion.class, () -> new DescuentoFijo(d("0")));
                }),
                new EjecutarPruebas.Caso("Descuento porcentual en rango (0, 100]", () -> {
                    igual(d("12.50"), new DescuentoPorcentual(d("12.5")).calcular(d("100")));
                    igual(d("100"), new DescuentoPorcentual(d("100")).calcular(d("100")));
                    lanza(ExcepcionValidacion.class, () -> new DescuentoPorcentual(d("100.01")));
                    lanza(ExcepcionValidacion.class, () -> new DescuentoPorcentual(d("-1")));
                }),
                new EjecutarPruebas.Caso("Totales: subtotal, descuento, base, IVA y total", () -> {
                    List<LineaFactura> lineas = List.of(
                            new LineaFactura("A", "A", d("10000"), 2),
                            new LineaFactura("B", "B", d("5000"), 1));
                    Totales t = Totales.calcular(lineas, new DescuentoPorcentual(d("10")), TasaIva.GENERAL);
                    igual(d("25000"), t.subtotal());
                    igual(d("2500"), t.descuento());
                    igual(d("22500"), t.baseGravable());
                    igual(d("4275"), t.iva());
                    igual(d("26775"), t.total());
                }),
                new EjecutarPruebas.Caso("Totales nunca son negativos con descuento total", () -> {
                    Totales t = Totales.calcular(List.of(new LineaFactura("A", "A", d("100"), 1)),
                            new DescuentoFijo(d("1000")), TasaIva.GENERAL);
                    igual(d("0"), t.total());
                }),
                new EjecutarPruebas.Caso("Borrador agrupa unidades del mismo producto", () -> {
                    BorradorFactura b = new BorradorFactura();
                    Producto p = new Producto("P-0001", "Arroz", d("5200"));
                    b.agregar(p, 2);
                    b.agregar(p, 3);
                    igual(1, b.getLineas().size());
                    igual(5, b.getLineas().get(0).cantidad());
                }),
                new EjecutarPruebas.Caso("Borrador valida cantidades", () -> {
                    BorradorFactura b = new BorradorFactura();
                    Producto p = new Producto("P-0001", "Arroz", d("5200"));
                    lanza(ExcepcionValidacion.class, () -> b.agregar(p, 0));
                    b.agregar(p, LineaFactura.CANTIDAD_MAXIMA);
                    lanza(ExcepcionValidacion.class, () -> b.agregar(p, 1));
                    lanza(ExcepcionValidacion.class, () -> b.cambiarCantidad(0, -3));
                }),
                new EjecutarPruebas.Caso("No se emite una factura vacía", () -> {
                    BorradorFactura b = new BorradorFactura();
                    lanza(ExcepcionValidacion.class, () -> b.emitir("FAC-000001", LocalDateTime.now()));
                }),
                new EjecutarPruebas.Caso("Factura emitida conserva precios aunque cambie el catálogo", () -> {
                    BorradorFactura b = new BorradorFactura();
                    b.agregar(new Producto("P-0001", "Arroz", d("5200")), 1);
                    Factura f = b.emitir("FAC-000001", LocalDateTime.now());
                    b.limpiar();
                    igual(1, f.getLineas().size());
                    igual(d("5200"), f.getLineas().get(0).precioUnitario());
                    lanza(UnsupportedOperationException.class, () -> f.getLineas().clear());
                }),
                new EjecutarPruebas.Caso("Cliente vacío es consumidor final y valida documento", () -> {
                    igual(Cliente.NOMBRE_POR_DEFECTO, new Cliente("  ", "").nombre());
                    igual("900123456-7", new Cliente("Acme", " 900123456-7 ").documento());
                    lanza(ExcepcionValidacion.class, () -> new Cliente("Acme", "12<script>"));
                }),
                new EjecutarPruebas.Caso("Sin descuento es neutro", () ->
                        igual(d("0"), SinDescuento.INSTANCIA.calcular(d("999")))),
                new EjecutarPruebas.Caso("Número de factura con formato FAC-000000", () -> {
                    igual("FAC-000042", Factura.formatearNumero(42));
                    igual(42, Factura.extraerConsecutivo("FAC-000042"));
                    lanza(ExcepcionValidacion.class, () -> Factura.formatearNumero(0));
                })
        );
    }
}
