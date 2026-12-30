package io.student.rangiffler.network;

import java.util.ArrayList;
import java.util.List;

/** Attempts every route action and reports cleanup failures together. */
final class RouteCleanup {
    private final List<RuntimeException> failures = new ArrayList<>();

    void attempt(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException failure) {
            failures.add(failure);
        }
    }

    void finish() {
        if (!failures.isEmpty()) {
            RuntimeException first = failures.removeFirst();
            failures.forEach(first::addSuppressed);
            throw first;
        }
    }
}
