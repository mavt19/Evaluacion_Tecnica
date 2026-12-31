package pe.com.scotiabank.mfunds.products.adapters.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record ProductPageResponse(
    List<ProductResponse> content,
    int page,
    int size,
    @JsonProperty("total_elements") long totalElements,
    @JsonProperty("total_pages") int totalPages) {}

