package pe.com.scotiabank.mfunds.products.adapters.repository.mapper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import pe.com.scotiabank.mfunds.products.adapters.repository.entity.ProductEntity;
import pe.com.scotiabank.mfunds.products.domain.model.Product;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductEntityMapper {

  Product toModel(ProductEntity entity);

  ProductEntity toEntity(Product model);

  default LocalDateTime toUtcDateTime(Instant value) {
    return value == null ? null : LocalDateTime.ofInstant(value, ZoneOffset.UTC);
  }

  default Instant toInstant(LocalDateTime value) {
    return value == null ? null : value.toInstant(ZoneOffset.UTC);
  }
}

