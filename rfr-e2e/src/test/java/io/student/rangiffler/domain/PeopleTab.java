package io.student.rangiffler.domain;

/** Defines the accessible labels of the People tabs. */
public enum PeopleTab {
  FRIENDS("Friends"),
  ALL_PEOPLE("All People"),
  OUTCOME_INVITATIONS("Outcome invitations"),
  INCOME_INVITATIONS("Income invitations");

  private final String label;

  PeopleTab(String label) {
    this.label = label;
  }

  @Override
  public String toString() {
    return label;
  }
}
