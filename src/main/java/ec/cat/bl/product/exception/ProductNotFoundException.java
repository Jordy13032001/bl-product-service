package ec.cat.bl.product.exception;

/** El producto con ese id no existe. Se responde 404. */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String id) {
        super("No existe un producto con id " + id);
    }
}
