package app.narvi.protego.spring.rules.impl.user;

import app.narvi.User;
import app.narvi.protego.permission.BasePermission;
import app.narvi.protego.permission.CrudAction;

public class UserAccessPermission extends BasePermission<User, CrudAction, Object> {

  public UserAccessPermission(User protectedResource, CrudAction action) {
    super(protectedResource, action, null);
  }
}
