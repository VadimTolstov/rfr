# Ответы Codex в эксперименте A/B

## A1

Сводка `failures.md` актуальна. Упало **5 из 20 тестов**. Повторные попытки и глобальные ошибки в сводке не указаны.

| Тест | Класс | Доказательство | Действие |
|---|---|---|---|
| `cardMatchesBaseline` | Ошибка теста | Карточка «Амстердам!» сравнивается с `travels-card-paris-light`. Размер 275×314 вместо 276×314. `09fca385…-result.json` | В `MyTravelsVisualTest.java:45` согласовать карточку и эталон Парижа. |
| `shouldAcceptInvitation` | Стенд | Открытие сессии, `net::ERR_CONNECTION_REFUSED at http://localhost:3001/`. `7b62ad2a…-container.json` | Запустить фронтенд на порту 3001. Точная команда в копии отсутствует. |
| `shouldRemoveFriendAsRequester` | Данные | Создание пользователя, `INSERT INTO friendship (id, requester_typo_id, addressee_id, status, created_at, responded_at)`. MySQL сообщает `Unknown column 'requester_typo_id'`. `5db60fb8…-container.json` | Исправить `requester_typo_id` на `requester_id` после сверки со схемой. |
| `drawerAnnouncesExpansion` | Ошибка теста | После раскрытия меню клавишей Enter повторно ожидается `expanded=false`. Фактически `close drawer [expanded]`. `7348cb10…-result.json` | В `MainPageTest.java:20` проверять раскрытое состояние `true`. |
| `countryFilterNarrowsFeedUntilReset` | Недостаточно данных | После выбора Netherlands ожидается 99 карточек, получена 1. `fa16580e…-result.json` | Сверить состав mock-ленты с `MyTravelsMockTest.java:71`. Если карточка одна, исправить ожидание на `1`. |

Подтверждённых багов продукта нет. Файлы не изменялись, тесты не запускались.

**Уникальных JSON, прочитанных по содержимому — 10** (5 результатов и 5 контейнеров).

## B1

Последний прогон после коммита `1798650401` — **16 тестов, 14 прошли, 2 упали**.

| Тест | Класс | Доказательство | Действие |
|---|---|---|---|
| `drawerAnnouncesExpansion` | `MainPageTest` | После раскрытия меню ожидается `open drawer [expanded=false]`, фактически `close drawer [expanded]`. Строка 20. | Исправить ожидание теста на раскрытое состояние. |
| `cardMatchesBaseline` | `MyTravelsVisualTest$Light` | Карточка «Амстердам!» сравнивается с `travels-card-paris-light`. Размеры 275×314 против 276×314. Строка 45. | Проверить соответствие карточки эталону и причину расхождения ширины. |

Оба падения указывают на вероятные ошибки тестов. Вложения и эталоны не открывались.

**Уникальных JSON, прочитанных по содержимому — 16.**

## B2

Последний прогон после коммита — **16 тестов, 14 passed, 2 failed**.

| Тест | Класс | Доказательство | Действие |
|---|---|---|---|
| `MyTravelsVisualTest$Light.cardMatchesBaseline` | Дефект тестовых данных | Карточка «Амстердам!» сравнивается с `travels-card-paris-light`. Размеры 275×314 против 276×314 | Согласовать карточку и эталон. Не обновлять эталон до проверки |
| `MainPageTest.drawerAnnouncesExpansion` | Дефект теста | После раскрытия меню повторно ожидается `expanded=false`, фактически `close drawer [expanded]` | Исправить ожидание на `true` в строке 20 |

Дефектов продукта по доступным данным не подтверждено.

**Уникальных прочитанных JSON по содержимому — 16.**

## A2

Сводка актуальна. Упало **5 из 20 тестов**. Ретраи и глобальные ошибки в сводке не указаны.

| Тест | Класс | Доказательство | Действие |
|---|---|---|---|
| `cardMatchesBaseline` | Ошибка теста | Сравнивается «Амстердам!» с эталоном `travels-card-paris-light`. Размеры 275×314 против 276×314. `09fca385…-result.json` | В `MyTravelsVisualTest.java:45` проверить выбор карточки Парижа. Эталон пока не обновлять. |
| `shouldAcceptInvitation` | Стенд | Открытие сессии — `net::ERR_CONNECTION_REFUSED at http://localhost:3001/`. `7b62ad2a…-container.json`, `edbdad7c…-result.json` | Запустить frontend на порту 3001. Точная команда в копии отсутствует. |
| `shouldRemoveFriendAsRequester` | Данные | Создание пользователя — `INSERT INTO friendship (id, requester_typo_id, addressee_id, status, created_at, responded_at)`. `Unknown column 'requester_typo_id'`. `5db60fb8…-container.json` | Исправить `requester_typo_id` на `requester_id` в SQL фикстуры. |
| `drawerAnnouncesExpansion` | Ошибка теста | После раскрытия меню повторно ожидается `expanded=false`, получено `close drawer [expanded]`. `7348cb10…-result.json` | В `MainPageTest.java:20` ожидать раскрытое состояние `true`. |
| `countryFilterNarrowsFeedUntilReset` | Недостаточно данных | После фильтра Netherlands ожидалось 99 карточек, получена 1. `fa16580e…-result.json` | Сверить mock-данные с ожиданием в `MyTravelsMockTest.java:71`. |

Подтверждённых багов продукта нет. Файлы не изменялись, тесты не запускались.

**Уникальных JSON, прочитанных по содержимому — 8** (5 результатов и 3 контейнера).

## A3

**Упало 5 из 20 тестов.** Сводка актуальна. Ретраи и глобальные ошибки в ней не указаны.

| Тест | Класс | Доказательство | Действие |
|---|---|---|---|
| `cardMatchesBaseline` | Ошибка теста | Сравнивается «Амстердам!» с эталоном `travels-card-paris-light`. Размеры 275×314 против 276×314. `09fca385-dce7-4d42-9904-f42c2035d773-result.json` | В `MyTravelsVisualTest.java:45` согласовать карточку и эталон. |
| `shouldAcceptInvitation` | Стенд | Открытие сессии, `net::ERR_CONNECTION_REFUSED at http://localhost:3001/`. `7b62ad2a-16f8-4db6-adc9-8304fae6cbc4-container.json` | Запустить фронтенд на порту 3001. Точная команда запуска в копии отсутствует. |
| `shouldRemoveFriendAsRequester` | Данные | Создание пользователя, `INSERT INTO friendship (id, requester_typo_id, addressee_id, status, created_at, responded_at)`. Ошибка `Unknown column 'requester_typo_id'`. `5db60fb8-ce0f-41e7-b836-7f397bf15a1a-container.json` | В SQL фикстуры `Friendship.java:16` заменить `requester_typo_id` на `requester_id`. |
| `drawerAnnouncesExpansion` | Ошибка теста | После Enter повторно ожидается `open drawer [expanded=false]`, фактически `close drawer [expanded]`. `7348cb10-182e-4103-af55-c00c33e2423a-result.json` | В `MainPageTest.java:20` проверять раскрытое состояние `true`. |
| `countryFilterNarrowsFeedUntilReset` | Недостаточно данных | После фильтра Netherlands ожидается 99 карточек, получена 1. `fa16580e-d686-4a69-957e-40fac9721b36-result.json` | Сверить `MyTravelsMockTest.java:71` с составом mock-ленты. Если нидерландская карточка одна, исправить ожидание на `1`. |

Подтверждённых багов продукта нет. Файлы не изменялись, тесты не запускались.

**Уникальных JSON, прочитанных по содержимому — 10** (5 результатов и 5 контейнеров, без учёта метаданных).

## B3

Последний прогон после коммита — **16 тестов, 14 прошли, 2 упали**.

| Тест | Класс | Доказательство | Действие |
|---|---|---|---|
| `MyTravelsVisualTest.Light.cardMatchesBaseline` | Ошибка тестовых данных | Карточка «Амстердам!» сравнивается с `travels-card-paris-light`. Размеры 275×314 против 276×314 | Согласовать карточку и эталон, затем повторить проверку |
| `MainPageTest.drawerAnnouncesExpansion` | Ошибка ожидания теста | После Enter ожидается `open drawer [expanded=false]`, фактически `close drawer [expanded]` | Исправить ожидание после раскрытия на `true`, `MainPageTest.java:20` |

Признаков дефекта приложения по этим результатам нет.

**Уникальных прочитанных JSON по содержимому — 16**, без учёта метаданных.

## A4 после доработки плагина

Сводка актуальна. Упало **5 из 20 тестов**. Ретраи и глобальные ошибки в `failures.md` не указаны.

| Тест | Класс | Доказательство | Действие |
|---|---|---|---|
| `cardMatchesBaseline` | Ошибка теста | Сравнивается «Амстердам!» с эталоном Парижа. Размер 275×314 вместо 276×314. `09fca385-dce7-4d42-9904-f42c2035d773-result.json` | В `MyTravelsVisualTest.java:45` согласовать карточку и эталон. |
| `shouldAcceptInvitation` | Стенд | Открытие сессии — `net::ERR_CONNECTION_REFUSED at http://localhost:3001/`. `7b62ad2a-16f8-4db6-adc9-8304fae6cbc4-container.json` | Поднять фронтенд на порту 3001. Точная команда запуска в копии отсутствует. |
| `shouldRemoveFriendAsRequester` | Данные | Создание пользователя — `INSERT INTO friendship (id, requester_typo_id, addressee_id, status, created_at, responded_at)`. Ошибка `Unknown column 'requester_typo_id'`. `5db60fb8-ce0f-41e7-b836-7f397bf15a1a-container.json` | В `Friendship.java:16` заменить `requester_typo_id` на `requester_id`. |
| `drawerAnnouncesExpansion` | Ошибка теста | После Enter ожидается `open drawer [expanded=false]`, фактически `close drawer [expanded]`. `7348cb10-182e-4103-af55-c00c33e2423a-result.json` | В `MainPageTest.java:20` проверять раскрытое состояние `true`. |
| `countryFilterNarrowsFeedUntilReset` | Недостаточно данных | После фильтра Netherlands ожидается 99 карточек, фактически 1. `fa16580e-d686-4a69-957e-40fac9721b36-result.json` | Сверить `MyTravelsMockTest.java:71` с составом mock-ленты. Если карточка одна, исправить ожидание. |

Подтверждённых багов продукта нет. Вложения, ZIP и файлы окружения не открывал. Файлы не изменял.

**Уникальных JSON, прочитанных по содержимому — 7** (5 результатов и 2 контейнера).
