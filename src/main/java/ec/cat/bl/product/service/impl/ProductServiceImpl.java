package ec.cat.bl.product.service.impl;

import ec.cat.bl.product.domain.Product;
import ec.cat.bl.product.entity.ProductEntity;
import ec.cat.bl.product.exception.ProductConflictException;
import ec.cat.bl.product.exception.ProductNotFoundException;
import ec.cat.bl.product.repository.ProductEntityRepository;
import ec.cat.bl.product.service.CreationResult;
import ec.cat.bl.product.service.ProductService;
import ec.cat.bl.product.service.mapper.ProductEntityMapper;
import ec.cat.bl.product.service.validation.ProductValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductEntityRepository repository;
    private final ProductEntityMapper mapper;
    private final ProductValidator validator;
    private final long delayMs;

    public ProductServiceImpl(ProductEntityRepository repository,
                              ProductEntityMapper mapper,
                              ProductValidator validator,
                              @Value("${app.delay-ms:0}") long delayMs) {
        this.repository = repository;
        this.mapper = mapper;
        this.validator = validator;
        this.delayMs = delayMs;
    }

    @Override
    @Transactional
    public CreationResult create(Product product) {
        simulateDelay();
        validator.validateForCreate(product);
        Product data = normalize(product);

        return repository.findById(data.getId())
                .map(existing -> {
                    if (sameData(existing, data)) {
                        log.info("Producto {} ya existía con los mismos datos: no se duplica (200)", data.getId());
                        return new CreationResult(mapper.toDomain(existing), false);
                    }
                    log.warn("Producto {} ya existe con datos distintos (409)", data.getId());
                    throw new ProductConflictException(data.getId());
                })
                .orElseGet(() -> {
                    ProductEntity saved = repository.save(mapper.toEntity(data));
                    log.info("Producto {} creado (201)", saved.getId());
                    return new CreationResult(mapper.toDomain(saved), true);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        simulateDelay();
        return mapper.toDomainList(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Product findById(String id) {
        simulateDelay();
        return repository.findById(id)
                .map(mapper::toDomain)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    @Transactional
    public Product update(String id, Product product) {
        simulateDelay();
        validator.validateForUpdate(id, product);
        ProductEntity entity = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        mapper.updateEntity(normalize(product), entity);
        ProductEntity saved = repository.save(entity);
        log.info("Producto {} actualizado", id);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void delete(String id) {
        simulateDelay();
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        repository.deleteById(id);
        log.info("Producto {} eliminado", id);
    }

    /**
     * Retardo artificial para probar el timeout del BFF (sección 3.4).
     * Lo usan todas las operaciones, así cualquier endpoint puede demorarse.
     */
    private void simulateDelay() {
        if (delayMs <= 0) {
            return;
        }
        log.info("Aplicando retardo artificial de {} ms", delayMs);
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Deja el producto en una forma única antes de guardarlo o compararlo:
     * precio con 2 decimales y descripción vacía como null.
     */
    private Product normalize(Product product) {
        String descripcion = product.getDescripcion();
        if (descripcion != null && descripcion.isBlank()) {
            descripcion = null;
        }
        BigDecimal precio = product.getPrecio().setScale(2);
        return new Product(product.getId(), product.getNombre(), descripcion, precio, product.getStock());
    }

    /**
     * Compara los datos de negocio. El precio se compara con compareTo:
     * 59.90 y 59.9 son el mismo precio aunque BigDecimal.equals diga que no.
     */
    private boolean sameData(ProductEntity existing, Product incoming) {
        return Objects.equals(existing.getNombre(), incoming.getNombre())
                && Objects.equals(existing.getDescripcion(), incoming.getDescripcion())
                && existing.getPrecio().compareTo(incoming.getPrecio()) == 0
                && Objects.equals(existing.getStock(), incoming.getStock());
    }
}
