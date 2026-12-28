# Область поиска дочернего компонента

## Пример: `PeopleTable` → `PeopleRow`

`PeopleTable` уже хранит `Page`, поэтому сам находит строку среди строк таблицы по точному имени пользователя и передаёт её локатор в `PeopleRow`. `PeopleRow` ищет кнопки только внутри этой строки и может оставаться без полей.

```java
// PeopleTable
private Locator matching(String username) {
  return rows().filter(new Locator.FilterOptions().setHas(
      page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName(username).setExact(true))
  ));
}

// PeopleRow
void checkInvitationSent(Locator row) {
  PlaywrightAssertions.assertThat(row.getByRole(AriaRole.BUTTON,
      new Locator.GetByRoleOptions().setName("Cancel").setExact(true)
  )).hasCount(1);
}
```

Вызов из `PeopleTable`: `row.checkInvitationSent(matching(username))`.
