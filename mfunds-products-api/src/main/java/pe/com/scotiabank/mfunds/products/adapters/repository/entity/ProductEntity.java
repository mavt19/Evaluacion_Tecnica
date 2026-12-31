package pe.com.scotiabank.mfunds.products.adapters.repository.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("PRODUCTS")
@NoArgsConstructor
@Data
public class ProductEntity {

  @Id private Integer id;

  private String code;

  private String name;

  private String description;

  private BigDecimal price;

  private String category;

  private LocalDateTime regDate;

  private LocalDateTime modDate;

  private Boolean state;
}

