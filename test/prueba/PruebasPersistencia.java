package prueba;

import static prueba.Afirmar.d;
import static prueba.Afirmar.igual;
import static prueba.Afirmar.verdadero;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import modelo.BorradorFactura;
import modelo.Cliente;
import modelo.Factura;
import modelo.Producto;
import modelo.TasaIva;
import modelo.descuento.DescuentoPorcentual;
import persistencia.RepositorioFacturasArchivo;
import persistencia.RepositorioProductosArchivo;

/** Pruebas de lectura y escritura de los archivos de datos. */
final class PruebasPersistencia {

    private PruebasPersistencia() {
    }

    static List<EjecutarPruebas.Caso> casos() {
        return List.of(
                new EjecutarPruebas.Caso("Productos: guardar, reabrir, editar y eliminar", () -> conCarpeta(dir -> {
                    Path archivo = dir.resolve("productos.txt");
                    RepositorioProductosArchivo repo = new RepositorioProductosArchivo(archivo);
                    repo.guardar(new Producto("P-0001", "Ruta C:\\datos\\café", d("1500")));
                    repo.guardar(new Producto("P-0002", "Leche", d("4650.50")));

                    RepositorioProductosArchivo reabierto = new RepositorioProductosArchivo(archivo);
                    igual(2, reabierto.listar().size());
                    igual("Ruta C:\\datos\\café", reabierto.buscarPorCodigo("P-0001").orElseThrow().getNombre());
                    igual(d("4650.50"), reabierto.buscarPorCodigo("P-0002").orElseThrow().getPrecio());

                    reabierto.guardar(new Producto("P-0002", "Leche deslactosada", d("5000")));
                    verdadero(reabierto.eliminar("P-0001"), "debería eliminar");
                    RepositorioProductosArchivo tercero = new RepositorioProductosArchivo(archivo);
                    igual(1, tercero.listar().size());
                    igual("Leche deslactosada", tercero.listar().get(0).getNombre());
                })),
                new EjecutarPruebas.Caso("Productos: líneas dañadas se omiten y se respalda el archivo", () -> conCarpeta(dir -> {
                    Path archivo = dir.resolve("productos.txt");
                    Files.writeString(archivo, "P-0001\tArroz\t5200\nbasura sin campos\nP-0002\tX\t-1\n",
                            StandardCharsets.UTF_8);
                    RepositorioProductosArchivo repo = new RepositorioProductosArchivo(archivo);
                    igual(1, repo.listar().size());
                    try (Stream<Path> s = Files.list(dir)) {
                        verdadero(s.anyMatch(p -> p.getFileName().toString().startsWith("productos.txt.respaldo-")),
                                "debería existir una copia de respaldo");
                    }
                })),
                new EjecutarPruebas.Caso("Facturas: ida y vuelta completa", () -> conCarpeta(dir -> {
                    Path archivo = dir.resolve("facturas.txt");
                    BorradorFactura b = new BorradorFactura();
                    b.agregar(new Producto("P-0001", "Café", d("18900")), 2);
                    b.agregar(new Producto("P-0002", "Pan\nde bono", d("1200")), 5);
                    b.setCliente(new Cliente("Ana Pérez", "1020304050"));
                    b.setDescuento(new DescuentoPorcentual(d("5")));
                    b.setTasaIva(TasaIva.REDUCIDA);
                    Factura original = b.emitir("FAC-000001", LocalDateTime.of(2026, 5, 2, 10, 30, 15));
                    new RepositorioFacturasArchivo(archivo).agregar(original);

                    Factura leida = new RepositorioFacturasArchivo(archivo).listar().get(0);
                    igual(original.getNumero(), leida.getNumero());
                    igual(original.getFechaEmision(), leida.getFechaEmision());
                    igual(original.getCliente(), leida.getCliente());
                    igual(original.getLineas(), leida.getLineas());
                    igual(original.getTasaIva(), leida.getTasaIva());
                    igual(original.getDescuento(), leida.getDescuento());
                    igual(original.getTotales(), leida.getTotales());
                })),
                new EjecutarPruebas.Caso("Facturas: un bloque dañado no impide leer los demás", () -> conCarpeta(dir -> {
                    Path archivo = dir.resolve("facturas.txt");
                    String contenido = String.join("\n",
                            "FACTURA\tFAC-000001\t2026-05-02T10:00\tAna\t\tNINGUNO\t0\tGENERAL",
                            "LINEA\tP-1\tArroz\t5200\t1",
                            "FIN",
                            "FACTURA\tFAC-000002\tfecha-mala\tLuis\t\tNINGUNO\t0\tGENERAL",
                            "LINEA\tP-1\tArroz\t5200\t1",
                            "FIN",
                            "FACTURA\tFAC-000003\t2026-05-02T11:00\tEva\t\tNINGUNO\t0\tEXENTO",
                            "LINEA\tP-1\tArroz\t5200\t2",
                            "FIN",
                            "FACTURA\tFAC-000004\t2026-05-02T12:00\tSin cierre\t\tNINGUNO\t0\tEXENTO");
                    Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
                    List<Factura> facturas = new RepositorioFacturasArchivo(archivo).listar();
                    igual(2, facturas.size());
                    igual("FAC-000003", facturas.get(1).getNumero());
                }))
        );
    }

    /** Ejecuta la prueba en una carpeta temporal que luego se elimina. */
    private static void conCarpeta(ConCarpeta prueba) throws Exception {
        Path dir = Files.createTempDirectory("facturacion-prueba");
        try {
            prueba.ejecutar(dir);
        } finally {
            try (Stream<Path> s = Files.walk(dir)) {
                s.sorted(Comparator.reverseOrder()).forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignorado) {
                        // Limpieza de archivos temporales: se ignora el fallo.
                    }
                });
            }
        }
    }

    @FunctionalInterface
    private interface ConCarpeta {
        void ejecutar(Path dir) throws Exception;
    }
}
