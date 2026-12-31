package pe.com.scotiabank.mfunds.products.application.ports.input;

import pe.com.scotiabank.mfunds.products.domain.model.PagedResult;
import pe.com.scotiabank.mfunds.products.domain.model.Product;
import pe.com.scotiabank.mfunds.products.domain.model.ProductFilter;
import reactor.core.publisher.Mono;

public interface ProductUseCase {

  Mono<Product> create(Product product);

  Mono<Product> findById(Integer id);

  Mono<PagedResult<Product>> findAll(ProductFilter filter, int page, int size);

  Mono<Product> update(Integer id, Product changes);

  Mono<Void> delete(Integer id);
}

