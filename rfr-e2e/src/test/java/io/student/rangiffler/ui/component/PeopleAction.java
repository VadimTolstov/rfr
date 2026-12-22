package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator.GetByRoleOptions;
import com.microsoft.playwright.options.AriaRole;

/** Maps friendship actions to accessible button names. */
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

  Locator button(Locator scope) {
    return scope.getByRole(AriaRole.BUTTON, new GetByRoleOptions().setName(label).setExact(true));
  }
}
