package app.narvi.protego.spring.rules.hamcrest;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

public class SameDayMatcher extends TypeSafeMatcher<Instant> {

  private final LocalDate expectedDate;

  public SameDayMatcher(Instant expectedInstant) {
    // We immediately convert the expected Instant to a UTC LocalDate
    this.expectedDate = LocalDate.ofInstant(expectedInstant, ZoneOffset.UTC);
  }

  @Override
  protected boolean matchesSafely(Instant actualInstant) {
    if (actualInstant == null) {
      return false;
    }

    // Convert the actual Instant to UTC LocalDate for comparison
    LocalDate actualDate = LocalDate.ofInstant(actualInstant, ZoneOffset.UTC);

    return expectedDate.equals(actualDate);
  }

  @Override
  public void describeTo(Description description) {
    description.appendText("an instant on (UTC) ")
        .appendValue(expectedDate);
  }

  @Override
  protected void describeMismatchSafely(Instant item, Description mismatchDescription) {
    LocalDate actualDate = LocalDate.ofInstant(item, ZoneOffset.UTC);
    mismatchDescription.appendText("was on (UTC) ")
        .appendValue(actualDate);
  }

}
