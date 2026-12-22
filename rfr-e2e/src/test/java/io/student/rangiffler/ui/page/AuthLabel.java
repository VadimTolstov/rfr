package io.student.rangiffler.ui.page;

/** Shares accessible labels between authentication pages. */
enum AuthLabel {
  LOGIN("Login"),
  SIGN_IN("Sign in"),
  SIGN_UP("Sign up");

  private final String label;

  AuthLabel(String label) {
    this.label = label;
  }

  String text() {
    return label;
  }
}
