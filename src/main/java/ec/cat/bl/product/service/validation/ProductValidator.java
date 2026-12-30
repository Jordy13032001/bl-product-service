package ec.cat.bl.product.service.validation;

import ec.cat.bl.product.domain.Product;
import ec.cat.bl.product.exception.InvalidProductException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Reglas del producto (sección 2 del enunciado):
 * nombre obligatorio de 1 a 100 caracteres, descripción opcional de máximo 500,
 * precio obligatorio mayor que 0 con hasta 2 decimales y stock obligatorio mayor o igual a 0.
 */
@Component
public class ProductValidator {

    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    public void validateForCreate(Product product) {
        requireBody(product);
        if (product.getId() == null || product.getId().isBlank()) {
            throw new InvalidProductException("id", "es obligatorio y lo genera el BFF");
        }
        if (!UUID_PATTERN.matcher(product.getId()).matches()) {
            throw new InvalidProductException("id", "debe ser un UUID válido");
        }
        validateFields(product);
    }

    public void validateForUpdate(String pathId, Product product) {
        requireBody(product);
        if (product.getId() != null && !product.getId().equals(pathId)) {
            throw new InvalidProductException("id", "no coincide con el id de la ruta");
        }
        validateFields(product);
    }

    private void requireBody(Product product) {
        if (product == null) {
            throw new InvalidProductException("body", "el cuerpo de la petición es obligatorio");
        }
    }

    private void validateFields(Product product) {
        String nombre = product.getNombre();
        if (nombre == null || nombre.isBlank()) {
            throw new InvalidProductException("nombre", "es obligatorio");
        }
        if (nombre.length() > 100) {
            throw new InvalidProductException("nombre", "debe tener entre 1 y 100 caracteres");
        }

        if (product.getDescripcion() != null && product.getDescripcion().length() > 500) {
            throw new InvalidProductException("descripcion", "admite como máximo 500 caracteres");
        }

        if (product.getPrecio() == null) {
            throw new InvalidProductException("precio", "es obligatorio");
        }
        if (product.getPrecio().signum() <= 0) {
            throw new InvalidProductException("precio", "debe ser mayor que 0");
        }
        if (product.getPrecio().stripTrailingZeros().scale() > 2) {
            throw new InvalidProductException("precio", "admite como máximo 2 decimales");
        }

        if (product.getStock() == null) {
            throw new InvalidProductException("stock", "es obligatorio");
        }
        if (product.getStock() < 0) {
            throw new InvalidProductException("stock", "debe ser mayor o igual a 0");
        }
    }
}
