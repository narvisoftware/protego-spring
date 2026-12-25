package app.narvi.protego.spring.rules.hamcrest;

public class DenyException extends RuntimeException {

  public DenyException(String message) {
    super(message);
  }

}
