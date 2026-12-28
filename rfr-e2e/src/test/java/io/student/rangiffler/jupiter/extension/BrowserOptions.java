package io.student.rangiffler.jupiter.extension;

import com.microsoft.playwright.Browser.NewContextOptions;
import com.microsoft.playwright.junit.Options;
import com.microsoft.playwright.junit.OptionsFactory;
import com.microsoft.playwright.options.ColorScheme;
import com.microsoft.playwright.options.ReducedMotion;
import io.student.rangiffler.config.TestConfig;

/** Defines consistent Playwright browser settings for UI tests. */
public final class BrowserOptions implements OptionsFactory {
    @Override
    public Options getOptions() {
        return new Options()
                .setBrowserName(TestConfig.browser())
                .setHeadless(TestConfig.headless())
                .setTestIdAttribute(TestConfig.testIdAttribute())
                .setContextOptions(contextOptions());
    }

    private NewContextOptions contextOptions() {
        int width = TestConfig.screenWidth();
        int height = TestConfig.screenHeight();
        return new NewContextOptions()
                .setLocale(TestConfig.browserLocale())
                .setTimezoneId(TestConfig.browserTimezone())
                .setDeviceScaleFactor(1)
                .setColorScheme(ColorScheme.LIGHT)
                .setReducedMotion(ReducedMotion.REDUCE)
                .setViewportSize(width, height)
                .setScreenSize(width, height);
    }
}
