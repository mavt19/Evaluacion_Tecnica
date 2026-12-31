package pe.com.scotiabank.mfunds.products.domain.exception;

public class InvalidProductException extends RuntimeException {

  public InvalidProductException(String message) {
    super(message);
  }
}

