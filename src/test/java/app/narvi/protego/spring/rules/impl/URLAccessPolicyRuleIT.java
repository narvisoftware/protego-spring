package app.narvi.protego.spring.rules.impl;

import static org.junit.jupiter.api.Assertions.*;

import static app.narvi.TestApplication.CURRENT_SUBJECT;

import javax.swing.text.html.FormSubmitEvent.MethodType;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;

import app.narvi.IntegrationTests;
import app.narvi.TestExecutionSteps.Scenario;
import app.narvi.User;
import app.narvi.protego.PolicyEvaluator;
import app.narvi.protego.audit.LoggingAuditProvider;
import app.narvi.protego.permission.CrudAction;
import app.narvi.protego.spring.rules.ScanningPolicyRuleProvider;
import app.narvi.protego.spring.rules.impl.URLAccessPermission.UrlPermissionResource;
import app.narvi.protego.spring.rules.impl.user.UserAccessPermission;

class URLAccessPolicyRuleIT extends IntegrationTests {

  @Autowired
  ScanningPolicyRuleProvider scanningPolicyRuleProvider;


  @BeforeEach
  public void beforeTest() {
    PolicyEvaluator.builder()
        .policyRulesProvider(scanningPolicyRuleProvider)
        .auditProvider(new LoggingAuditProvider())
        .build();
  }

  @Scenario("1. Valid url test")
  public void validUrlTest() {
    PolicyEvaluator.evaluatePermission(URLAccessPermission.of(
        UrlPermissionResource.builder()
            .url("/resources")
            .method(MethodType.POST.name())
            .build()));
  }

  @Scenario("2. User Access test")
  public void validUserTest() {
    User user = new User();
    user.setUserName("test user name");
    ScopedValue.where(CURRENT_SUBJECT, user).run(() -> {
      PolicyEvaluator.evaluatePermission(new UserAccessPermission(user, CrudAction.READ));
    });
  }



  }