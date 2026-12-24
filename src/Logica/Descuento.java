package Logica;

/*
 * Programa: Clases de Descuento
 * Autor: Garavito Hormaza Johan Camilo
 * Fecha: 02/05/2026
 *
 * Clase abstracta que define la interfaz para descuentos. Las
 * implementaciones concretas (fijo, porcentual) deben proporcionar
 * la lógica de cálculo del monto de descuento y una descripción.
 */
public abstract class Descuento {

	/**
	 * Calcula el monto de descuento a aplicar sobre el subtotal.
	 * @param subtotal subtotal antes de descuento
	 * @return monto de descuento (>= 0)
	 */
	public abstract double aplicar(double subtotal);

	/**
	 * Devuelve una descripción legible del descuento (para mostrar en UI).
	 */
	public abstract String descripcion();
}
