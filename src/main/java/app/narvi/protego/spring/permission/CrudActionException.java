package app.narvi.protego.spring.permission;
import java.util.List;

import app.narvi.protego.PolicyException;

public class CrudActionException extends PolicyException {

  public CrudActionException(String message, CrudAction action, Object protectedResources) {
    super(message, action, List.of(protectedResources));
  }

  public CrudActionException(String message, CrudAction action, Object protectedResources, Throwable cause) {
    super(message, action, List.of(protectedResources), cause);
  }

  public CrudActionException(String message) {
    super(message);
  }

  public CrudActionException(String message, Throwable cause) {
    super(message, cause);
  }

  @Override
  public CrudAction getAction() {
    return (CrudAction)action;
  }

}
