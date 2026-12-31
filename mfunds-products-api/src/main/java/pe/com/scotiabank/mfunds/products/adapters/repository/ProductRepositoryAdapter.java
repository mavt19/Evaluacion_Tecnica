package pe.com.scotiabank.mfunds.products.adapters.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import pe.com.scotiabank.mfunds.products.adapters.repository.entity.ProductEntity;
import pe.com.scotiabank.mfunds.products.adapters.repository.mapper.ProductEntityMapper;
import pe.com.scotiabank.mfunds.products.application.ports.output.ProductRepositoryPort;
import pe.com.scotiabank.mfunds.products.domain.exception.DuplicateProductCodeException;
import pe.com.scotiabank.mfunds.products.domain.model.Product;
import pe.com.scotiabank.mfunds.products.domain.model.ProductFilter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepositoryPort {

  private final ProductReactiveRepository repository;
  private final R2dbcEntityTemplate template;
  private final ProductEntityMapper mapper;

  @Override
  public Mono<Product> save(Product product) {
    return repository
        .save(mapper.toEntity(product))
        .map(mapper::toModel)
        .onErrorMap(
            DuplicateKeyException.class,
            ex -> new DuplicateProductCodeException(product.code(), ex));
  }

  @Override
  public Mono<Product> findById(Integer id) {
    return repository.findById(id).map(mapper::toModel);
  }

  @Override
  public Flux<Product> findByFilter(ProductFilter filter, long offset, int limit) {
    var query = Query.query(buildCriteria(filter)).sort(Sort.by("id")).offset(offset).limit(limit);
    return template.select(ProductEntity.class).matching(query).all().map(mapper::toModel);
  }

  @Override
  public Mono<Long> countByFilter(ProductFilter filter) {
    return template.count(Query.query(buildCriteria(filter)), ProductEntity.class);
  }

  @Override
  public Mono<Boolean> deleteById(Integer id) {
    return template
        .delete(Query.query(Criteria.where("id").is(id)), ProductEntity.class)
        .map(rows -> rows > 0);
  }

  private Criteria buildCriteria(ProductFilter filter) {
    var criteria = Criteria.empty();
    if (StringUtils.hasText(filter.name())) {
      criteria =
          criteria.and("name").like("%" + escapeLike(filter.name().trim()) + "%").ignoreCase(true);
    }
    if (StringUtils.hasText(filter.category())) {
      criteria = criteria.and("category").is(filter.category().trim()).ignoreCase(true);
    }
    if (filter.state() != null) {
      criteria = criteria.and("state").is(filter.state());
    }
    return criteria;
  }

  private String escapeLike(String value) {
    return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
  }
}

