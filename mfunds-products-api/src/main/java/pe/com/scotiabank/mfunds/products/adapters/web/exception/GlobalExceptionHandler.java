package pe.com.scotiabank.mfunds.products.adapters.web.exception;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;
import pe.com.scotiabank.mfunds.products.adapters.web.dto.ApiResult;
import pe.com.scotiabank.mfunds.products.adapters.web.dto.Notification;
import pe.com.scotiabank.mfunds.products.domain.exception.DuplicateProductCodeException;
import pe.com.scotiabank.mfunds.products.domain.exception.InvalidProductException;
import pe.com.scotiabank.mfunds.products.domain.exception.ProductNotFoundException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  private static final String INVALID_REQUEST = "Solicitud inválida";

  @ExceptionHandler(ProductNotFoundException.class)
  public ResponseEntity<ApiResult<Map<String, Object>>> handleNotFound(
      ProductNotFoundException ex) {
    return build(
        HttpStatus.NOT_FOUND, "PRD_404", "Producto no encontrado", List.of(ex.getMessage()));
  }

  @ExceptionHandler(DuplicateProductCodeException.class)
  public ResponseEntity<ApiResult<Map<String, Object>>> handleDuplicateCode(
      DuplicateProductCodeException ex) {
    return build(HttpStatus.CONFLICT, "PRD_409", "Código duplicado", List.of(ex.getMessage()));
  }

  @ExceptionHandler(InvalidProductException.class)
  public ResponseEntity<ApiResult<Map<String, Object>>> handleInvalidProduct(
      InvalidProductException ex) {
    return build(HttpStatus.BAD_REQUEST, "PRD_400", INVALID_REQUEST, List.of(ex.getMessage()));
  }

  @ExceptionHandler(WebExchangeBindException.class)
  public ResponseEntity<ApiResult<Map<String, Object>>> handleInvalidBody(
      WebExchangeBindException ex) {
    var details =
        ex.getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .sorted()
            .toList();
    return build(HttpStatus.BAD_REQUEST, "PRD_400", INVALID_REQUEST, details);
  }

  @ExceptionHandler(HandlerMethodValidationException.class)
  public ResponseEntity<ApiResult<Map<String, Object>>> handleInvalidParams(
      HandlerMethodValidationException ex) {
    var details =
        ex.getParameterValidationResults().stream()
            .flatMap(result ->
                result.getResolvableErrors().stream()
                    .map(error ->
                        result.getMethodParameter().getParameterName()
                            + ": "
                            + error.getDefaultMessage()))
            .toList();
    return build(HttpStatus.BAD_REQUEST, "PRD_400", INVALID_REQUEST, details);
  }

  @ExceptionHandler(ServerWebInputException.class)
  public ResponseEntity<ApiResult<Map<String, Object>>> handleUnreadableInput(
      ServerWebInputException ex) {
    return build(
        HttpStatus.BAD_REQUEST,
        "PRD_400",
        INVALID_REQUEST,
        List.of("El cuerpo o los parámetros no tienen el formato esperado"));
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ApiResult<Map<String, Object>>> handleResponseStatus(
      ResponseStatusException ex) {
    var status = ex.getStatusCode();
    return build(
        status,
        "PRD_" + status.value(),
        "No se pudo procesar la solicitud",
        List.of(ex.getReason() == null ? status.toString() : ex.getReason()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResult<Map<String, Object>>> handleUnexpected(Exception ex) {
    log.error("Error no controlado", ex);
    return build(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "PRD_500",
        "Error interno",
        List.of("Ocurrió un error inesperado. Inténtalo nuevamente."));
  }

  private ResponseEntity<ApiResult<Map<String, Object>>> build(
      HttpStatusCode status, String code, String message, List<String> descriptions) {
    var resolved = HttpStatus.resolve(status.value());
    var category = resolved == null ? String.valueOf(status.value()) : resolved.name();
    var notifications =
        descriptions.stream()
            .map(description ->
                Notification.builder()
                    .code(code)
                    .message(message)
                    .description(description)
                    .category(category)
                    .severity("ERROR")
                    .uuid(UUID.randomUUID().toString())
                    .timestamp(Instant.now())
                    .build())
            .toList();
    return ResponseEntity.status(status).body(ApiResult.error(notifications));
  }
}

