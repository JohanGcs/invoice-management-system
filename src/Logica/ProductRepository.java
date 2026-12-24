package Logica;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * Programa: Repositorio de Productos (memoria)
 * Autor: Garavito Hormaza Johan Camilo
 * Fecha: 02/05/2026
 *
 * Clase utilitaria que mantiene una lista estática de productos. Sirve
 * como almacenamiento temporal para la interfaz (no persistente).
 */
public class ProductRepository {
    // Lista compartida en memoria
    private static final List<Producto> PRODUCTS = new ArrayList<>();

    // Añade un producto al repositorio
    public static void add(Producto p) {
        if (p != null) PRODUCTS.add(p);
    }

    // Devuelve la lista de productos registrada (no modificable)
    public static List<Producto> list() {
        return Collections.unmodifiableList(PRODUCTS);
    }

    // Limpia el repositorio (útil en pruebas)
    public static void clear() {
        PRODUCTS.clear();
    }
}

