package io.student.rangiffler.network;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import io.qameta.allure.Step;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class HeldOperation implements GqlOperation {
    private final String operation;
    private final List<Route> held;
    private final AtomicBoolean released;

    public HeldOperation(String operation) {
        this(operation, new ArrayList<>(), new AtomicBoolean());
    }

    HeldOperation(String operation, List<Route> held, AtomicBoolean released) {
        this.operation = operation;
        this.held = held;
        this.released = released;
    }

    @Override
    public void accept(Route route) {
        if (released.get() || !new GqlRequest(route.request()).matches(operation)) {
            route.fallback();
        } else {
            held.add(route);
        }
    }

    @Step("Дождаться перехвата GraphQL-операции {this.operation}")
    public void await(Page page) {
        page.waitForCondition(() -> !held.isEmpty());
    }

    @Step("Отпустить удержанную GraphQL-операцию {this.operation}")
    public void release() {
        released.set(true);
        while (!held.isEmpty()) {
            held.getFirst().fallback();
            held.removeFirst();
        }
    }

    @Override
    public void close() {
        released.set(true);
        RouteCleanup cleanup = new RouteCleanup();
        held.forEach(route -> cleanup.attempt(route::abort));
        held.clear();
        cleanup.finish();
    }
}
