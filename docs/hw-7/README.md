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

## Б2. Ошибка при отправке заявки в друзья

В [FriendshipActionErrorTest](../../rfr-e2e/src/test/java/io/student/rangiffler/test/people/FriendshipActionErrorTest.java) отправитель входит через UI, находит адресата во вкладке All People и нажимает Add. Стаб возвращает GraphQL-ошибку для `FriendshipAction`. После проверки уведомления тест проверяет статус `NOT_FRIEND` в строке адресата. В строке остаётся только кнопка Add, надпись Waiting... отсутствует.

| Сценарий | Ответ стаба | Проверка уведомления |
|---|---|---|
| Erin отправляет заявку Frank | `BAD_REQUEST` | Текст совпадает с сообщением сервера, включая имя Frank и новый UUID |
| Grace отправляет заявку Heidi | `INTERNAL_ERROR` | Интерфейс показывает `Notification.INVITATION_NOT_SENT` |

16 декабря 2026 года оба теста прошли три раза подряд. Время набора по JUnit составило 7,025 с, 6,766 с и 7,660 с. Регрессия прошла полностью — 6 тестов действий с друзьями и 2 теста профиля. Ошибок и пропусков нет. Поиск фиксированного текста дал одно совпадение в `Notification.java`.

```powershell
.\gradlew.bat e2e --tests '*FriendshipActionErrorTest'
.\gradlew.bat e2e --tests '*FriendshipActionsTest' --tests '*ProfileTest'
git grep -n '"Can not send invitation"' rfr-e2e/src
```

[Результаты JUnit, шаги Allure и вывод git grep](b2-results.txt)

### Регрессия Б1 и Б2 после перехода на типизированные стабы

16 декабря 2026 года после внедрения `GqlOperationName` и `GqlFixture` выполнили команду

```powershell
.\gradlew.bat e2e --tests '*GqlStubsIsolationTest' --tests '*FriendshipActionErrorTest' --tests '*PeopleLoaderTest' --tests '*PhotoDeletionTest'
```

По отчётам JUnit прошли оба теста изоляции, оба сценария ошибок и проверка индикатора загрузки. Ошибок нет. JUnit пропустил `PhotoDeletionTest` по `@Disabled`, поэтому подмена `GetFeed` в этом прогоне не проверялась.

## Б3. Частичная подмена GetFeed

`FeedLikesPatchTest` вызывает `GqlStubs.shouldPatchBody` до загрузки ленты. Фильтр `GqlPath.likes(MockPhoto.PARIS)` выбирает фото по описанию, поэтому порядок карточек не влияет на проверку. Для Нью-Йорка тест ожидает исходное значение `MockPhoto.NEW_YORK.likes()`.

```mermaid
flowchart LR
    Q[GraphQL] --> M{GetFeed?}
    M -- Нет --> FB[fallback]
    M -- Да --> F[fetch] --> P{Путь найден?}
    P -- Да --> FL[fulfill с изменённым likes.total]
    P -- Нет --> AB[abort и ошибка с операцией и путём]
```

### Проверки 18 декабря 2026 года

```powershell
.\gradlew.bat e2e --tests '*FeedLikesPatchTest'
.\gradlew.bat e2e --tests '*MyTravelsMockTest'
rg 'new PatchedOperation' rfr-e2e/src/test/java
```

| Прогон FeedLikesPatchTest | Париж | Нью-Йорк | Результат |
|---|---:|---:|---|
| 1 | 9285 | 1 | Прошёл |
| 2 | 4150 | 1 | Прошёл |
| 3 | 9842 | 1 | Прошёл |
| После восстановления пути | 7464 | 1 | Прошёл |

Все 6 тестов `MyTravelsMockTest` прошли. Единственный вызов `new PatchedOperation` находится в `GqlStubs`.

После регрессии временно заменили `likes.total` на `likes.missing` и повторили первую команду. Playwright зафиксировал отмену запроса к `/graphql` с `net::ERR_FAILED`. JUnit показал `IllegalStateException` с именем операции и полным путём. В ту же группу `assertAll` попала ошибка проверки счётчика. Вернули `likes.total` и повторили тест успешно.

[Выдержки из JUnit, шагов Allure и трассировки Playwright](b3-results.txt)
