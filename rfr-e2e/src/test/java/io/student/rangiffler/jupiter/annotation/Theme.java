package io.student.rangiffler.jupiter.annotation;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.ColorScheme;
import io.student.rangiffler.jupiter.extension.ThemeExtension;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.function.Consumer;
import org.junit.jupiter.api.extension.ExtendWith;

/** Selects the application and browser theme for all contexts of a UI test. */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@ExtendWith(ThemeExtension.class)
public @interface Theme {
  Mode value();

  /** Pairs the MUI storage value with its browser color scheme. */
  enum Mode {
    LIGHT("light", ColorScheme.LIGHT),
    DARK("dark", ColorScheme.DARK);

    private final String name;
    private final ColorScheme scheme;

    Mode(String name, ColorScheme scheme) {
      this.name = name;
      this.scheme = scheme;
    }

    public ColorScheme scheme() {
      return scheme;
    }

    public String script() {
      return "window.localStorage.setItem('mui-mode', '" + name + "');";
    }

    public void apply(BrowserContext context) {
      context.addInitScript(script());
      Consumer<Page> emulation = page ->
        page.emulateMedia(new Page.EmulateMediaOptions().setColorScheme(scheme()));
      context.pages().forEach(emulation);
      context.onPage(emulation);
    }

    @Override
    public String toString() {
      return name;
    }
  }
}
