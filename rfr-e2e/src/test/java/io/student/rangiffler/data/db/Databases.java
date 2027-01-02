package io.student.rangiffler.data.db;

import com.p6spy.engine.event.CompoundJdbcEventListener;
import com.p6spy.engine.event.DefaultEventListener;
import com.p6spy.engine.spy.P6DataSource;
import com.zaxxer.hikari.HikariDataSource;
import io.qameta.allure.Allure;
import io.student.rangiffler.config.TestConfig;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

public enum Databases {
  AUTH("rangiffler-auth"),
  API("rangiffler-api");

  private final String schema;
  private volatile HikariDataSource pool;
  private volatile DataSource dataSource;
  private volatile DataSourceTransactionManager transactionManager;

  Databases(String schema) {
    this.schema = schema;
  }

  public synchronized DataSource getDataSource() {
    return dataSource;
  }

  public synchronized PlatformTransactionManager getTransactionManager() {
    return transactionManager;
  }

  public String schema() {
    return schema;
  }

  public synchronized DataSource dataSource() {
    if (dataSource == null) {
      HikariDataSource source = new HikariDataSource();
      source.setJdbcUrl(TestConfig.dbUrl(schema));
      source.setUsername(TestConfig.dbUser());
      source.setPassword(TestConfig.dbPassword());
      source.setMaximumPoolSize(4);
      source.setPoolName("rfr-e2e-" + schema);
      P6DataSource proxy = new P6DataSource(source);
      proxy.setJdbcEventListenerFactory(() -> new CompoundJdbcEventListener(
          List.of(DefaultEventListener.INSTANCE, new AllureSql(Allure.getLifecycle()))
      ));
      pool = source;
      dataSource = proxy;
    }
    return dataSource;
  }

  public synchronized PlatformTransactionManager transactionManager() {
    if (transactionManager == null) {
      transactionManager = new DataSourceTransactionManager(dataSource());
    }
    return transactionManager;
  }

  public synchronized void close() {
    if (pool != null) {
      try {
        pool.close();
      } finally {
        pool = null;
        dataSource = null;
        transactionManager = null;
      }
    }
  }
}
