package app.narvi.protego.spring.rules.impl.user;

import static app.narvi.TestApplication.CURRENT_SUBJECT;
import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.DENY;
import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.PERMIT;
import static app.narvi.protego.permission.PermissionDecision.with;

import java.util.NoSuchElementException;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import app.narvi.User;
import app.narvi.protego.permission.PermissionDecision;
import app.narvi.protego.spring.rules.SpringBeanPolicyRule;

@Component
@Scope(value = ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class UserAccessPolicyRule extends SpringBeanPolicyRule<UserAccessPermission> {

  public UserAccessPolicyRule(UserAccessPermission permission) {
    super(permission);
  }

  @Override
  public PermissionDecision votePermission() {
    try {
      User user = CURRENT_SUBJECT.get();
      return with(PERMIT).reason("There is a user on scope.");
    } catch (NoSuchElementException e) {
      return with(DENY).reason("There is no user on scope");
    }
  }

}
