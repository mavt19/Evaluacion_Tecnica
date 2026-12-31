package pe.com.scotiabank.mfunds.products;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(
    webEnvironment = WebEnvironment.RANDOM_PORT,
    properties = "spring.r2dbc.url=r2dbc:h2:mem:///integration-test;DB_CLOSE_DELAY=-1")
class ProductApiIntegrationTest {

  @LocalServerPort private int port;

  private WebTestClient client;

  @BeforeEach
  void setUp() {
    client = WebTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
  }

  @Test
  void seedDataIsAvailableAndFilterable() {
    client
        .get()
        .uri("/api/products?q={q}&category={c}", "crédito", "Tarjeta")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.data.total_elements")
        .isEqualTo(3)
        .jsonPath("$.data.content[0].name")
        .isEqualTo("Tarjeta de Crédito Clásica")
        .jsonPath("$.data.content[0].reg_date")
        .isEqualTo("2025-12-06T09:00:00Z");
  }

  @Test
  void productLifecycle() {
    URI location =
        client
            .post()
            .uri("/api/products")
            .bodyValue(body("FMU0099", "Fondo Mutuo Conservador"))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody()
            .returnResult()
            .getResponseHeaders()
            .getLocation();
    assertThat(location).isNotNull();

    client
        .post()
        .uri("/api/products")
        .bodyValue(body("FMU0099", "Repetido"))
        .exchange()
        .expectStatus()
        .isEqualTo(409);

    client
        .put()
        .uri(location.getPath())
        .bodyValue(body("FMU0099", "Fondo Mutuo Moderado"))
        .exchange()
        .expectStatus()
        .isOk();

    client
        .get()
        .uri(location.getPath())
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.data.name")
        .isEqualTo("Fondo Mutuo Moderado")
        .jsonPath("$.data.mod_date")
        .isNotEmpty();

    client.delete().uri(location.getPath()).exchange().expectStatus().isOk();
    client.get().uri(location.getPath()).exchange().expectStatus().isNotFound();
  }

  @Test
  void corsAllowsTheFrontendOriginOnly() {
    client
        .get()
        .uri("/api/products")
        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
        .exchange()
        .expectStatus()
        .isOk()
        .expectHeader()
        .valueEquals(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173");

    client
        .get()
        .uri("/api/products")
        .header(HttpHeaders.ORIGIN, "http://otro-origen.test")
        .exchange()
        .expectStatus()
        .isForbidden();
  }

  private static Map<String, Object> body(String code, String name) {
    return Map.of(
        "code", code, "name", name, "price", 100.5, "category", "Fondo Mutuo", "state", true);
  }
}

