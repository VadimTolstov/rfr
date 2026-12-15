package io.student.rangiffler.jupiter.extension;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.impl.junit.BrowserContextExtension;
import io.student.rangiffler.network.GqlStubs;
import java.util.Arrays;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

/** Validates primary browser parameters and supplies stubs for the primary context. */
public final class GqlStubsExtension implements BeforeEachCallback, ParameterResolver {
    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(GqlStubsExtension.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        validate(context, Page.class, "@Session");
        validate(context, GqlStubs.class, "@Session(useStubs = true)");
    }

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == GqlStubs.class
                && context.getTestMethod().filter(parameter.getDeclaringExecutable()::equals).isPresent();
    }

    @Override
    public GqlStubs resolveParameter(ParameterContext parameter, ExtensionContext context) {
        GqlStubs stubs = new GqlStubs(BrowserContextExtension.getOrCreateBrowserContext(context));
        context.getStore(NAMESPACE).put(key(parameter.getIndex()), stubs);
        return stubs;
    }

    private void validate(ExtensionContext context, Class<?> type, String annotation) {
        var method = context.getRequiredTestMethod();
        if (Arrays.stream(method.getParameterTypes()).filter(type::equals).count() > 1) {
            throw new ParameterResolutionException(
                "Test " + method + " allows only one " + type.getSimpleName()
                    + " parameter for the main browser context, use " + annotation + " for additional contexts"
            );
        }
    }

    private static String key(int index) {
        return "stubs-" + index;
    }
}
