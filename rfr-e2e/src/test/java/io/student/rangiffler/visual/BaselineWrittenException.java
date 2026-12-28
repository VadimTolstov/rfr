package io.student.rangiffler.visual;

import org.opentest4j.TestAbortedException;

/** Marks a newly recorded reference image as pending review. */
public final class BaselineWrittenException extends TestAbortedException {
  public BaselineWrittenException(String message) {
    super(message);
  }
}
