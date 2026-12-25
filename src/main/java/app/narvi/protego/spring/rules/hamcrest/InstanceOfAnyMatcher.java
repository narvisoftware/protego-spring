package app.narvi.protego.spring.rules.hamcrest;

import java.util.Collection;

import org.hamcrest.Description;
import org.hamcrest.TypeSafeDiagnosingMatcher;

public class InstanceOfAnyMatcher extends TypeSafeDiagnosingMatcher<Object> {

  private final Collection<Class<?>> supportedTypes;

  public InstanceOfAnyMatcher(Collection<Class<?>> supportedTypes) {
    this.supportedTypes = supportedTypes;
  }

  @Override
  protected boolean matchesSafely(Object item, Description mismatchDescription) {
    if (item == null) {
      mismatchDescription.appendText("was null");
      return false;
    }

    for (Class<?> type : supportedTypes) {
      if (type.isInstance(item)) {
        return true;
      }
    }

    mismatchDescription
        .appendText("type was ")
        .appendValue(item.getClass());
    return false;
  }

  @Override
  public void describeTo(Description description) {
    description.appendText("instance of any of ");
    description.appendValueList("[", ", ", "]", supportedTypes);
  }
}
