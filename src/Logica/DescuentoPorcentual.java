package Logica;

/*
 * Programa: Descuento Porcentual
 * Autor: Garavito Hormaza Johan Camilo
 * Fecha: 02/05/2026
 *
 * Implementación de descuento porcentual que reduce el subtotal
 * en el porcentaje indicado (por ejemplo 10 => 10%).
 */
public class DescuentoPorcentual extends Descuento {
	// Porcentaje en rango 0..infinito (interpretado como %)
	private double porcentaje; // 0..100+

	public DescuentoPorcentual(double porcentaje) {
		this.porcentaje = Math.max(0, porcentaje);
	}

	@Override
	public double aplicar(double subtotal) {
		if (subtotal <= 0) return 0;
		return subtotal * (porcentaje / 100.0);
	}

	@Override
	public String descripcion() {
		return "Porcentual: " + porcentaje + "%";
	}
}
