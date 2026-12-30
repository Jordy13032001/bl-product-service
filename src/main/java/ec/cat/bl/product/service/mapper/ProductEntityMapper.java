package ec.cat.bl.product.service.mapper;

import ec.cat.bl.product.domain.Product;
import ec.cat.bl.product.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductEntityMapper {

    Product toDomain(ProductEntity entity);

    List<Product> toDomainList(List<ProductEntity> entities);

    ProductEntity toEntity(Product product);

    /** Copia los datos editables sobre una entidad existente. El id nunca cambia. */
    @Mapping(target = "id", ignore = true)
    void updateEntity(Product source, @MappingTarget ProductEntity target);
}
