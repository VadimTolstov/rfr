package io.student.rangiffler.report;

import io.qameta.allure.listener.ContainerLifecycleListener;
import io.qameta.allure.listener.TestLifecycleListener;
import io.qameta.allure.model.ExecutableItem;
import io.qameta.allure.model.FixtureResult;
import io.qameta.allure.model.Parameter;
import io.qameta.allure.model.TestResult;
import io.qameta.allure.model.TestResultContainer;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/** Removes hidden and masked parameter values before Allure serializes a result. */
public final class SecretRedaction implements TestLifecycleListener, ContainerLifecycleListener {
  private static final String MASK = "******";

  @Override
  public void beforeTestWrite(TestResult result) {
    List<String> secrets = secrets(Stream.of(result));
    Optional.ofNullable(result.getName()).ifPresent(name -> result.setName(masked(name, secrets)));
    redact(result, secrets);
  }

  @Override
  public void beforeContainerWrite(TestResultContainer container) {
    List<FixtureResult> fixtures = Stream.concat(container.getBefores().stream(), container.getAfters().stream()).toList();
    List<String> secrets = secrets(fixtures.stream());
    fixtures.forEach(fixture -> {
      Optional.ofNullable(fixture.getName()).ifPresent(name -> fixture.setName(masked(name, secrets)));
      redact(fixture, secrets);
    });
  }

  List<Parameter> hiddenParameters(FixtureResult fixture) {
    return secrets(Stream.of(fixture)).stream()
        .map(secret -> new Parameter().setName("fixtureSecret").setValue(secret)
            .setMode(Parameter.Mode.HIDDEN).setExcluded(true))
        .toList();
  }

  private List<String> secrets(Stream<? extends ExecutableItem> roots) {
    return roots.flatMap(this::parameters)
        .filter(parameter -> parameter.getMode() == Parameter.Mode.HIDDEN || parameter.getMode() == Parameter.Mode.MASKED)
        .map(Parameter::getValue)
        .filter(Objects::nonNull)
        .filter(value -> !value.isEmpty())
        .distinct()
        .sorted(Comparator.comparingInt(String::length).reversed())
        .toList();
  }

  private Stream<Parameter> parameters(ExecutableItem item) {
    return Stream.concat(item.getParameters().stream(), item.getSteps().stream().flatMap(this::parameters));
  }

  private void redact(ExecutableItem item, List<String> secrets) {
    if (secrets.isEmpty()) {
      return;
    }
    item.getParameters().forEach(parameter -> Optional.ofNullable(parameter.getValue())
        .ifPresent(value -> parameter.setValue(masked(value, secrets))));
    Optional.ofNullable(item.getStatusDetails()).ifPresent(details -> {
      Optional.ofNullable(details.getMessage()).ifPresent(message -> details.setMessage(masked(message, secrets)));
      Optional.ofNullable(details.getTrace()).ifPresent(trace -> details.setTrace(masked(trace, secrets)));
      Optional.ofNullable(details.getActual()).ifPresent(actual -> details.setActual(masked(actual, secrets)));
      Optional.ofNullable(details.getExpected()).ifPresent(expected -> details.setExpected(masked(expected, secrets)));
    });
    item.getSteps().forEach(step -> {
      Optional.ofNullable(step.getName()).ifPresent(name -> step.setName(masked(name, secrets)));
      redact(step, secrets);
    });
  }

  private String masked(String text, List<String> secrets) {
    return secrets.stream().reduce(text, (result, secret) -> result.replace(secret, MASK));
  }
}
