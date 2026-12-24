package Logica;

import java.util.ArrayList;
import java.util.List;

/*
 * Programa: Factura
 * Autor: Garavito Hormaza Johan Camilo
 * Fecha: 02/05/2026
 *
 * Esta clase encapsula la lista de productos incluidos en la factura,
 * así como el cálculo de subtotal, descuento aplicado y total final.
 */
public class Factura {
	// Lista de productos que componen la factura
	private List<Producto> productos = new ArrayList<>();

	// Descuento aplicado a la factura (puede ser null)
	private Descuento descuento;

	// Campos guardados para seguir el estilo del ejemplo: subtotal, monto de descuento y total
	private double subtotal = 0.0;
	private double total = 0.0;
	private double montoDescuento = 0.0;

	// Constructor por defecto
	public Factura() {
	}

	/**
	 * Constructor que permite inicializar con una lista de productos y valores.
	 */
	public Factura(List<Producto> productos, double subtotal, double montoDescuento, double total) {
		if (productos != null) this.productos = new ArrayList<>(productos);
		this.subtotal = subtotal;
		this.montoDescuento = montoDescuento;
		this.total = total;
	}

	/**
	 * Agrega un producto a la factura y recalcula los totales.
	 */
	public void agregarProducto(Producto p) {
		if (p != null) {
			productos.add(p);
			// recalcular valores para mantener consistencia
			recalculateTotals();
		}
	}

	// Devuelve la lista de productos
	public List<Producto> getProductos() {
		return productos;
	}

	/**
	 * Recalcula subtotal, monto de descuento (si existe) y total final.
	 */
	public void recalculateTotals() {
		this.subtotal = productos.stream().mapToDouble(Producto::getPrecio).sum();
		if (descuento != null) {
			this.montoDescuento = descuento.aplicar(this.subtotal);
		} else {
			this.montoDescuento = 0.0;
		}
		this.total = this.subtotal - this.montoDescuento;
	}

	// Reemplaza la lista de productos y recalcula totales
	public void setProductos(List<Producto> productos) {
		this.productos = new ArrayList<>();
		if (productos != null) this.productos.addAll(productos);
		recalculateTotals();
	}

	// Devuelve el subtotal actual
	public double getSubtotal() {
		return subtotal;
	}

	// Devuelve el monto total de descuento aplicado
	public double getTotalDescuento() {
		return montoDescuento;
	}

	// Devuelve el total a pagar (subtotal - descuento)
	public double getTotal() {
		return total;
	}

	// Asigna un descuento y recalcula los totales
	public void setDescuento(Descuento d) {
		this.descuento = d;
		recalculateTotals();
	}

	// Limpia la factura
	public void clear() {
		productos.clear();
		descuento = null;
		subtotal = 0.0;
		montoDescuento = 0.0;
		total = 0.0;
	}
}
