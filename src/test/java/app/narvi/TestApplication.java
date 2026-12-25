package app.narvi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "app.narvi")
public class TestApplication {

  public static final ScopedValue<User> CURRENT_SUBJECT = ScopedValue.newInstance();

  static void main(String[] args) {
    System.setProperty("aws.java.v1.disableDeprecationAnnouncement", "true");
    SpringApplication.run(TestApplication.class, args);
  }

}
