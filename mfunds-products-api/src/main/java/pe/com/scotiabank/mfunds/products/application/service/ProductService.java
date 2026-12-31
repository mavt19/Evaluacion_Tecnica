package pe.com.scotiabank.mfunds.products.application.service;

import java.time.Clock;
import lombok.RequiredArgsConstructor;
import pe.com.scotiabank.mfunds.products.application.ports.input.ProductUseCase;
import pe.com.scotiabank.mfunds.products.application.ports.output.ProductRepositoryPort;
import pe.com.scotiabank.mfunds.products.domain.exception.ProductNotFoundException;
import pe.com.scotiabank.mfunds.products.domain.model.PagedResult;
import pe.com.scotiabank.mfunds.products.domain.model.Product;
import pe.com.scotiabank.mfunds.products.domain.model.ProductFilter;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ProductService implements ProductUseCase {

  private final ProductRepositoryPort productRepository;
  private final Clock clock;

  @Override
  public Mono<Product> create(Product product) {
    return Mono.fromSupplier(() -> product.toBuilder().regDate(clock.instant()).build())
        .flatMap(productRepository::save);
  }

  @Override
  public Mono<Product> findById(Integer id) {
    return productRepository
        .findById(id)
        .switchIfEmpty(Mono.error(() -> new ProductNotFoundException(id)));
  }

  @Override
  public Mono<PagedResult<Product>> findAll(ProductFilter filter, int page, int size) {
    long offset = (page - 1L) * size;
    return Mono.zip(
        productRepository.findByFilter(filter, offset, size).collectList(),
        productRepository.countByFilter(filter),
        (content, total) -> new PagedResult<>(content, page, size, total));
  }

  @Override
  public Mono<Product> update(Integer id, Product changes) {
    return findById(id)
        .map(
            current ->
                changes.toBuilder()
                    .id(current.id())
                    .regDate(current.regDate())
                    .modDate(clock.instant())
                    .build())
        .flatMap(productRepository::save);
  }

  @Override
  public Mono<Void> delete(Integer id) {
    return productRepository
        .deleteById(id)
        .flatMap(
            deleted -> deleted ? Mono.<Void>empty() : Mono.error(new ProductNotFoundException(id)));
  }
}

