package pe.com.scotiabank.mfunds.products.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pe.com.scotiabank.mfunds.products.domain.exception.InvalidProductException;

class ProductTest {

  @ParameterizedTest
  @CsvSource({
    "' ', Fondo, 10, El código es obligatorio",
    "FMU0001, , 10, El nombre es obligatorio",
    "FMU0001, Fondo, -0.01, El precio debe ser mayor o igual a 0",
    "FMU0001, Fondo, , El precio debe ser mayor o igual a 0"
  })
  void rejectsInvalidProducts(String code, String name, BigDecimal price, String message) {
    var builder = Product.builder().code(code).name(name).price(price);

    assertThatThrownBy(builder::build)
        .isInstanceOf(InvalidProductException.class)
        .hasMessage(message);
  }

  @Test
  void acceptsPriceZero() {
    var product = Product.builder().code("FMU0001").name("Fondo").price(BigDecimal.ZERO).build();

    assertThat(product.price()).isZero();
  }
}

