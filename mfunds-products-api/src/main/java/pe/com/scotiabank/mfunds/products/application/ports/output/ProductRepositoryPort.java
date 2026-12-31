package pe.com.scotiabank.mfunds.products.application.ports.output;

import pe.com.scotiabank.mfunds.products.domain.model.Product;
import pe.com.scotiabank.mfunds.products.domain.model.ProductFilter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepositoryPort {

  Mono<Product> save(Product product);

  Mono<Product> findById(Integer id);

  Flux<Product> findByFilter(ProductFilter filter, long offset, int limit);

  Mono<Long> countByFilter(ProductFilter filter);

  Mono<Boolean> deleteById(Integer id);
}

