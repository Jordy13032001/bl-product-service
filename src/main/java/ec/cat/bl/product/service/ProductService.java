package ec.cat.bl.product.service;

import ec.cat.bl.product.domain.Product;

import java.util.List;

/**
 * Lógica de negocio del CRUD de productos.
 * El id siempre llega desde el BFF: este servicio nunca lo genera.
 */
public interface ProductService {

    /**
     * Crea el producto de forma idempotente (sección 3.5 del enunciado).
     * created = true: no existía y se guardó (201).
     * created = false: ya existía con los mismos datos (200).
     * Si ya existía con datos distintos lanza ProductConflictException (409).
     */
    CreationResult create(Product product);

    List<Product> findAll();

    /** Lanza ProductNotFoundException (404) si no existe. */
    Product findById(String id);

    /** Lanza InvalidProductException (400) o ProductNotFoundException (404). */
    Product update(String id, Product product);

    /** Lanza ProductNotFoundException (404) si no existe. */
    void delete(String id);
}
