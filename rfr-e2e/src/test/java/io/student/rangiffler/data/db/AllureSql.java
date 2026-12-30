package io.student.rangiffler.data.db;

import com.p6spy.engine.common.StatementInformation;
import com.p6spy.engine.event.SimpleJdbcEventListener;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.StepResult;
import io.qameta.allure.util.ResultsUtils;
import java.sql.SQLException;
import java.util.Locale;

/** Reports JDBC statements under the active Allure test or fixture. */
public final class AllureSql extends SimpleJdbcEventListener {
  private final AllureLifecycle lifecycle;

  public AllureSql(AllureLifecycle lifecycle) {
    this.lifecycle = lifecycle;
  }

  @Override
  public void onAfterAnyExecute(StatementInformation statement, long elapsed, SQLException failure) {
    lifecycle.getCurrentExecutableKey().ifPresent(key -> {
      String query = statement.getSql().toLowerCase(Locale.ROOT).contains("password")
          ? statement.getSql() : statement.getSqlWithValues();
      StepResult step = new StepResult().setName("SQL: " + query).setStatus(Status.PASSED);
      if (failure != null) {
        step.setStatus(Status.FAILED);
        ResultsUtils.getStatusDetails(failure).ifPresent(step::setStatusDetails);
      }
      lifecycle.logStep(key, step);
    });
  }
}
