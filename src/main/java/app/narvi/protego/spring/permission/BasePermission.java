package app.narvi.protego.spring.permission;

import java.util.List;

import com.google.common.reflect.TypeToken;

import app.narvi.protego.permission.Action;
import app.narvi.protego.permission.Permission;
import app.narvi.protego.permission.ProtectedResource;

public abstract class BasePermission<A extends Action, PR extends ProtectedResource, AC> implements Permission<A, PR, List<AC>> {

  protected A action;
  protected PR protectedResource;
  protected AC[] additionalContext;

  TypeToken<A> actionType = new TypeToken<A>(getClass()) {};
  TypeToken<PR> protectedResourceType = new TypeToken<PR>(getClass()) {};

  public BasePermission(A action, PR protectedResource, AC... additionalContext) {
    this.action = action;
    this.protectedResource = protectedResource;
    this.additionalContext = additionalContext;
  }

  @Override
  public A getAction() {
    return action;
  }

  @Override
  public PR getProtectedResource() {
    return protectedResource;
  }

  @Override
  public List<AC> getAdditionalContext() {
    return List.of(additionalContext);
  }

  public String toSimpleString() {
    return this.getClass().getSimpleName() + " (" + ((Enum)action).name() + ")";
  }

}
