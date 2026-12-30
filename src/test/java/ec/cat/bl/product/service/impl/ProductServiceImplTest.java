package ec.cat.bl.product.service.impl;

import ec.cat.bl.product.domain.Product;
import ec.cat.bl.product.exception.InvalidProductException;
import ec.cat.bl.product.exception.ProductConflictException;
import ec.cat.bl.product.exception.ProductNotFoundException;
import ec.cat.bl.product.service.CreationResult;
import ec.cat.bl.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba el servicio contra una H2 en memoria, para no tocar ./data/products.
 */
@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "app.delay-ms=0"
})
class ProductServiceImplTest {

    @Autowired
    private ProductService service;

    private Product nuevo(String id, String precio) {
        return new Product(id, "Teclado mecánico", "Switches rojos", new BigDecimal(precio), 25);
    }

    @Test
    void creaUnProductoNuevo() {
        String id = UUID.randomUUID().toString();
        CreationResult result = service.create(nuevo(id, "59.90"));

        assertTrue(result.created());
        assertEquals(id, result.product().getId());
        assertEquals(new BigDecimal("59.90"), result.product().getPrecio());
    }

    @Test
    void crearDosVecesConLosMismosDatosNoDuplica() {
        String id = UUID.randomUUID().toString();
        service.create(nuevo(id, "59.90"));

        // 59.9 y 59.90 son el mismo precio: debe responder 200, no 409
        CreationResult segundo = service.create(nuevo(id, "59.9"));

        assertFalse(segundo.created());
        assertEquals(1, service.findAll().stream().filter(p -> p.getId().equals(id)).count());
    }

    @Test
    void crearDosVecesConDatosDistintosEsConflicto() {
        String id = UUID.randomUUID().toString();
        service.create(nuevo(id, "59.90"));

        assertThrows(ProductConflictException.class, () -> service.create(nuevo(id, "70.00")));
    }

    @Test
    void rechazaPrecioCeroYNombreVacio() {
        String id = UUID.randomUUID().toString();
        InvalidProductException precio = assertThrows(InvalidProductException.class,
                () -> service.create(nuevo(id, "0")));
        assertEquals("precio", precio.getField());

        Product sinNombre = new Product(id, " ", null, new BigDecimal("10.00"), 1);
        InvalidProductException nombre = assertThrows(InvalidProductException.class,
                () -> service.create(sinNombre));
        assertEquals("nombre", nombre.getField());
    }

    @Test
    void rechazaMasDeDosDecimales() {
        assertThrows(InvalidProductException.class,
                () -> service.create(nuevo(UUID.randomUUID().toString(), "10.999")));
    }

    @Test
    void actualizaYEliminaUnProductoExistente() {
        String id = UUID.randomUUID().toString();
        service.create(nuevo(id, "59.90"));

        Product cambios = new Product(null, "Teclado", null, new BigDecimal("45.50"), 10);
        Product actualizado = service.update(id, cambios);
        assertEquals("Teclado", actualizado.getNombre());
        assertEquals(10, actualizado.getStock());

        service.delete(id);
        assertThrows(ProductNotFoundException.class, () -> service.findById(id));
    }

    @Test
    void operacionesSobreUnIdInexistenteDan404() {
        String id = UUID.randomUUID().toString();
        assertThrows(ProductNotFoundException.class, () -> service.findById(id));
        assertThrows(ProductNotFoundException.class, () -> service.delete(id));
        assertThrows(ProductNotFoundException.class,
                () -> service.update(id, nuevo(null, "10.00")));
    }
}
