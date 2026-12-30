package ec.cat.bl.product.exception;

import lombok.Getter;

/** El cuerpo no cumple las reglas del producto. Se responde 400. */
@Getter
public class InvalidProductException extends RuntimeException {

    private final String field;

    public InvalidProductException(String field, String message) {
        super(field + ": " + message);
        this.field = field;
    }
}
