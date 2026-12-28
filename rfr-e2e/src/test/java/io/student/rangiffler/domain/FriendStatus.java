package io.student.rangiffler.domain;

import java.util.Set;
import java.util.stream.Stream;

/** Defines the expected controls in a people row for each relationship status. */
public enum FriendStatus {
  NOT_FRIEND("Not a friend", Set.of(PeopleAction.ADD), false),
  FRIEND("Friend", Set.of(PeopleAction.REMOVE), false),
  INVITATION_SENT("Invitation sent", Set.of(PeopleAction.CANCEL), true),
  INVITATION_RECEIVED("Invitation received", Set.of(PeopleAction.ACCEPT, PeopleAction.DECLINE), false);

  private final String text;
  private final Set<PeopleAction> buttons;
  private final boolean waiting;

  FriendStatus(String text, Set<PeopleAction> buttons, boolean waiting) {
    this.text = text;
    this.buttons = buttons;
    this.waiting = waiting;
  }

  public Set<PeopleAction> buttons() {
    return buttons;
  }

  public Stream<String> labels() {
    return Stream.concat(waiting ? Stream.of("Waiting...") : Stream.empty(),
        buttons.stream().sorted().map(PeopleAction::label));
  }

  public boolean waiting() {
    return waiting;
  }

  @Override
  public String toString() {
    return text;
  }
}
