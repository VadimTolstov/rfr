package io.student.rangiffler.network;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.Option;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Route;
import io.student.rangiffler.config.TestConfig;
import java.util.List;

/** Replaces matching values in the upstream response to a GraphQL operation. */
public final class PatchedOperation implements GqlOperation {
    private final String operation;
    private final String path;
    private final Object value;

    public PatchedOperation(String operation, String path, Object value) {
        this.operation = operation;
        this.path = path;
        this.value = value;
    }

    @Override
    public void accept(Route route) {
        boolean fulfilled = false;
        try {
            if (!new GqlRequest(route.request()).matches(operation)) {
                route.fallback();
                return;
            }
            APIResponse response = route.fetch(new Route.FetchOptions().setTimeout(TestConfig.actionTimeoutMs()));
            try (Cleanup cleanup = response::dispose) {
                route.fulfill(new Route.FulfillOptions().setResponse(response).setBody(patched(response.text())));
                fulfilled = true;
            }
        } catch (RuntimeException | Error failure) {
            if (!fulfilled) {
                try {
                    route.abort();
                } catch (RuntimeException | Error cancellation) {
                    failure.addSuppressed(cancellation);
                }
            }
            throw new IllegalStateException("Failed to patch " + operation + " at JSON path " + path, failure);
        }
    }

    private String patched(String body) {
        List<String> found = JsonPath.using(Configuration.defaultConfiguration()
            .addOptions(Option.AS_PATH_LIST, Option.SUPPRESS_EXCEPTIONS))
            .parse(body)
            .read(path);
        if (found.isEmpty()) {
            throw new IllegalStateException("No values matched the JSON path");
        }
        return JsonPath.parse(body).set(path, value).jsonString();
    }

    /** Adapts APIResponse.dispose to try-with-resources without masking the patch failure. */
    private interface Cleanup extends AutoCloseable {
        @Override
        void close();
    }
}
