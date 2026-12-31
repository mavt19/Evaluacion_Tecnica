package pe.com.scotiabank.mfunds.products.adapters.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.reactive.server.WebTestClient;
import pe.com.scotiabank.mfunds.products.adapters.web.mapper.ProductWebMapperImpl;
import pe.com.scotiabank.mfunds.products.application.ports.input.ProductUseCase;
import pe.com.scotiabank.mfunds.products.domain.exception.DuplicateProductCodeException;
import pe.com.scotiabank.mfunds.products.domain.exception.ProductNotFoundException;
import pe.com.scotiabank.mfunds.products.domain.model.PagedResult;
import pe.com.scotiabank.mfunds.products.domain.model.Product;
import pe.com.scotiabank.mfunds.products.domain.model.ProductFilter;
import reactor.core.publisher.Mono;

@WebFluxTest(ProductController.class)
@Import(ProductWebMapperImpl.class)
class ProductControllerTest {

  private static final String VALID_BODY =
      """
      {"code":"FMU0001","name":"Fondo Mutuo","price":100.5,"category":"Fondo Mutuo","state":true}
      """;

  @Autowired private WebTestClient client;
  @MockitoBean private ProductUseCase productUseCase;

  @Test
  void createReturnsCreatedWithLocationAndSnakeCaseDates() {
    when(productUseCase.create(any())).thenReturn(Mono.just(product()));

    client
        .post()
        .uri("/api/products")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(VALID_BODY)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectHeader()
        .location("/api/products/1")
        .expectBody()
        .jsonPath("$.data.id")
        .isEqualTo(1)
        .jsonPath("$.data.reg_date")
        .isEqualTo("2025-12-01T09:00:00Z")
        .jsonPath("$.data.mod_date")
        .isEmpty()
        .jsonPath("$.notifications.length()")
        .isEqualTo(0);
  }

  @Test
  void createReportsEveryInvalidField() {
    client
        .post()
        .uri("/api/products")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(
            """
            {"code":"12345678901","name":" ","price":-1,"category":"Cuenta","state":true}
            """)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .jsonPath("$.notifications.length()")
        .isEqualTo(3)
        .jsonPath("$.notifications[0].description")
        .isEqualTo("code: admite máximo 10 caracteres")
        .jsonPath("$.notifications[1].description")
        .isEqualTo("name: es obligatorio")
        .jsonPath("$.notifications[2].description")
        .isEqualTo("price: debe ser mayor o igual a 0");

    verifyNoInteractions(productUseCase);
  }

  @ParameterizedTest
  @ValueSource(strings = {"{", "{\"price\":\"abc\"}"})
  void createRejectsUnreadableBody(String body) {
    client
        .post()
        .uri("/api/products")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(body)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .jsonPath("$.notifications[0].code")
        .isEqualTo("PRD_400");
  }

  @Test
  void createReturnsConflictWhenCodeIsDuplicated() {
    when(productUseCase.create(any()))
        .thenReturn(Mono.error(new DuplicateProductCodeException("FMU0001", null)));

    client
        .post()
        .uri("/api/products")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(VALID_BODY)
        .exchange()
        .expectStatus()
        .isEqualTo(409)
        .expectBody()
        .jsonPath("$.notifications[0].description")
        .isEqualTo("Ya existe un producto con el código FMU0001");
  }

  @Test
  void findByIdReturnsNotFound() {
    when(productUseCase.findById(7)).thenReturn(Mono.error(new ProductNotFoundException(7)));

    client
        .get()
        .uri("/api/products/7")
        .exchange()
        .expectStatus()
        .isNotFound()
        .expectBody()
        .jsonPath("$.data.length()")
        .isEqualTo(0)
        .jsonPath("$.notifications[0].category")
        .isEqualTo("NOT_FOUND");
  }

  @Test
  void findAllUsesDefaultPagination() {
    when(productUseCase.findAll(new ProductFilter(null, null, null), 1, 10))
        .thenReturn(Mono.just(new PagedResult<>(List.of(product()), 1, 10, 11)));

    client
        .get()
        .uri("/api/products")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.data.content[0].code")
        .isEqualTo("FMU0001")
        .jsonPath("$.data.total_elements")
        .isEqualTo(11)
        .jsonPath("$.data.total_pages")
        .isEqualTo(2);
  }

  @Test
  void findAllForwardsFilters() {
    when(productUseCase.findAll(new ProductFilter("crédito", "Crédito", false), 2, 5))
        .thenReturn(Mono.just(new PagedResult<>(List.of(), 2, 5, 0)));

    client
        .get()
        .uri("/api/products?q={q}&category={c}&state=false&page=2&size=5", "crédito", "Crédito")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.data.content")
        .isEmpty();
  }

  @ParameterizedTest
  @CsvSource({
    "page=0, page: debe ser mayor o igual a 1",
    "size=101, size: debe ser menor o igual a 100",
    "page=x, El cuerpo o los parámetros no tienen el formato esperado"
  })
  void findAllRejectsInvalidPagination(String query, String description) {
    client
        .get()
        .uri("/api/products?" + query)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .jsonPath("$.notifications[0].description")
        .isEqualTo(description);
  }

  @Test
  void updateReturnsUpdatedProduct() {
    when(productUseCase.update(eq(1), any())).thenReturn(Mono.just(product()));

    client
        .put()
        .uri("/api/products/1")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(VALID_BODY)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.data.code")
        .isEqualTo("FMU0001");
  }

  @Test
  void deleteReturnsEmptyData() {
    when(productUseCase.delete(1)).thenReturn(Mono.empty());

    client
        .delete()
        .uri("/api/products/1")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .json("{\"data\":{},\"notifications\":[]}", JsonCompareMode.STRICT);
  }

  @Test
  void unexpectedErrorsDoNotLeakDetails() {
    when(productUseCase.findById(1))
        .thenReturn(Mono.error(new IllegalStateException("detalle interno")));

    client
        .get()
        .uri("/api/products/1")
        .exchange()
        .expectStatus()
        .is5xxServerError()
        .expectBody()
        .jsonPath("$.notifications[0].description")
        .isEqualTo("Ocurrió un error inesperado. Inténtalo nuevamente.");
  }

  private static Product product() {
    return Product.builder()
        .id(1)
        .code("FMU0001")
        .name("Fondo Mutuo")
        .price(new BigDecimal("100.50"))
        .category("Fondo Mutuo")
        .regDate(Instant.parse("2025-12-01T09:00:00Z"))
        .state(true)
        .build();
  }
}

