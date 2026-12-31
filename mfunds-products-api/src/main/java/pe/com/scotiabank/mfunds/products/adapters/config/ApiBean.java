package pe.com.scotiabank.mfunds.products.adapters.config;

import java.time.Clock;
import java.time.ZoneOffset;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.com.scotiabank.mfunds.products.application.ports.input.ProductUseCase;
import pe.com.scotiabank.mfunds.products.application.ports.output.ProductRepositoryPort;
import pe.com.scotiabank.mfunds.products.application.service.ProductService;

@Configuration
public class ApiBean {

  @Bean
  public Clock clock() {
    return Clock.tickMillis(ZoneOffset.UTC);
  }

  @Bean
  public ProductUseCase productUseCase(ProductRepositoryPort productRepository, Clock clock) {
    return new ProductService(productRepository, clock);
  }
}

