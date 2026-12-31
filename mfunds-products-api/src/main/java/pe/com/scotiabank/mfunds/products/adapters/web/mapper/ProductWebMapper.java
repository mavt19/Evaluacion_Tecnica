package pe.com.scotiabank.mfunds.products.adapters.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import pe.com.scotiabank.mfunds.products.adapters.web.dto.ProductPageResponse;
import pe.com.scotiabank.mfunds.products.adapters.web.dto.ProductRequest;
import pe.com.scotiabank.mfunds.products.adapters.web.dto.ProductResponse;
import pe.com.scotiabank.mfunds.products.domain.model.PagedResult;
import pe.com.scotiabank.mfunds.products.domain.model.Product;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductWebMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "regDate", ignore = true)
  @Mapping(target = "modDate", ignore = true)
  Product toModel(ProductRequest request);

  ProductResponse toResponse(Product product);

  default ProductPageResponse toPageResponse(PagedResult<Product> result) {
    return new ProductPageResponse(
        result.content().stream().map(this::toResponse).toList(),
        result.page(),
        result.size(),
        result.totalElements(),
        result.totalPages());
  }
}

