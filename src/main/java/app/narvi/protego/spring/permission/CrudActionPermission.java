package app.narvi.protego.spring.permission;

import app.narvi.protego.permission.ProtectedResource;

public class CrudActionPermission extends BasePermission {

  ProtectedResource protectedResource;

  public CrudActionPermission(CrudAction action, ProtectedResource protectedResource) {
    super(action, protectedResource);
    this.protectedResource = protectedResource;
  }

  @Override
  public CrudAction getAction() {
    return (CrudAction) action;
  }

  public ProtectedResource getProtectedResource() {
    return protectedResource;
  }
}
