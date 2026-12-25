package app.narvi.protego.spring.rules;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import app.narvi.protego.PolicyRule;
import app.narvi.protego.permission.BasePermission;

@Component
@Scope(value = ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public abstract class SpringBeanPolicyRule<P extends BasePermission> extends PolicyRule<P> {

  public SpringBeanPolicyRule(P permission) {
    super(permission);
  }

}
