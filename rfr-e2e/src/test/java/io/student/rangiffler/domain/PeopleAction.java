package io.student.rangiffler.domain;

/** Defines the accessible names of buttons for friendship actions. */
public enum PeopleAction {
  ADD("Add"),
  REMOVE("Remove"),
  ACCEPT("Accept"),
  DECLINE("Decline"),
  CANCEL("Cancel");

  private final String label;

  PeopleAction(String label) {
    this.label = label;
  }

  public String label() {
    return label;
  }

  @Override
  public String toString() {
    return label;
  }
}
