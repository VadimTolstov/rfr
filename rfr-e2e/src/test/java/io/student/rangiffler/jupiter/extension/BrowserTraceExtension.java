package io.student.rangiffler.jupiter.extension;

import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.impl.junit.BrowserContextExtension;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/** Publishes a trace of the UI test lifecycle to Allure when an exception is recorded. */
public final class BrowserTraceExtension implements BeforeEachCallback, AfterTestExecutionCallback, AfterEachCallback {
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(BrowserTraceExtension.class);
    private static final String ATTACHMENT = "Playwright trace";

    @Override
    public void beforeEach(ExtensionContext context) {
        Tracing tracing = BrowserContextExtension.getOrCreateBrowserContext(context).tracing();
        start(tracing);
        context.getStore(NAMESPACE).put(Tracing.class, tracing);
    }

    @Override
    public void afterTestExecution(ExtensionContext context) throws IOException {
        if (context.getExecutionException().isPresent()) {
            stopStoredTrace(context);
        }
    }

    @Override
    public void afterEach(ExtensionContext context) throws IOException {
        stopStoredTrace(context);
    }

    static void start(Tracing tracing) {
        tracing.start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true).setSources(true));
    }

    static void stop(Tracing tracing, String attachment, ExtensionContext context) throws IOException {
        Optional<Throwable> failure = context.getExecutionException();
        if (failure.isEmpty() || Allure.getLifecycle().getCurrentRootKey().isEmpty()) {
            tracing.stop();
            return;
        }
        try {
            saveTrace(tracing, attachment);
        } catch (IOException | RuntimeException exception) {
            failure.orElseThrow().addSuppressed(exception);
        }
    }

    private void stopStoredTrace(ExtensionContext context) throws IOException {
        Tracing tracing = context.getStore(NAMESPACE).remove(Tracing.class, Tracing.class);
        if (tracing != null) {
            stop(tracing, ATTACHMENT, context);
        }
    }

    private static void saveTrace(Tracing tracing, String attachment) throws IOException {
        Path file = Files.createTempFile("playwright-trace-", ".zip");
        try {
            tracing.stop(new Tracing.StopOptions().setPath(file));
            try (InputStream input = Files.newInputStream(file)) {
                Allure.attachment(attachment, "application/zip", input, AttachmentOptions.withFileExtension("zip"));
            }
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
