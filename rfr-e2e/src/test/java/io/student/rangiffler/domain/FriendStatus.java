package io.student.rangiffler.domain;

import java.util.Set;

/** Defines the expected controls in a people row for each relationship status. */
public enum FriendStatus {
  NOT_FRIEND(Set.of(PeopleAction.ADD), false),
  FRIEND(Set.of(PeopleAction.REMOVE), false),
  INVITATION_SENT(Set.of(PeopleAction.CANCEL), true),
  INVITATION_RECEIVED(Set.of(PeopleAction.ACCEPT, PeopleAction.DECLINE), false);

  private final Set<PeopleAction> buttons;
  private final boolean waiting;

  FriendStatus(Set<PeopleAction> buttons, boolean waiting) {
    this.buttons = buttons;
    this.waiting = waiting;
  }

  public Set<PeopleAction> buttons() {
    return buttons;
  }

  public boolean waiting() {
    return waiting;
  }
}
