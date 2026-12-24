package Logica;

/*
 * Programa: Descuento Fijo
 * Autor: Garavito Hormaza Johan Camilo
 * Fecha: 02/05/2026
 *
 * Implementación de descuento que resta un monto fijo al subtotal.
 */
public class DescuentoFijo extends Descuento {
	// Monto fijo que se resta
	private double monto;

	// Constructor: se asegura que el monto no sea negativo
	public DescuentoFijo(double monto) {
		this.monto = Math.max(0, monto);
	}

	// Calcula el descuento efectivo: no puede superar el subtotal
	@Override
	public double aplicar(double subtotal) {
		if (subtotal <= 0) return 0;
		return Math.min(monto, subtotal);
	}

	@Override
	public String descripcion() {
		return "Fijo: -" + monto;
	}
}
