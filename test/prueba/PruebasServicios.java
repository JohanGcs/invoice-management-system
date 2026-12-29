package prueba;

import static prueba.Afirmar.d;
import static prueba.Afirmar.igual;
import static prueba.Afirmar.lanza;
import static prueba.Afirmar.verdadero;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import modelo.BorradorFactura;
import modelo.Cliente;
import modelo.ExcepcionValidacion;
import modelo.Factura;
import modelo.Producto;
import persistencia.RepositorioFacturasMemoria;
import persistencia.RepositorioProductosMemoria;
import servicio.Empresa;
import servicio.Estadisticas;
import servicio.ExportadorFactura;
import servicio.ServicioCatalogo;
import servicio.ServicioFacturacion;

/** Pruebas de los casos de uso de catálogo y facturación. */
final class PruebasServicios {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-05-02T15:00:00Z"), ZoneId.of("America/Bogota"));

    private PruebasServicios() {
    }

    static List<EjecutarPruebas.Caso> casos() {
        return List.of(
                new EjecutarPruebas.Caso("Catálogo asigna códigos consecutivos", () -> {
                    ServicioCatalogo c = new ServicioCatalogo(new RepositorioProductosMemoria());
                    igual("P-0001", c.registrar("Arroz", d("5200")).getCodigo());
                    igual("P-0002", c.registrar("Leche", d("4650")).getCodigo());
                    c.eliminar("P-0001");
                    igual("P-0003", c.registrar("Pan", d("1200")).getCodigo());
                }),
                new EjecutarPruebas.Caso("Catálogo rechaza nombres repetidos (sin importar tildes)", () -> {
                    ServicioCatalogo c = new ServicioCatalogo(new RepositorioProductosMemoria());
                    Producto cafe = c.registrar("Café", d("18900"));
                    Producto te = c.registrar("Té", d("9000"));
                    lanza(ExcepcionValidacion.class, () -> c.registrar("cafe", d("1")));
                    lanza(ExcepcionValidacion.class, () -> c.actualizar(te.getCodigo(), "CAFÉ", d("1")));
                    igual("Café tostado", c.actualizar(cafe.getCodigo(), "Café tostado", d("20000")).getNombre());
                }),
                new EjecutarPruebas.Caso("Catálogo notifica a los oyentes en cada cambio", () -> {
                    ServicioCatalogo c = new ServicioCatalogo(new RepositorioProductosMemoria());
                    AtomicInteger avisos = new AtomicInteger();
                    c.getNotificador().suscribir(avisos::incrementAndGet);
                    Producto p = c.registrar("Arroz", d("5200"));
                    c.actualizar(p.getCodigo(), "Arroz integral", d("6000"));
                    c.eliminar(p.getCodigo());
                    igual(3, avisos.get());
                }),
                new EjecutarPruebas.Caso("Facturación numera de forma consecutiva", () -> {
                    ServicioFacturacion s = new ServicioFacturacion(new RepositorioFacturasMemoria(), RELOJ);
                    igual("FAC-000001", s.emitir(borradorCon(2)).getNumero());
                    igual("FAC-000002", s.emitir(borradorCon(1)).getNumero());
                    igual("FAC-000003", s.siguienteNumero());
                    igual("FAC-000002", s.listar().get(0).getNumero());
                }),
                new EjecutarPruebas.Caso("Estadísticas de ventas", () -> {
                    ServicioFacturacion s = new ServicioFacturacion(new RepositorioFacturasMemoria(), RELOJ);
                    s.emitir(borradorCon(2));
                    s.emitir(borradorCon(4));
                    Estadisticas e = s.estadisticas();
                    igual(2, e.facturasEmitidas());
                    igual(2, e.facturasHoy());
                    // 1000 × 6 unidades + 19 % de IVA = 7140.
                    igual(d("7140"), e.ventasTotales());
                    igual(d("3570"), e.ticketPromedio());
                    igual(6, e.masVendidos().get(0).unidades());
                }),
                new EjecutarPruebas.Caso("Búsqueda en historial por cliente", () -> {
                    ServicioFacturacion s = new ServicioFacturacion(new RepositorioFacturasMemoria(), RELOJ);
                    BorradorFactura b = borradorCon(1);
                    b.setCliente(new Cliente("María José", "52000111"));
                    s.emitir(b);
                    s.emitir(borradorCon(1));
                    igual(1, s.buscar("maria").size());
                    igual(1, s.buscar("52000").size());
                    igual(2, s.buscar("").size());
                }),
                new EjecutarPruebas.Caso("Exportador escapa los datos del cliente", () -> {
                    ServicioFacturacion s = new ServicioFacturacion(new RepositorioFacturasMemoria(), RELOJ);
                    BorradorFactura b = borradorCon(1);
                    b.setCliente(new Cliente("<script>alert(1)</script>", ""));
                    Factura f = s.emitir(b);
                    String html = new ExportadorFactura(Empresa.POR_DEFECTO).aHtml(f);
                    verdadero(!html.contains("<script>"), "el HTML no debe contener etiquetas del usuario");
                    verdadero(html.contains("FAC-000001"), "el HTML debe incluir el número");
                })
        );
    }

    private static BorradorFactura borradorCon(int unidades) {
        BorradorFactura b = new BorradorFactura();
        b.agregar(new Producto("P-0001", "Arroz", d("1000")), unidades);
        return b;
    }
}
