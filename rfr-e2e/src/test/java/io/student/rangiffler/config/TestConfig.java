package io.student.rangiffler.config;

import java.nio.file.Path;
import java.util.Locale;

public final class TestConfig {
  private TestConfig() {
  }

  public static String frontUrl() {
    return value("frontUrl", "http://localhost:3001");
  }

  public static String authUrl() {
    return value("authUrl", "http://localhost:9001");
  }

  public static String apiUrl() {
    return value("apiUrl", "http://localhost:8081");
  }

  public static String dbUrl(String schema) {
    return dbUrl() + "/" + schema + "?serverTimezone=UTC";
  }

  public static String dbUrl() {
    return value("dbUrl", "jdbc:mysql://localhost:3306");
  }

  public static boolean standCheck() {
    return Boolean.parseBoolean(value("standCheck", "false"));
  }

  public static long standTimeout() {
    return Long.parseLong(value("standTimeout", "180"));
  }

  public static String dbUser() {
    return value("dbUser", "root");
  }

  public static String dbPassword() {
    return value("dbPassword", "secret");
  }

  public static boolean environmentDb() {
    return Boolean.parseBoolean(value("environmentDb", "false"));
  }
  public static boolean migrationCheck() {
    return Boolean.parseBoolean(value("migrationCheck", "false"));
  }

  public static String authMigrations() {
    return value("authMigrations", "../rfr-auth/src/main/resources/db/migration/rangiffler-auth");
  }

  public static String apiMigrations() {
    return value("apiMigrations", "../rfr-api/src/main/resources/db/migration/rangiffler-api");
  }

  public static Path screenshotDir() {
    return Path.of(value("screenshotDir", "src/test/resources/screenshots"));
  }

  public static boolean updateScreenshots() {
    return Boolean.parseBoolean(value("updateScreenshots", "false"));
  }

  public static String browserTimezone() {
    return value("browserTimezone", "UTC");
  }

  public static String browser() {
    return value("browser", "chromium");
  }

  public static boolean headless() {
    return Boolean.parseBoolean(value("headless", "true"));
  }

  public static String testIdAttribute() {
    return value("testIdAttribute", "data-test-id");
  }

  public static String browserLocale() {
    return value("browserLocale", "en-US");
  }

  public static int screenWidth() {
    return Integer.parseInt(value("screenWidth", "1920"));
  }

  public static int screenHeight() {
    return Integer.parseInt(value("screenHeight", "1080"));
  }

  public static int actionTimeoutMs() {
    return Integer.parseInt(value("actionTimeoutMs", "5000"));
  }

  public static int navigationTimeoutMs() {
    return Integer.parseInt(value("navigationTimeoutMs", "30000"));
  }

  public static String commit() {
    return value("commit", "unavailable");
  }



    static String value(String key, String fallback) {
    String property = System.getProperty("rfr." + key);
    if (property != null && !property.isBlank()) {
      return property;
    }
    String variable = System.getenv("RFR_" + key.replaceAll("([A-Z])", "_$1").toUpperCase(Locale.ROOT));
    if (variable != null && !variable.isBlank()) {
      return variable;
    }
    return fallback;
  }
}
