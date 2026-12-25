package app.narvi.protego.spring.rules.hamcrest;

import static org.hamcrest.CoreMatchers.equalTo;

import org.checkerframework.checker.units.qual.A;
import org.hamcrest.FeatureMatcher;

import app.narvi.protego.permission.BasePermission;

public final class HasActionMatcher <A extends Enum>
    extends FeatureMatcher<BasePermission, A> {

  public HasActionMatcher(A expected) {
    super(
        equalTo(expected),
        "permission with action " + expected,
        "action"
    );
  }

  @Override
  protected A featureValueOf(BasePermission actual) {
    return (A) actual.getAction();
  }
}
