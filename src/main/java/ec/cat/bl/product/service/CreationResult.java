package ec.cat.bl.product.service;

import ec.cat.bl.product.domain.Product;

/**
 * Resultado de una creación idempotente.
 * El controller responde 201 si created es true y 200 si es false.
 */
public record CreationResult(Product product, boolean created) {
}
