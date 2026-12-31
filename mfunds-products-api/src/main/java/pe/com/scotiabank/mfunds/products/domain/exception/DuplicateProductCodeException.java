package pe.com.scotiabank.mfunds.products.domain.exception;

public class DuplicateProductCodeException extends RuntimeException {

  public DuplicateProductCodeException(String code, Throwable cause) {
    super("Ya existe un producto con el código " + code, cause);
  }
}

