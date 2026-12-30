package io.student.rangiffler.jupiter.extension;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.impl.junit.BrowserExtension;
import io.qameta.allure.junitplatform.AllureJunitPlatform;
import io.student.rangiffler.data.TearDown;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.session.GuestSession;
import io.student.rangiffler.session.UserSession;
import io.student.rangiffler.session.fixture.AllureSessionFixture;
import io.student.rangiffler.session.fixture.GuestSessionFixture;
import io.student.rangiffler.session.fixture.SessionFixture;
import io.student.rangiffler.session.fixture.UserSessionFixture;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Parameter;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

/** Prepares additional browser sessions after Jupiter's user fixtures are ready. */
public final class SessionExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback, ParameterResolver {
  private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(SessionExtension.class);

  @Override
  public void beforeTestExecution(ExtensionContext context) {
    Parameter[] parameters = context.getRequiredTestMethod().getParameters();
    List<Integer> indexes = sessionIndexes(parameters);
    if (indexes.isEmpty()) {
      return;
    }
    for (int index : indexes) {
      validate(context, parameters[index], index);
    }
    Class<?> owner = outerClass(context.getRequiredTestClass());
    if (!owner.isAnnotationPresent(UiTest.class)) {
      throw new ParameterResolutionException("@Session requires @UiTest on " + owner.getName());
    }
    Browser browser = BrowserExtension.getOrCreateBrowser(context);
    for (int index : indexes) {
      prepare(context, browser, parameters[index], index);
    }
  }

  @Override
  public void afterTestExecution(ExtensionContext context) {
    new TearDown().withEach(
        sessionIndexes(context.getRequiredTestMethod().getParameters()),
        index -> stopTrace(context, index)
    ).close();
  }

  @Override
  public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
    Class<?> type = parameter.getParameter().getType();
    return parameter.isAnnotated(Session.class)
        && (type == GuestSession.class || type == UserSession.class)
        && context.getTestMethod().filter(parameter.getDeclaringExecutable()::equals).isPresent();
  }

  @Override
  public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
    SessionFixture<?> fixture = context.getStore(NAMESPACE).get(parameter.getIndex(), SessionFixture.class);
    if (fixture == null) {
      throw new ParameterResolutionException("Session fixture was not created for parameter " + parameter.getIndex()
          + " of " + context.getRequiredTestMethod().toGenericString());
    }
    return fixture.session();
  }

  private void validate(ExtensionContext context, Parameter parameter, int index) {
    Class<?> type = parameter.getType();
    boolean user = parameter.isAnnotationPresent(User.class);
    if ((type == GuestSession.class && !user) || (type == UserSession.class && user)) {
      return;
    }
    throw new ParameterResolutionException("@Session parameter " + index + " of "
        + context.getRequiredTestMethod().toGenericString() + " must be GuestSession without @User or UserSession with @User");
  }

  private void prepare(ExtensionContext context, Browser browser, Parameter parameter, int index) {
    Optional<TestUser> user = parameter.isAnnotationPresent(User.class)
        ? Optional.of(UserExtension.user(context, index)) : Optional.empty();
    BrowserContext session = browser.newContext(new BrowserOptions().getOptions().contextOptions);
    Optional<GqlStubs> stubs = parameter.getAnnotation(Session.class).useStubs()
        ? Optional.of(new GqlStubs(session)) : Optional.empty();
    SessionFixture<?> origin = user.<SessionFixture<?>>map(account -> new UserSessionFixture(session, account, stubs))
        .orElseGet(() -> new GuestSessionFixture(session, stubs));
    SessionFixture<?> fixture = new AllureSessionFixture<>(
        origin, user.map(TestUser::username).orElse("guest"), AllureJunitPlatform.scopeKey(context.getUniqueId())
    );
    ExtensionContext.Store store = context.getStore(NAMESPACE);
    store.put(index, fixture);
    // Store closes resources in reverse order, so routes are removed while the context is open.
    stubs.ifPresent(value -> store.put("stubs-" + index, value));
    ThemeExtension.mode(context).ifPresent(mode -> mode.apply(session));
    BrowserTimeoutExtension.apply(session);
    Tracing tracing = session.tracing();
    BrowserTraceExtension.start(tracing);
    store.put(traceKey(index), tracing);
    fixture.create();
  }

  private void stopTrace(ExtensionContext context, int index) {
    Tracing tracing = context.getStore(NAMESPACE).remove(traceKey(index), Tracing.class);
    if (tracing != null) {
      try {
        BrowserTraceExtension.stop(tracing, "Playwright trace (session " + index + ")", context);
      } catch (IOException exception) {
        throw new UncheckedIOException("Could not save Playwright trace for session " + index, exception);
      }
    }
  }

  private String traceKey(int index) {
    return "trace-" + index;
  }

  private List<Integer> sessionIndexes(Parameter[] parameters) {
    return IntStream.range(0, parameters.length)
        .filter(index -> parameters[index].isAnnotationPresent(Session.class))
        .boxed()
        .toList();
  }

  private Class<?> outerClass(Class<?> owner) {
    // Playwright's JUnit integration looks for its annotation on the outermost class.
    while (owner.getDeclaringClass() != null) {
      owner = owner.getDeclaringClass();
    }
    return owner;
  }
}
