# ДЗ 7. Дополнительные проверки

## 1. Красная проверка изоляции

В `2767763` временно передали `BrowserContextExtension.getOrCreateBrowserContext(context)` в конструктор стабов сессии. Первый запуск `GqlStubsIsolationTest` выявил пробел в покрытии. Упал только `sessionStubStaysInSession`. Второй тест использовал стабы Alice и проверял настоящего друга Bob, поэтому ошибочная настройка неиспользуемых стабов Bob проходила незамеченной.

Усилили `mainStubStaysInMainContext`. После проверки Alice сессия Bob удерживает свой `GetFriends`. Метод `await(page)` обрабатывает события Playwright, пока запрос не появится у обработчика Bob. После `release()` проверяем реального друга Bob. Подмена тела ответа остаётся только у Alice.

При повторном запуске на той же поломке упали **оба теста**. Выдержки из отчёта JUnit за 18 декабря 2026 года, 11:07:49 UTC.

```text
sessionStubStaysInSession
org.opentest4j.MultipleFailuresError: Состав таблицы пользователей не соответствует списку [gql_stub_friend] (1 failure)
org.opentest4j.AssertionFailedError: Locator expected to have count
Expected: 1
Received: 0

mainStubStaysInMainContext
com.microsoft.playwright.TimeoutError: Timeout 5000ms exceeded
```

Ноль означает число строк с именем `gql_stub_friend`. Во втором сценарии истекло ожидание перехвата запроса Bob. Выполнили `git revert --no-edit 2767763` → `fc9514d`. Проверка `git diff --exit-code 518bf65 fc9514d` подтвердила полное восстановление дерева коммита. Усиление теста сохранено отдельно от временной поломки.

## 2. Порядок закрытия

В правиле 6 занятия обе операции выполняет фикстура. В локальной реализации фикстура закрывает только контекст. Поэтому в `SessionExtension.prepare` временно зарегистрировали стабы в Store раньше фикстуры. При обратном обходе Store это даёт закрытие контекста до снятия маршрутов.

```powershell
.\gradlew.bat e2e --tests '*GqlStubsExtensionTest.stubsOfBothContextsCloseCleanly'
```

Проба **упала**. Первый отчёт показал `expected: <1> but was: <0>`. Добавили в диагностику события вложенного JUnit и повторили эксперимент. В результате `SessionStubsTarget.isolatesRoutes` появился `org.junit.platform.commons.JUnitException: Failed to close extension context`. В Playwright 1.63 снятие маршрутов обновляет правила перехвата в браузере. Для этого нужен открытый контекст. Вернули регистрацию фикстуры перед стабами. Порядок подтверждают код регистрации, обратное закрытие Store и результат эксперимента.

## 3. Сбой обработчика

`PatchedOperation` при ошибке до успешного ответа пытается вызвать `abort()`, добавляет к сообщению операцию и путь и сохраняет исходное исключение в `cause`. Ошибки очистки при наличии первичного сбоя доступны как подавленные. Если Playwright уже завершил маршрут, отмена может быть отклонена. После успешного `fulfill()` ошибка `dispose()` не вызывает отмену.

Временно заменили `total` на `totall` и запустили `.\gradlew.bat e2e --tests '*FeedLikesPatchTest'`. JUnit и Playwright trace за 11:10:41 UTC показали следующее.

```text
java.lang.IllegalStateException: Failed to patch GetFeed at JSON path $.data.feed.photos.edges[?(@.node.description == 'Париж!')].node.likes.totall
POST /graphql  GetFeed  Aborted  net::ERR_FAILED
```

Вернули исходный путь. Невалидное тело и сбой `fetch()` проходят через тот же обработчик исключений по коду. Эти два сбоя отдельно не имитировали.

## 4. Выбор библиотеки

| Возможность | Jayway JsonPath | Jackson 3 и JSON Pointer |
|---|---|---|
| Карточка по описанию | `[?(@.node.description == 'Париж!')]` выбирает все совпадения независимо от позиции. | `JsonNode.at("/data/feed/photos/edges/0/node/likes/total")` обращается к индексу 0. Для выбора по описанию нужно обойти массив в Java. |
| Изменение | `set` меняет найденные значения. До записи проверяем, что список путей непустой. | Найти родительский объект, проверить наличие поля и изменить его через `ObjectNode`. При отсутствии узла `at` возвращает `MissingNode`. |
| Зависимости | В версии 2.10.0 по умолчанию работает json-smart. Этот вариант сосуществует с Jackson 3 без адаптера Jackson. | Уже используется в проекте. Дополнительная библиотека не нужна. |

В [JacksonJsonProvider версии 2.10.0](https://github.com/json-path/JsonPath/blob/json-path-2.10.0/json-path/src/main/java/com/jayway/jsonpath/spi/json/JacksonJsonProvider.java) используются классы Jackson 2 (`com.fasterxml.jackson.databind`). Этот необязательный адаптер не подключали. В проекте запросы по-прежнему разбирает Jackson 3 (`tools.jackson.databind`), а при подмене тела используется json-smart.

Для ленты выбрали JsonPath из-за фильтра по описанию. Для известного адреса без условий достаточно JSON Pointer. Если описание повторяется, фильтр изменит несколько карточек. В текущих моках Париж встречается один раз.

Источники — [Jayway JsonPath 2.10.0](https://github.com/json-path/JsonPath/blob/json-path-2.10.0/README.md), [RFC 6901](https://www.rfc-editor.org/rfc/rfc6901), [JsonNode в Jackson 3](https://github.com/FasterXML/jackson-databind/blob/3.x/src/main/java/tools/jackson/databind/JsonNode.java).

## 5. Удержание ленты

В отдельном контексте Playwright MCP открыли локальную страницу `/my-travels` с подставным пользователем и удержали `GetFeed`. Наблюдали восемь видимых прямоугольных заглушек, ноль элементов `article` и ноль `progressbar`. Состояние загрузки есть. На контейнер заглушек добавили `data-test-id="feed-skeletons"` в формате проекта и повторно проверили его видимость через MCP.

В E2E `FeedLoaderTest` настоящий пользователь входит через UI. До `release()` виден контейнер заглушек и отсутствуют карточки. После ответа заглушки исчезают, появляются четыре собственных фото. Сверяем страны, описания и изображения без привязки к порядку.
