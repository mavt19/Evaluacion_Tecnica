package pe.com.scotiabank.mfunds.products.domain.model;

import java.util.List;

public record PagedResult<T>(List<T> content, int page, int size, long totalElements) {

  public int totalPages() {
    return (int) Math.ceil((double) totalElements / size);
  }
}

