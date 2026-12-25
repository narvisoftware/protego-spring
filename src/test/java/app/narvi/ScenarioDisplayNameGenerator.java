package app.narvi;

import java.lang.reflect.Method;
import java.util.stream.Collectors;

import com.google.common.base.Splitter;
import com.google.common.primitives.Ints;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Order;
import org.junit.platform.commons.util.ClassUtils;
import org.junit.platform.commons.util.Preconditions;


public class ScenarioDisplayNameGenerator implements DisplayNameGenerator {

  @Override
  public String generateDisplayNameForClass(Class<?> testClass) {
    String name = testClass.getName();
    int lastDot = name.lastIndexOf('.');
    return name.substring(lastDot + 1);
  }

  @Override
  public String generateDisplayNameForNestedClass(Class<?> nestedClass) {
    return nestedClass.getSimpleName();
  }

  @Override
  public String generateDisplayNameForMethod(Class<?> testClass, Method testMethod) {
    if (testMethod.getAnnotation(TestExecutionSteps.Scenario.class) != null) {
      String order = "[rd]";
      if (testMethod.getAnnotation(Order.class) != null) {
        order = "[" + String.format("%02d", testMethod.getAnnotation(Order.class).value()) + "]";
      }
      String scenarioName = testMethod.getAnnotation(TestExecutionSteps.Scenario.class).value();
      var scenarioNameSplitted = Splitter.on('.')
          .trimResults()
          .omitEmptyStrings()
          .splitToList(scenarioName);

      Integer testNumber = -1;
      if(scenarioNameSplitted.size() > 1 && Ints.tryParse(scenarioNameSplitted.get(0)) != null) {
        testNumber = Ints.tryParse(scenarioNameSplitted.get(0));
      }
      String testNumberAsString = testNumber == -1 ? "??" : String.format("%02d",testNumber);
      String testNamePart = scenarioNameSplitted.stream().skip(1).collect(Collectors.joining("."));
      return order +" " + testNumberAsString + ". " + testNamePart + " (" + testMethod.getName() + "())";
    }
    return testMethod.getName() + parameterTypesAsString(testMethod);
  }

  static String parameterTypesAsString(Method method) {
    Preconditions.notNull(method, "Method must not be null");
    return '(' + ClassUtils.nullSafeToString(Class::getSimpleName, method.getParameterTypes()) + ')';
  }

}
