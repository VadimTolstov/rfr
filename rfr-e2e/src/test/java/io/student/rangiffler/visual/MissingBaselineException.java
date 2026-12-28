package io.student.rangiffler.visual;

import org.opentest4j.TestAbortedException;

/** Signals that a reference image is unavailable for comparison. */
public final class MissingBaselineException extends TestAbortedException {
  public MissingBaselineException(String message) {
    super(message);
  }
}
