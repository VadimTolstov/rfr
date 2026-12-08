package io.student.rangiffler.jupiter.extension;

import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.impl.junit.BrowserContextExtension;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Publishes a trace of the UI test lifecycle to Allure when an exception is recorded. */
public final class BrowserTraceExtension implements BeforeEachCallback, AfterEachCallback {
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(BrowserTraceExtension.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        Tracing tracing = BrowserContextExtension.getOrCreateBrowserContext(context).tracing();
        tracing.start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true).setSources(true));
        context.getStore(NAMESPACE).put(Tracing.class, tracing);
    }

    @Override
    public void afterEach(ExtensionContext context) throws IOException {
        Tracing tracing = context.getStore(NAMESPACE).remove(Tracing.class, Tracing.class);
        if (tracing == null) {
            return;
        }
        if (context.getExecutionException().isEmpty()) {
            tracing.stop();
        } else {
            saveTracing(tracing);
        }
    }

    private void saveTracing(Tracing tracing) throws IOException {
        Path file = File.createTempFile("playwright-trace-", ".zip").toPath();
        try {
            tracing.stop(new Tracing.StopOptions().setPath(file));
            try (InputStream inputStream = Files.newInputStream(file)) {
                Allure.attachment("Playwright trace", "application/zip", inputStream, AttachmentOptions.withFileExtension("zip"));
            }
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
