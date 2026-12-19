package io.student.rangiffler.network;

import com.microsoft.playwright.BrowserContext;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import java.util.ArrayList;
import java.util.List;

public final class GqlStubs implements AutoCloseable {
    private final BrowserContext context;
    private final List<GqlOperation> operations;

    public GqlStubs(BrowserContext context) {
        this(context, new ArrayList<>());
    }

    GqlStubs(BrowserContext context, List<GqlOperation> operations) {
        this.context = context;
        this.operations = operations;
    }

    public GqlStubs add(GqlOperation operation) {
        operations.add(operation);
        context.route(graphql(), operation);
        return this;
    }

    public HeldOperation hold(GqlOperationName operation) {
        return hold(operation.toString());
    }

    @Step("Удерживать GraphQL-операцию {operation}")
    public HeldOperation hold(String operation) {
        HeldOperation held = new HeldOperation(operation);
        add(held);
        return held;
    }

    public GqlStubs shouldReturnBody(GqlFixture fixture) {
        return shouldReturnBody(fixture.operation().toString(), fixture.resource());
    }

    @Step("Ответить на GraphQL-операцию {operation} телом из {resource}")
    public GqlStubs shouldReturnBody(String operation, String resource) {
        return add(new StubbedOperation(operation, resource));
    }

    public GqlStubs shouldPatchBody(GqlOperationName operation, String path, Object value) {
        return shouldPatchBody(operation.toString(), path, value);
    }

    @Step("Подменить в ответе GraphQL-операции {operation} значение {path} на {value}")
    public GqlStubs shouldPatchBody(String operation, String path, Object value) {
        return add(new PatchedOperation(operation, path, value));
    }

    public GqlStubs error(GqlOperationName operation, GqlErrorType type, String text) {
        return error(operation.toString(), type, text);
    }

    @Step("Ответить на GraphQL-операцию {operation} ошибкой {type}: {text}")
    public GqlStubs error(String operation, GqlErrorType type, String text) {
        return add(new StubbedOperation(operation, () -> type.response(text)));
    }

    @Override
    public void close() {
        RouteCleanup cleanup = new RouteCleanup();
        for (GqlOperation operation : operations.reversed()) {
            cleanup.attempt(operation::close);
            cleanup.attempt(() -> context.unroute(graphql(), operation));
        }
        operations.clear();
        cleanup.finish();
    }

    private static String graphql() {
        return TestConfig.apiUrl() + "/graphql";
    }
}
