package io.student.rangiffler.jupiter.extension;

import io.qameta.allure.junitplatform.AllureJunitPlatform;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.data.fixture.AllureUserFixture;
import io.student.rangiffler.data.fixture.UserFixture;
import io.student.rangiffler.data.fixture.UserRequest;
import io.student.rangiffler.jupiter.annotation.User;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

/** Prepares annotated users and resolves the TestUser parameters owned by Jupiter. */
public final class UserExtension implements BeforeEachCallback, ParameterResolver {
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(UserExtension.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        if (context.getTestMethod().isEmpty()) {
            return;
        }
        var parameters = context.getRequiredTestMethod().getParameters();
        for (int index = 0; index < parameters.length; index++) {
            if (parameters[index].isAnnotationPresent(User.class)) {
                prepare(context, index, parameters[index].getAnnotation(User.class));
            }
        }
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return UserParameters.supported(parameterContext.getParameter(), User.class)
                && extensionContext.getTestMethod().filter(parameterContext.getDeclaringExecutable()::equals).isPresent();
    }

    @Override
    public TestUser resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return user(extensionContext, parameterContext.getIndex());
    }

    public static TestUser user(ExtensionContext context, int index) {
        UserFixture fixture = context.getStore(NAMESPACE).get(storeKey(context, index), UserFixture.class);
        if (fixture == null) {
            throw new ParameterResolutionException("User fixture was not created for parameter " + index + " of "
                    + context.getTestMethod().map(Method::toGenericString).orElseGet(context::getDisplayName));
        }
        return fixture.user();
    }

    private void prepare(ExtensionContext context, int index, User annotation) {
        ExtensionContext.Store store = context.getStore(NAMESPACE);
        String key = storeKey(context, index);
        if (store.get(key) == null) {
            UserFixture fixture = new AllureUserFixture(
                new UserRequest(annotation).fixture(),
                AllureJunitPlatform.scopeKey(context.getUniqueId())
            );
            store.put(key, fixture);
            fixture.create();
        }
    }

    private static String storeKey(ExtensionContext context, int index) {
        return context.getUniqueId() + ":" + index;
    }
}
