package pe.com.scotiabank.mfunds.products.adapters.web.dto;

import java.util.List;
import java.util.Map;

public record ApiResult<T>(T data, List<Notification> notifications) {

  public static <T> ApiResult<T> success(T data) {
    return new ApiResult<>(data, List.of());
  }

  public static ApiResult<Map<String, Object>> empty() {
    return success(Map.of());
  }

  public static ApiResult<Map<String, Object>> error(List<Notification> notifications) {
    return new ApiResult<>(Map.of(), notifications);
  }
}

