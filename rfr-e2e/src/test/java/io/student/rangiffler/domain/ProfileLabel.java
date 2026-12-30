package io.student.rangiffler.domain;

/** Defines the accessible labels used by the profile form. */
public enum ProfileLabel {
  FIRST_NAME("First Name"),
  SURNAME("Surname"),
  LOCATION("Location"),
  UPDATE_AVATAR("Update avatar"),
  SAVE("Save"),
  RESET("Reset");

  private final String text;

  ProfileLabel(String text) {
    this.text = text;
  }

  @Override
  public String toString() {
    return text;
  }
}
