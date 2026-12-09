package io.student.rangiffler.session.fixture;

/** Owns the context backing a browser session for one test invocation. */
public interface SessionFixture<T> extends AutoCloseable {
  T session();
  void create();

  @Override
  void close();
}
