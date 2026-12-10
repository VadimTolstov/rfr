package io.student.rangiffler.domain;

/** Defines the accessible labels and feedback text used by the profile form. */
public enum Notification {
  FIRST_NAME("First Name"),
  SURNAME("Surname"),
  LOCATION("Location"),
  UPDATE_AVATAR("Update avatar"),
  SAVE("Save"),
  RESET("Reset"),
  PROFILE_SAVED("Your profile is successfully updated");

  private final String text;

  Notification(String text) {
    this.text = text;
  }

  public String text() {
    return text;
  }
}
