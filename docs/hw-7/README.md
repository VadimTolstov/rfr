# Домашнее задание 7

[Пять задач со звёздочкой и сообщения красных проверок](stars.md)

[Промпт, ответ test-reviewer и текст для PR](PR.md) · [Итоговые прогоны JUnit](verification.txt)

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

`FeedLikesPatchTest` вызывает `GqlStubs.shouldPatchBody` до загрузки ленты. Фильтр `GqlPath.likes(MockPhoto.PARIS.description())` выбирает фото по описанию, поэтому порядок карточек не влияет на проверку. Для Нью-Йорка тест ожидает исходное значение `MockPhoto.NEW_YORK.likes()`.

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

## Независимое ревью Б1 и Б3

18 декабря 2026 года агент `test-reviewer` проверил изменения до `75a4c94` по `rfr-test-review`. Локальная база `lesson-7` (`2e9625d`) отличается от `lessons/v3/l07-pw-checks-network-live` (`817d100`). Сравнили обе базы. Описание агента и правила 7 и 14 занятия взяли из ветки преподавателя.

### Владение и изоляция

| Вопрос | Проверка по коду |
|---|---|
| Кто владеет основными стабами? | `GqlStubsExtension.java:32–33` создаёт объект для основного контекста и регистрирует его в Store метода JUnit. Store вызывает `close()` при очистке метода до закрытия контекста Playwright. |
| Кто владеет стабами сессии? | `SessionExtension.java:94–102` создаёт отдельный контекст и при `useStubs = true` регистрирует стабы в своём Store после фикстуры. При обратном закрытии сначала снимаются стабы, затем фикстура закрывает контекст. Record даёт доступ через `Optional`. |
| Когда снимается каждый обработчик? | `GqlStubs.java:24,68` регистрирует и снимает каждый обработчик через `route` и `unroute` на том же контексте. Обработчик остаётся зарегистрированным до закрытия стабов, в том числе после первого ответа. |
| Может ли стаб перейти в другой контекст? | Нет. У каждого экземпляра свой `BrowserContext` и список операций. Обе проверки `GqlStubsIsolationTest` различают подменённый и настоящий списки друзей. |

У преподавателя стабы дополнительного контекста закрывает сама фикстура через `TearDown`. В локальной `lesson-7` ими уже владел Store. Порядок освобождения сохранён, ошибкой Б1 это не признали.

### Замечания и проверка исправлений

1. **Б3, запрос оставался без ответа при исключении.** В `75a4c94`, `PatchedOperation.java:25–43`, только пустая выборка вызывала `abort()`. Временно передали в `FeedLikesPatchTest` синтаксически неверный путь `$[` и выполнили `.\gradlew.bat e2e --tests '*FeedLikesPatchTest'` до и после исправления. В обоих случаях JUnit сохранил `InvalidPathException`, а `assertAll` также показал ошибку счётчика. Сравнили один и тот же POST `GetFeed` в двух трассировках Playwright.

   | Прогон, UTC | Статус в trace | Отметка Aborted | Ошибка сети |
   |---|---:|---|---|
   | 10:43:25 до исправления | -1 | нет | отсутствует |
   | 10:44:21 после исправления | -1 | есть | `net::ERR_FAILED` |

   Теперь при ошибке до успешного `fulfill` обработчик пытается отменить запрос. Ошибки отмены и освобождения ответа сохраняются как подавленные исключения при наличии исходной ошибки. После успешного ответа ошибка `dispose` не вызывает повторную отмену. Для чужих операций сохранён `fallback()`.

2. **Б3, лишняя зависимость сетевого слоя.** В `75a4c94`, `GqlPath.java:3,10`, импорт и параметр `data.MockPhoto` нарушали правило 7 занятия. Теперь `GqlPath.likes(String description)` принимает строку, которую передаёт `FeedLikesPatchTest.java:23`. Поиск `rg 'import io.student' rfr-e2e/src/test/java/io/student/rangiffler/network` показывает только `config.TestConfig`. Новая внешняя зависимость — `com.jayway.jsonpath:json-path` (`rfr-e2e/build.gradle:33`). Playwright и Jackson уже использовались.

Оба замечания подтвердились. Отклонённых замечаний нет.

### Контрольный прогон после восстановления пути

```powershell
.\gradlew.bat e2e --tests '*GqlStubsExtensionTest' --tests '*SessionExtensionTest' --tests '*GqlStubsIsolationTest' --tests '*FeedLikesPatchTest' --tests '*MyTravelsMockTest'
```

JUnit зафиксировал 22 успешные проверки без ошибок и пропусков. Из них 4 в `GqlStubsExtensionTest`, 9 в `SessionExtensionTest`, 2 в `GqlStubsIsolationTest`, 1 в `FeedLikesPatchTest` и 6 в `MyTravelsMockTest`.

Отдельно не имитировали сбои `fetch`, `dispose` и самого `abort`. Вызов каждого `unroute` проверили по коду. Пробы проверяют изоляцию и успешное завершение тестов с очисткой.

Повторное ревью `test-reviewer` подтвердило исправление обоих замечаний. Открытых замечаний нет. Если Playwright уже пометил маршрут обработанным внутри неудачного `fulfill()`, он может отклонить отмену. В этом случае исходная ошибка остаётся основной.
