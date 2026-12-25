package app.narvi.protego.spring.rules.impl;

import static org.hamcrest.CoreMatchers.is;

import java.util.List;

import lombok.Builder;
import lombok.Singular;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import app.narvi.protego.spring.rules.hamcrest.HamcrestPolicyRule;
import app.narvi.protego.spring.rules.impl.URLAccessPermission.UrlPermissionResource;


@Component
@Scope(value = ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class URLAccessPolicyRule extends HamcrestPolicyRule<URLAccessPermission> {

  AllowedUrls allowedUrls = AllowedUrls.builder()
      .urlPermissionResource(UrlPermissionResource.builder()
          .url("/api/logout")
          .method(HttpMethod.POST.name())
          .build())
      .urlPermissionResource(UrlPermissionResource.builder()
          .url("/api/login")
          .method(HttpMethod.POST.name())
          .build())
      .urlPermissionResource(UrlPermissionResource.builder()
          .url("/api/login/applicationUsers/current/*")
          .method(HttpMethod.PUT.name())
          .build())
      .urlPermissionResource(UrlPermissionResource
          .builder().url("/{notApi:(?!^api$).*}/**")
          .method("*")
          .build())
      .urlPermissionResource(UrlPermissionResource
          .builder().url("/")
          .method("*")
          .build())
      .urlPermissionResource(UrlPermissionResource
          .builder().url("/actuator/health")
          .method("*")
          .build())
      .build();


  public URLAccessPolicyRule(URLAccessPermission permission) {
    super(permission);
  }

  @Override
  public void vote() {
    String actualURL = permission.getUrlPermissionResource().getUrl();
    boolean matchedAnyUnprotected = allowedUrls.matchAny(actualURL, permission.getUrlPermissionResource().getMethod());

    permitIf(matchedAnyUnprotected, is(true), "URL: " + actualURL + " is in the list of unprotected URLs");

  }

  @Builder
  public static class AllowedUrls {

    @Singular
    private List<UrlPermissionResource> urlPermissionResources;

    private UrlPermissionResource matchedResource;

    public AllowedUrls(List<UrlPermissionResource> urlPermissionResources, UrlPermissionResource matchedResource) {
      this.urlPermissionResources = urlPermissionResources;
      this.matchedResource = matchedResource;
    }

    public boolean matchAny(String urlToTest, HttpMethod methodToTest) {
      for (UrlPermissionResource urlPermissionResource : urlPermissionResources) {
        if (urlPermissionResource.match(urlToTest, methodToTest)) {
          matchedResource = urlPermissionResource;
          return true;
        }
      }
      return false;
    }

    public UrlPermissionResource getMatchedResource() {
      return matchedResource;
    }

  }

}
