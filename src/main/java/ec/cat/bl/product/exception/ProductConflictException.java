package ec.cat.bl.product.exception;

/** Ya existe un producto con ese id pero con datos distintos. Se responde 409. */
public class ProductConflictException extends RuntimeException {

    public ProductConflictException(String id) {
        super("Ya existe un producto con id " + id + " y con datos distintos");
    }
}
