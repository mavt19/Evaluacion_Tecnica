package pe.com.scotiabank.mfunds.products.adapters.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import pe.com.scotiabank.mfunds.products.adapters.repository.entity.ProductEntity;

public interface ProductReactiveRepository extends ReactiveCrudRepository<ProductEntity, Integer> {}

