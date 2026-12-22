package io.student.rangiffler.network;

import com.microsoft.playwright.Route;
import java.util.function.Consumer;

@FunctionalInterface
public interface GqlOperation extends Consumer<Route>, AutoCloseable {
    @Override
    default void close() {
        // Stateless routes have no pending requests.
    }
}
