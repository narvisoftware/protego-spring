package app.narvi.protego.spring.rules;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.GenericDeclaration;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.google.common.collect.ImmutableMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.stereotype.Component;

import app.narvi.protego.permission.Action;
import app.narvi.protego.permission.Permission;
import app.narvi.protego.PolicyRule;
import app.narvi.protego.PolicyRulesProvider;
import app.narvi.protego.spring.permission.BasePermission;

@Component
public class ScanningPolicyRuleProvider implements PolicyRulesProvider, InitializingBean {

  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @Autowired
  ApplicationContext applicationContext;

  @Value("${protego.policyRules.packageToScan:app.narvi}")
  private String baseScanPackage;

  private static List<Class<? extends SpringBeanPolicyRule>> policyRules;

  public ScanningPolicyRuleProvider() {
  }

  @Override
  public void afterPropertiesSet() {
    if (baseScanPackage == null) {
      throw new IllegalArgumentException("Spring property 'protego.policyRules.packageToScan' must be defined");
    }
    baseScanPackage = baseScanPackage.replace('.', '/');
    findPolicyRulesInClasspath();
  }

  private void findPolicyRulesInClasspath() {
    ClassPathScanningCandidateComponentProvider provider = new ClassPathScanningCandidateComponentProvider(false);
    provider.addIncludeFilter(new AssignableTypeFilter(SpringBeanPolicyRule.class));
    Set<BeanDefinition> components = provider.findCandidateComponents(baseScanPackage);

    policyRules = components.stream()
        .map(BeanDefinition::getBeanClassName)
        .map(className -> {
          try {
            return (Class<? extends SpringBeanPolicyRule>) Class.forName(className);
          } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
          }
        })
        .collect(Collectors.toList());
    logFoundInClasspathPolicyRules();
  }

  @Override
  public VotingPolicyRulesCollection collect(Permission permission) {

    VotingPolicyRulesCollection votingPolicyRulesCollection = new VotingPolicyRulesCollection();

    for (Class<? extends SpringBeanPolicyRule> policyRule : policyRules) {
      Constructor[] constructors = policyRule.getConstructors();
      boolean hasSameType = Arrays.stream(constructors)
          .filter(c -> c.getParameterTypes()[0].isAssignableFrom(permission.getClass()))
          .findFirst().isPresent();

      if (hasSameType) {
        try {
          votingPolicyRulesCollection.addVotingPolicyRules(applicationContext.getBean(policyRule, permission)
          );
        } catch (Exception e) {
          votingPolicyRulesCollection.addUnableToVotePolicyRules(policyRule,
              "Cannot instantiate permission: " + e.getMessage());
        }
      } else {
        votingPolicyRulesCollection.addUnableToVotePolicyRules(policyRule,
            "Permission " + getClass().getSimpleName() + " does not have constructor of type "
                + permission.getClass().getSimpleName());
      }
    }
    return votingPolicyRulesCollection;
  }

  private void logFoundInClasspathPolicyRules() {
    Map<String, Map<String, String>> policyRulesLog = new LinkedHashMap<>();
    for (int a=0; a < policyRules.size(); a++) {
      Class<? extends SpringBeanPolicyRule> aPolicyRuleClass = policyRules.get(a);

      Type superClassType = aPolicyRuleClass.getGenericSuperclass();
      while (superClassType instanceof Class) {
        superClassType = ((Class) superClassType).getGenericSuperclass();
      }
      Class<? extends BasePermission> permissionType = (Class<? extends BasePermission>)
          ((ParameterizedType) superClassType).getActualTypeArguments()[0];

      policyRulesLog.put(aPolicyRuleClass.getSimpleName(), ImmutableMap
          .<String, String>builder()
          .put("permission", permissionType.getSimpleName())
          .build());
    }

    LOG.atInfo()
        .setMessage("Policy Rules found in classpath (" + policyRules.size() + "):")
        .addKeyValue("ENABLED_POLICY_RULES", policyRulesLog)
        .log();
  }

}
