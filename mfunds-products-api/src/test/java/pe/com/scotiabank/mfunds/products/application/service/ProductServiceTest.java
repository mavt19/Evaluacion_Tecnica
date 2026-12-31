package pe.com.scotiabank.mfunds.products.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.scotiabank.mfunds.products.application.ports.output.ProductRepositoryPort;
import pe.com.scotiabank.mfunds.products.domain.exception.ProductNotFoundException;
import pe.com.scotiabank.mfunds.products.domain.model.Product;
import pe.com.scotiabank.mfunds.products.domain.model.ProductFilter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

  private static final Instant NOW = Instant.parse("2026-01-20T10:00:00Z");
  private static final Instant REGISTERED = Instant.parse("2025-12-01T09:00:00Z");

  @Mock private ProductRepositoryPort productRepository;

  private ProductService service;

  @BeforeEach
  void setUp() {
    service = new ProductService(productRepository, Clock.fixed(NOW, ZoneOffset.UTC));
  }

  @Test
  void createAssignsRegistrationDate() {
    var input = product();
    when(productRepository.save(any()))
        .thenAnswer(call -> Mono.just(call.<Product>getArgument(0).toBuilder().id(1).build()));

    StepVerifier.create(service.create(input))
        .expectNext(product().toBuilder().id(1).regDate(NOW).build())
        .verifyComplete();

    verify(productRepository).save(product().toBuilder().regDate(NOW).build());
  }

  @Test
  void findByIdFailsWhenProductDoesNotExist() {
    when(productRepository.findById(7)).thenReturn(Mono.empty());

    StepVerifier.create(service.findById(7)).verifyError(ProductNotFoundException.class);
  }

  @Test
  void findAllTranslatesPageIntoOffsetAndComputesTotalPages() {
    var filter = new ProductFilter("crédito", null, true);
    when(productRepository.findByFilter(filter, 10L, 5)).thenReturn(Flux.just(product()));
    when(productRepository.countByFilter(filter)).thenReturn(Mono.just(11L));

    StepVerifier.create(service.findAll(filter, 3, 5))
        .assertNext(result -> {
          assertThat(result.content()).containsExactly(product());
          assertThat(result.page()).isEqualTo(3);
          assertThat(result.totalElements()).isEqualTo(11);
          assertThat(result.totalPages()).isEqualTo(3);
        })
        .verifyComplete();
  }

  @Test
  void updateKeepsIdentityAndSetsModificationDate() {
    var current = product().toBuilder().id(1).regDate(REGISTERED).build();
    var changes = product().toBuilder().name("Nuevo nombre").state(false).build();
    when(productRepository.findById(1)).thenReturn(Mono.just(current));
    when(productRepository.save(any())).thenAnswer(call -> Mono.just(call.getArgument(0)));

    StepVerifier.create(service.update(1, changes))
        .expectNext(changes.toBuilder().id(1).regDate(REGISTERED).modDate(NOW).build())
        .verifyComplete();
  }

  @Test
  void deleteFailsWhenProductDoesNotExist() {
    when(productRepository.deleteById(7)).thenReturn(Mono.just(false));

    StepVerifier.create(service.delete(7)).verifyError(ProductNotFoundException.class);
  }

  private static Product product() {
    return Product.builder()
        .code("FMU0001")
        .name("Fondo Mutuo Conservador")
        .price(new BigDecimal("100.00"))
        .category("Fondo Mutuo")
        .state(true)
        .build();
  }
}

