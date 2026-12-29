package servicio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import modelo.Factura;
import modelo.LineaFactura;
import modelo.Totales;
import modelo.descuento.TipoDescuento;
import persistencia.ExcepcionPersistencia;
import util.Formato;
import util.UtilTexto;

/**
 * Genera la representación HTML de una factura.
 *
 * <p>El mismo HTML se usa para la vista previa en pantalla, la impresión y el
 * archivo exportado. Solo emplea etiquetas y estilos compatibles con el motor
 * HTML de Swing, para que se vea igual en la aplicación y en el navegador.
 * Todo texto ingresado por el usuario se escapa antes de insertarse.</p>
 */
public final class ExportadorFactura {

    private final Empresa empresa;

    /**
     * @param empresa datos del emisor
     */
    public ExportadorFactura(Empresa empresa) {
        this.empresa = Objects.requireNonNull(empresa, "empresa");
    }

    /**
     * Construye el documento HTML completo de la factura.
     *
     * @param f factura a representar
     * @return documento HTML
     */
    public String aHtml(Factura f) {
        Totales t = f.getTotales();
        StringBuilder h = new StringBuilder(4096);
        h.append("<html><head><meta charset='UTF-8'><title>")
                .append(e(f.getNumero()))
                .append("</title></head>")
                .append("<body style='font-family:Segoe UI,Arial,sans-serif;color:#1E293B;margin:24px;'>");

        // Encabezado: emisor a la izquierda, número y fecha a la derecha.
        h.append("<table width='100%' cellspacing='0' cellpadding='0'><tr>")
                .append("<td valign='top'>")
                .append("<div style='font-size:20px;font-weight:bold;color:#4338CA;'>").append(e(empresa.nombre())).append("</div>")
                .append("<div style='font-size:11px;color:#64748B;'>NIT ").append(e(empresa.nit())).append("<br>")
                .append(e(empresa.direccion())).append("<br>")
                .append(e(empresa.telefono())).append(" · ").append(e(empresa.correo())).append("</div>")
                .append("</td><td valign='top' align='right'>")
                .append("<div style='font-size:11px;color:#64748B;'>FACTURA DE VENTA</div>")
                .append("<div style='font-size:22px;font-weight:bold;'>").append(e(f.getNumero())).append("</div>")
                .append("<div style='font-size:11px;color:#64748B;'>").append(e(Formato.fechaHora(f.getFechaEmision()))).append("</div>")
                .append("</td></tr></table>");

        // Cliente.
        h.append("<table width='100%' cellspacing='0' cellpadding='10' style='margin-top:18px;background-color:#F1F5F9;'><tr><td>")
                .append("<span style='font-size:10px;color:#64748B;'>CLIENTE</span><br>")
                .append("<b>").append(e(f.getCliente().nombre())).append("</b>");
        if (f.getCliente().tieneDocumento()) {
            h.append("<br><span style='font-size:11px;color:#475569;'>Documento: ")
                    .append(e(f.getCliente().documento())).append("</span>");
        }
        h.append("</td></tr></table>");

        // Detalle.
        h.append("<table width='100%' cellspacing='0' cellpadding='7' style='margin-top:18px;font-size:12px;'>")
                .append("<tr style='background-color:#4338CA;color:#FFFFFF;'>")
                .append("<td><b>Código</b></td><td><b>Descripción</b></td>")
                .append("<td align='right'><b>Cant.</b></td><td align='right'><b>Vr. unitario</b></td>")
                .append("<td align='right'><b>Importe</b></td></tr>");
        int fila = 0;
        for (LineaFactura l : f.getLineas()) {
            String fondo = (fila++ % 2 == 0) ? "#FFFFFF" : "#F8FAFC";
            h.append("<tr style='background-color:").append(fondo).append(";'>")
                    .append("<td style='color:#64748B;'>").append(e(l.codigoProducto())).append("</td>")
                    .append("<td>").append(e(l.nombreProducto())).append("</td>")
                    .append("<td align='right'>").append(l.cantidad()).append("</td>")
                    .append("<td align='right'>").append(e(Formato.moneda(l.precioUnitario()))).append("</td>")
                    .append("<td align='right'>").append(e(Formato.moneda(l.importe()))).append("</td></tr>");
        }
        h.append("</table>");

        // Totales.
        h.append("<table width='100%' cellspacing='0' cellpadding='0' style='margin-top:14px;'><tr><td width='45%'></td><td>")
                .append("<table width='100%' cellspacing='0' cellpadding='5' style='font-size:12px;'>");
        filaTotal(h, "Subtotal", Formato.moneda(t.subtotal()), false);
        if (f.getDescuento().tipo() != TipoDescuento.NINGUNO) {
            filaTotal(h, "Descuento (" + f.getDescuento().descripcion() + ")", "- " + Formato.moneda(t.descuento()), false);
        }
        filaTotal(h, "Base gravable", Formato.moneda(t.baseGravable()), false);
        filaTotal(h, "IVA " + Formato.porcentaje(f.getTasaIva().getPorcentaje()), Formato.moneda(t.iva()), false);
        filaTotal(h, "TOTAL", Formato.moneda(t.total()), true);
        h.append("</table></td></tr></table>");

        h.append("<p style='margin-top:28px;font-size:10px;color:#94A3B8;' align='center'>")
                .append("Gracias por su compra · Documento generado por el Sistema de Facturación</p>")
                .append("</body></html>");
        return h.toString();
    }

    /**
     * Guarda la factura como archivo HTML.
     *
     * @param f       factura a exportar
     * @param destino ruta del archivo a crear o reemplazar
     * @throws ExcepcionPersistencia si no se pudo escribir
     */
    public void guardarHtml(Factura f, Path destino) {
        try {
            Path padre = destino.toAbsolutePath().getParent();
            if (padre != null) {
                Files.createDirectories(padre);
            }
            Files.writeString(destino, aHtml(f), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new ExcepcionPersistencia("No se pudo exportar la factura a " + destino, ex);
        }
    }

    private static void filaTotal(StringBuilder h, String etiqueta, String valor, boolean destacado) {
        if (destacado) {
            h.append("<tr style='background-color:#EEF2FF;'><td style='font-size:14px;color:#4338CA;'><b>")
                    .append(e(etiqueta)).append("</b></td><td align='right' style='font-size:16px;color:#4338CA;'><b>")
                    .append(e(valor)).append("</b></td></tr>");
        } else {
            h.append("<tr><td style='color:#475569;'>").append(e(etiqueta))
                    .append("</td><td align='right'>").append(e(valor)).append("</td></tr>");
        }
    }

    private static String e(String texto) {
        return UtilTexto.escaparHtml(texto);
    }
}
