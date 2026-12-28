package io.student.rangiffler.visual;

/** Carries the three PNG images required by the Allure difference viewer. */
public record ScreenshotDiff(String name, byte[] expected, byte[] actual, byte[] diff) {
  public ScreenshotDiff {
    expected = expected.clone();
    actual = actual.clone();
    diff = diff.clone();
  }

  @Override
  public byte[] expected() {
    return expected.clone();
  }

  @Override
  public byte[] actual() {
    return actual.clone();
  }

  @Override
  public byte[] diff() {
    return diff.clone();
  }
}
