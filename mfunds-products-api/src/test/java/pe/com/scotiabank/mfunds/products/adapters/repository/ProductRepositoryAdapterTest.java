package pe.com.scotiabank.mfunds.products.adapters.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.r2dbc.test.autoconfigure.DataR2dbcTest;
import org.springframework.context.annotation.Import;
import pe.com.scotiabank.mfunds.products.adapters.repository.mapper.ProductEntityMapperImpl;
import pe.com.scotiabank.mfunds.products.domain.exception.DuplicateProductCodeException;
import pe.com.scotiabank.mfunds.products.domain.model.Product;
import pe.com.scotiabank.mfunds.products.domain.model.ProductFilter;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@DataR2dbcTest(properties = "spring.r2dbc.url=r2dbc:h2:mem:///repository-test;DB_CLOSE_DELAY=-1")
@Import({ProductRepositoryAdapter.class, ProductEntityMapperImpl.class})
class ProductRepositoryAdapterTest {

  private static final ProductFilter NO_FILTER = new ProductFilter(null, null, null);

  @Autowired private ProductRepositoryAdapter adapter;
  @Autowired private ProductReactiveRepository repository;

  @BeforeEach
  void loadData() {
    repository
        .deleteAll()
        .thenMany(
            Flux.just(
                    product("P1", "Crédito Personal", "Crédito", true),
                    product("P2", "Crédito 100% Digital", "Crédito", false),
                    product("P3", "Cuenta Sueldo", "Cuenta", true))
                .concatMap(adapter::save))
        .blockLast();
  }

  @Test
  void savedProductIsReadBackUnchanged() {
    var saved = adapter.save(product("P4", "Tarjeta Oro", "Tarjeta", true)).block();

    assertThat(saved).isNotNull();
    assertThat(saved.id()).isNotNull();
    StepVerifier.create(adapter.findById(saved.id())).expectNext(saved).verifyComplete();
  }

  @Test
  void saveTranslatesUniqueViolationIntoDomainException() {
    StepVerifier.create(adapter.save(product("P1", "Otro", "Cuenta", true)))
        .verifyError(DuplicateProductCodeException.class);
  }

  @Test
  void filtersCombineAndIgnoreCase() {
    assertThat(codes(new ProductFilter("CRÉDITO", null, null))).containsExactly("P1", "P2");
    assertThat(codes(new ProductFilter("crédito", "crédito", true))).containsExactly("P1");
    assertThat(codes(new ProductFilter(" ", "Cuenta", null))).containsExactly("P3");
  }

  @Test
  void paginatesOrderedById() {
    StepVerifier.create(adapter.findByFilter(NO_FILTER, 2, 2).map(Product::code))
        .expectNext("P3")
        .verifyComplete();
    StepVerifier.create(adapter.countByFilter(NO_FILTER)).expectNext(3L).verifyComplete();
  }

  @Test
  void deleteReportsWhetherTheProductExisted() {
    var id = adapter.findByFilter(NO_FILTER, 0, 1).blockFirst().id();

    StepVerifier.create(adapter.deleteById(id)).expectNext(true).verifyComplete();
    StepVerifier.create(adapter.deleteById(id)).expectNext(false).verifyComplete();
  }

  private List<String> codes(ProductFilter filter) {
    return adapter.findByFilter(filter, 0, 10).map(Product::code).collectList().block();
  }

  private static Product product(String code, String name, String category, boolean state) {
    return Product.builder()
        .code(code)
        .name(name)
        .price(new BigDecimal("10.50"))
        .category(category)
        .regDate(Instant.parse("2025-12-01T09:00:00.123Z"))
        .state(state)
        .build();
  }
}

