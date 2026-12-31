package pe.com.scotiabank.mfunds.products.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import pe.com.scotiabank.mfunds.products.domain.exception.InvalidProductException;

@Builder(toBuilder = true)
public record Product(
    Integer id,
    String code,
    String name,
    String description,
    BigDecimal price,
    String category,
    Instant regDate,
    Instant modDate,
    Boolean state) {

  public Product {
    if (code == null || code.isBlank()) {
      throw new InvalidProductException("El código es obligatorio");
    }
    if (name == null || name.isBlank()) {
      throw new InvalidProductException("El nombre es obligatorio");
    }
    if (price == null || price.signum() < 0) {
      throw new InvalidProductException("El precio debe ser mayor o igual a 0");
    }
  }
}

