package app.narvi.protego.spring.rules.impl;

import java.util.ArrayList;
import java.util.List;

import com.google.common.base.CharMatcher;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Singular;
import org.springframework.http.HttpMethod;
import org.springframework.util.AntPathMatcher;

import app.narvi.protego.permission.BasePermission;
import app.narvi.protego.spring.rules.impl.URLAccessPermission.UrlPermissionResource;


public class URLAccessPermission<T extends UrlPermissionResource> extends BasePermission<T, URLAction, Object> {

  private T urlPermissionResource;

  public URLAccessPermission(URLAction action, T urlPermissionResource) {
    super(urlPermissionResource, action);
    this.urlPermissionResource = urlPermissionResource;
  }

  public static URLAccessPermission of(UrlPermissionResource url) {
    return new URLAccessPermission(URLAction.ACCESS, url);
  }

  public UrlPermissionResource getUrlPermissionResource() {
    return urlPermissionResource;
  }

  @Getter
  @Builder
  public static class UrlPermissionResource {

    @NonNull
    private String url;
    @NonNull
    @Singular
    private List<String> methods = new ArrayList<>();

    public UrlPermissionResource(@NonNull String url, @NonNull List<String> methods) {
      this.url = url;
      this.methods = methods;
      if (methods.isEmpty()) {
        throw new RuntimeException("Allowed HTTP methods cannot be empty.");
      }
    }

    public HttpMethod getMethod() {
      return HttpMethod.valueOf(methods.get(0));
    }

    @Override
    public String toString() {
      return "UrlPermissionResource of: " +
          "url='" + url + '\'' +
          "and methods=" + methods +
          '}';
    }

    public boolean match(String urlToTest, HttpMethod methodToTest) {
      AntPathMatcher antPathMatcher = new AntPathMatcher();
      if (!antPathMatcher.match(
          CharMatcher.is('/').trimTrailingFrom(url),
          CharMatcher.is('/').trimTrailingFrom(urlToTest))) {
        return false;
      }
      for (String method : methods) {
        if (method.trim().equals("*")) {
          return true;
        }
        if (HttpMethod.valueOf(method).equals(methodToTest)) {
          return true;
        }
      }
      return false;
    }
  }
}
