package Logica;

/*
 * Programa: Modelo de Producto
 * Autor: Garavito Hormaza Johan Camilo
 * Fecha: 02/05/2026
 *
 * Clase que representa un producto con nombre y precio. Se usa desde la
 * interfaz para crear y listar productos que luego se añaden a una factura.
 */
public class Producto {

	// Nombre del producto
	private String nombre;

	// Precio unitario del producto
	private double precio;

	// Constructor principal
	public Producto(String nombre, double precio) {
		this.nombre = nombre;
		this.precio = precio;
	}

	// Devuelve el nombre del producto
	public String getNombre() {
		return nombre;
	}

	// Devuelve el precio del producto
	public double getPrecio() {
		return precio;
	}

	// Representación en texto (útil para mostrar en JComboBox)
	@Override
	public String toString() {
		return nombre;
	}
}
