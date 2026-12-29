package persistencia;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;
import modelo.Cliente;
import modelo.Factura;
import modelo.LineaFactura;
import modelo.TasaIva;
import modelo.descuento.Descuento;
import modelo.descuento.TipoDescuento;

/**
 * Historial de facturas guardado en un archivo de texto UTF-8.
 *
 * <p>Cada factura ocupa varias líneas:</p>
 * <pre>
 * FACTURA  numero  fecha-ISO  cliente  documento  tipoDescuento  valorDescuento  tasaIva
 * LINEA    codigo  nombre     precio   cantidad
 * ...
 * FIN
 * </pre>
 *
 * <p>Si una factura del archivo está incompleta o dañada se descarta, se deja
 * constancia en el registro y se guarda una copia de seguridad del archivo.</p>
 *
 * <p>Los métodos son {@code synchronized}, por lo que la clase es segura entre
 * hilos.</p>
 */
public final class RepositorioFacturasArchivo implements RepositorioFacturas {

    private static final Logger LOG = Logger.getLogger(RepositorioFacturasArchivo.class.getName());

    private static final String CABECERA = "# Historial de facturas emitidas";
    private static final String ETIQUETA_FACTURA = "FACTURA";
    private static final String ETIQUETA_LINEA = "LINEA";
    private static final String ETIQUETA_FIN = "FIN";

    private final Path archivo;
    private final List<Factura> facturas = new ArrayList<>();

    /**
     * Abre el historial y carga su contenido.
     *
     * @param archivo ruta del archivo (se crea al guardar si no existe)
     * @throws ExcepcionPersistencia si el archivo existe pero no se puede leer
     */
    public RepositorioFacturasArchivo(Path archivo) {
        this.archivo = Objects.requireNonNull(archivo, "archivo");
        cargar();
    }

    @Override
    public synchronized List<Factura> listar() {
        return List.copyOf(facturas);
    }

    @Override
    public synchronized void agregar(Factura factura) {
        Objects.requireNonNull(factura, "factura");
        boolean repetida = facturas.stream().anyMatch(f -> f.getNumero().equals(factura.getNumero()));
        if (repetida) {
            throw new IllegalArgumentException("Ya existe la factura " + factura.getNumero());
        }
        facturas.add(factura);
        try {
            escribir();
        } catch (ExcepcionPersistencia e) {
            facturas.remove(facturas.size() - 1);
            throw e;
        }
    }

    // ------------------------------------------------------------------ carga

    private void cargar() {
        List<String> lineas = ArchivoTexto.leerLineas(archivo);
        Set<String> numeros = new HashSet<>();
        List<String> bloque = new ArrayList<>();
        int inicioBloque = 0;
        boolean huboErrores = false;

        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea.isBlank() || linea.startsWith("#")) {
                continue;
            }
            if (linea.startsWith(ETIQUETA_FACTURA + CodificadorTexto.SEPARADOR)) {
                if (!bloque.isEmpty()) {
                    huboErrores = true;
                    registrarError(inicioBloque, "factura sin cierre (FIN)");
                }
                bloque.clear();
                inicioBloque = i + 1;
            }
            bloque.add(linea);
            if (linea.equals(ETIQUETA_FIN)) {
                try {
                    Factura f = interpretar(bloque);
                    if (!numeros.add(f.getNumero())) {
                        throw new IllegalArgumentException("número repetido " + f.getNumero());
                    }
                    facturas.add(f);
                } catch (RuntimeException e) {
                    huboErrores = true;
                    registrarError(inicioBloque, e.getMessage());
                }
                bloque.clear();
            }
        }
        if (!bloque.isEmpty()) {
            huboErrores = true;
            registrarError(inicioBloque, "factura sin cierre (FIN) al final del archivo");
        }
        if (huboErrores) {
            ArchivoTexto.respaldar(archivo);
        }
    }

    private Factura interpretar(List<String> bloque) {
        List<String> cab = CodificadorTexto.decodificar(bloque.get(0));
        if (cab.size() != 8 || !cab.get(0).equals(ETIQUETA_FACTURA)) {
            throw new IllegalArgumentException("cabecera de factura inválida");
        }
        List<LineaFactura> lineas = new ArrayList<>();
        for (int i = 1; i < bloque.size() - 1; i++) {
            List<String> c = CodificadorTexto.decodificar(bloque.get(i));
            if (c.size() != 5 || !c.get(0).equals(ETIQUETA_LINEA)) {
                throw new IllegalArgumentException("línea de detalle inválida");
            }
            lineas.add(new LineaFactura(c.get(1), c.get(2), new BigDecimal(c.get(3)), Integer.parseInt(c.get(4))));
        }
        Descuento descuento = Descuento.crear(TipoDescuento.valueOf(cab.get(5)), new BigDecimal(cab.get(6)));
        return new Factura(cab.get(1), LocalDateTime.parse(cab.get(2)), new Cliente(cab.get(3), cab.get(4)),
                lineas, descuento, TasaIva.valueOf(cab.get(7)));
    }

    private void registrarError(int linea, String motivo) {
        LOG.warning(() -> "Factura en la línea " + linea + " de " + archivo + " descartada: " + motivo);
    }

    // ------------------------------------------------------------- escritura

    private void escribir() {
        List<String> lineas = new ArrayList<>();
        lineas.add(CABECERA);
        for (Factura f : facturas) {
            lineas.add(CodificadorTexto.codificar(
                    ETIQUETA_FACTURA,
                    f.getNumero(),
                    f.getFechaEmision().toString(),
                    f.getCliente().nombre(),
                    f.getCliente().documento(),
                    f.getDescuento().tipo().name(),
                    f.getDescuento().valor().toPlainString(),
                    f.getTasaIva().name()));
            for (LineaFactura l : f.getLineas()) {
                lineas.add(CodificadorTexto.codificar(
                        ETIQUETA_LINEA,
                        l.codigoProducto(),
                        l.nombreProducto(),
                        l.precioUnitario().toPlainString(),
                        Integer.toString(l.cantidad())));
            }
            lineas.add(ETIQUETA_FIN);
        }
        ArchivoTexto.escribirLineas(archivo, lineas);
    }
}
