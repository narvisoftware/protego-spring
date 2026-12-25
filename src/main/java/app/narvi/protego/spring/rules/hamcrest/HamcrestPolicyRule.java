package app.narvi.protego.spring.rules.hamcrest;

import static org.hamcrest.CoreMatchers.isA;
import static org.hamcrest.CoreMatchers.not;

import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.DENY;
import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.INCOMPATIBLE_RULE;
import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.PERMIT;
import static app.narvi.protego.permission.PermissionDecision.with;

import java.time.Instant;
import java.util.Collection;

import org.hamcrest.CoreMatchers;
import org.hamcrest.Matcher;

import app.narvi.protego.permission.BasePermission;
import app.narvi.protego.permission.PermissionDecision;
import app.narvi.protego.spring.rules.SpringBeanPolicyRule;

public abstract class HamcrestPolicyRule<P extends BasePermission> extends SpringBeanPolicyRule<P> {

  public HamcrestPolicyRule(P permission) {
    super(permission);
  }

  public abstract void vote();


  @Override
  public PermissionDecision votePermission() {
    try {
      vote();
    } catch (PermitException e) {
      return with(PERMIT).reason(e.getMessage());
    } catch (DenyException e) {
      return with(DENY).reason(e.getMessage());
    }
    return with(INCOMPATIBLE_RULE).reason(this.getClass().getSimpleName() + " did not voted.");
  }

  public static <T> void permitIf(T actual, Matcher<?> matcher, String reason) {
    if (matcher.matches(actual)) {
      throw new PermitException(reason);
    }
  }

  public static <T> void denyIf(T actual, Matcher<? super T> matcher, String reason) {
    if (matcher.matches(actual)) {
      throw new DenyException(reason);
    }
  }

  public static <T> void permitIf(Matcher<? super T> matcher, String reason) {
    if (matcher.matches(true)) {
      throw new PermitException(reason);
    }
  }

  public static <T> void denyIf(Matcher<? super T> matcher, String reason) {
    if (matcher.matches(true)) {
      throw new DenyException(reason);
    }
  }

  public void permit(String reason) {
    throw new PermitException(reason);
  }

  public void deny(String reason) {
    throw new DenyException(reason);
  }

  protected static Matcher<? extends BasePermission> hasAction(Enum expected) {
    return new HasActionMatcher(expected);
  }

  public static Matcher<Object> instanceOfAny(Collection<Class<?>> supportedTypes) {
    return new InstanceOfAnyMatcher(supportedTypes);
  }

  public static Matcher<Instant> sameDay(Instant expected) {
    return new SameDayMatcher(expected);
  }

  public static <T> Matcher<T> within(Matcher<T> matcher) {
    return matcher;
  }

  public static <T> Matcher<T> isNotA(Class<T> matcher) {
    return not(isA(matcher));
  }


}
