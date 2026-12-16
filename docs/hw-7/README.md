# Домашнее задание 7

## Б1. Изоляция GetFriends между контекстами

Каждый тест создаёт для Alice и Bob по одному другу. Alice входит в основном контексте, Bob — в отдельной сессии с `useStubs = true`. Подмена действует до конца теста. Проверка `table().checkThatPeople(List.of(...))` требует ровно одну строку с ожидаемым именем. Утечка стаба во второй контекст подменит имя друга из фикстуры и приведёт к падению проверки.

```mermaid
flowchart LR
    MS[GqlStubs из параметра] --> MC[Основной контекст Alice]
    SS["bob.stubs()"] --> SC[Дополнительная сессия Bob]
```

### Результаты 16 декабря 2026 года

В третьем обычном прогоне Allure зафиксировал следующие имена.

| Сценарий | Alice | Bob |
|---|---|---|
| `sessionStubStaysInSession` | `rfr_6dbcc5ae` | `gql_stub_friend` |
| `mainStubStaysInMainContext` | `gql_stub_friend` | `rfr_d2caa971` |

Оба сценария прошли один раз с временным замедлением Playwright на 2 секунды и ещё три раза подряд после его удаления. Время набора по JUnit в обычных прогонах составило 10,144 с, 9,487 с и 9,534 с.

Четыре пробы `GqlStubsExtensionTest` подтвердили тип исключения при двух параметрах, подсказку `@Session(useStubs = true)`, различие двух гостевых сессий по флагу и успешное завершение теста с маршрутами в обоих контекстах. Все девять проверок `SessionExtensionTest` прошли. Пропусков и ошибок нет.

### Воспроизведение

Первую команду выполнили три раза подряд, вторую — один раз.

```powershell
.\gradlew.bat e2e --tests '*GqlStubsIsolationTest'
.\gradlew.bat e2e --tests '*GqlStubsExtensionTest' --tests '*SessionExtensionTest'
```

[Выдержки из JUnit и Allure с диагностикой](b1-results.txt) · [Сценарии](../../rfr-e2e/src/test/java/io/student/rangiffler/test/people/GqlStubsIsolationTest.java) · [Пробы](../../rfr-e2e/src/test/java/io/student/rangiffler/jupiter/probe/GqlStubsExtensionTest.java) · [Ответ GetFriends](../../rfr-e2e/src/test/resources/gql/get-friends-with-stub-friend.json)
