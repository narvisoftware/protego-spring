package app.narvi.protego.spring.auditlog;

import java.util.Map;

public interface JsonSerializable {

  Map<String, String> toJsonString();

}
