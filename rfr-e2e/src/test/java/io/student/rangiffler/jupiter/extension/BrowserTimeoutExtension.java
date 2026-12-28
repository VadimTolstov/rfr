package io.student.rangiffler.jupiter.extension;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.impl.junit.BrowserContextExtension;
import io.student.rangiffler.config.TestConfig;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Applies separate action and navigation timeouts to the current Playwright context. */
public final class BrowserTimeoutExtension implements BeforeEachCallback {
    @Override
    public void beforeEach(ExtensionContext context) {
        apply(BrowserContextExtension.getOrCreateBrowserContext(context));
    }

    static void apply(BrowserContext context) {
        context.setDefaultTimeout(TestConfig.actionTimeoutMs());
        context.setDefaultNavigationTimeout(TestConfig.navigationTimeoutMs());
    }
}
