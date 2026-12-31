package pe.com.scotiabank.mfunds.products.adapters.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.com.scotiabank.mfunds.products.adapters.web.dto.ApiResult;
import pe.com.scotiabank.mfunds.products.adapters.web.dto.ProductPageResponse;
import pe.com.scotiabank.mfunds.products.adapters.web.dto.ProductRequest;
import pe.com.scotiabank.mfunds.products.adapters.web.dto.ProductResponse;
import pe.com.scotiabank.mfunds.products.adapters.web.mapper.ProductWebMapper;
import pe.com.scotiabank.mfunds.products.application.ports.input.ProductUseCase;
import pe.com.scotiabank.mfunds.products.domain.model.ProductFilter;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

  private final ProductUseCase productUseCase;
  private final ProductWebMapper mapper;

  @PostMapping
  public Mono<ResponseEntity<ApiResult<ProductResponse>>> create(
      @Valid @RequestBody ProductRequest request) {
    return productUseCase
        .create(mapper.toModel(request))
        .map(mapper::toResponse)
        .map(
            product ->
                ResponseEntity.created(URI.create("/api/products/" + product.id()))
                    .body(ApiResult.success(product)));
  }

  @GetMapping("/{id}")
  public Mono<ApiResult<ProductResponse>> findById(@PathVariable Integer id) {
    return productUseCase.findById(id).map(mapper::toResponse).map(ApiResult::success);
  }

  @GetMapping
  public Mono<ApiResult<ProductPageResponse>> findAll(
      @RequestParam(defaultValue = "1") @Min(value = 1, message = "debe ser mayor o igual a 1")
          int page,
      @RequestParam(defaultValue = "10")
          @Min(value = 1, message = "debe ser mayor o igual a 1")
          @Max(value = 100, message = "debe ser menor o igual a 100")
          int size,
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String category,
      @RequestParam(required = false) Boolean state) {
    return productUseCase
        .findAll(new ProductFilter(q, category, state), page, size)
        .map(mapper::toPageResponse)
        .map(ApiResult::success);
  }

  @PutMapping("/{id}")
  public Mono<ApiResult<ProductResponse>> update(
      @PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
    return productUseCase
        .update(id, mapper.toModel(request))
        .map(mapper::toResponse)
        .map(ApiResult::success);
  }

  @DeleteMapping("/{id}")
  public Mono<ApiResult<Map<String, Object>>> delete(@PathVariable Integer id) {
    return productUseCase.delete(id).thenReturn(ApiResult.empty());
  }
}

