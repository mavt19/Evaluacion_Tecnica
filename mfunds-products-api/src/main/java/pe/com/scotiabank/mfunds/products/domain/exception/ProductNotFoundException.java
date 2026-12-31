package pe.com.scotiabank.mfunds.products.domain.exception;

public class ProductNotFoundException extends RuntimeException {

  public ProductNotFoundException(Integer id) {
    super("No existe un producto con id " + id);
  }
}

