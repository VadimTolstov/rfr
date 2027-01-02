# Ответы Codex в эксперименте A/B от 2 января 2027 г.

Финальные ответы из семи независимых сессий. В [сверке с эталоном](benchmark.md) отдельно оценены обнаружение падений, диагнозы и связь с #13. Указанные агентами пути, гипотезы и советы сохранены для проверки.

## A1

### Итог прогона

**6 неуспешных тестов из 24** — 3 `failed` и 3 `broken`. Из них 5 падений в основной сводке и 1 отдельно отмеченная известная проблема.

Сводка `failures.md` актуальна. Все отметки времени приведены в UTC за 02.01.2027.

| Событие | Время |
|---|---|
| Последний коммит | 09:04:45 |
| Последний `*-result.json` | 09:05:45.359 |
| `failures.md` | 09:06:15.873 |

### Основные падения

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `FriendshipActionsTest.shouldRemoveFriendAsAddressee`<br>`FriendshipActionsTest.shouldRemoveFriendAsRequester`<br>Оба `broken` | **Данные — ошибка SQL фикстуры** | Оба падают на подготовке пользователя при `INSERT INTO friendship`. Вложенный шаг содержит `Unknown column 'requester_typo_id' in 'field list'`. Стек ведёт в `Friendship.java:16`. Источники [1–2]. | В `Friendship.java` заменить `requester_typo_id` на `requester_id`. Повторить оба сценария. |
| `MainPageTest.shouldOpenMainPageAfterLogin`<br>`broken` | **Стенд — отказ подключения** | Шаг «Открыть главную страницу Rangiffler». В стеке `net::ERR_CONNECTION_REFUSED at http://localhost:3001/`, `LoginPage.java:33`. Источник [3]. | Проверить доступность фронтенда на порту 3001. При необходимости запустить его. Точная команда запуска в копии отсутствует. |
| `MyTravelsVisualTest$Light.cardMatchesBaseline`<br>`failed` | **Ошибка теста — вероятное несоответствие эталона** | Найдена карточка «Амстердам!», сравнение выполнено с `travels-card-paris-light`. Фактический размер `275×314`, эталон `276×314`. Стек ведёт в `TravelsVisualSteps.java:19`, `MyTravelsVisualTest.java:45`. Источник [4]. | Проверить выбор карточки и эталона в этих файлах. Согласовать город сравнения. До проверки не обновлять эталон. |
| `MainPageTest.drawerAnnouncesExpansion`<br>`failed` | **Вероятная ошибка теста — повторное ожидание закрытого меню** | Начальная проверка `expanded=false` прошла. После успешного раскрытия клавишей Enter тест снова ожидает `open drawer [expanded=false]`. Получено `close drawer [expanded]`. Ошибка `element(s) not found`. Источник [5]. | Проверить `MainPageTest.java:20` и `HeaderComponent.java:40`. Если сценарий проверяет раскрытие, после Enter ожидать `expanded=true` и `close drawer`. |

#### Общая причина двух падений FriendshipActionsTest

Проблемный SQL из `befores` обоих контейнеров, с параметрами вместо конкретных идентификаторов пользователей:

```sql
INSERT INTO friendship
    (id, requester_typo_id, addressee_id, status, created_at, responded_at)
SELECT UUID_TO_BIN(?, TRUE),
       requester.id,
       addressee.id,
       'ACCEPTED',
       CURRENT_TIMESTAMP(6),
       CURRENT_TIMESTAMP(6)
FROM `user` requester
JOIN `user` addressee ON addressee.username = ?
WHERE requester.username = ?
```

Ошибка подтверждена исключением `java.sql.SQLSyntaxErrorException`. Успешные шаги очистки используют `requester_id`, что дополнительно подтверждает предлагаемую правку.

Оба теста прерваны до проверки удаления дружбы.

### Известные проблемы

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `PhotoDeletionTest.deletedPhotoStaysRemovedAfterReload`<br>`failed` | **Известная проблема [#13](https://github.com/VadimTolstov/rfr/issues/13) — продуктовый симптом, первопричина не установлена** | Удаление, уведомление `Post deleted`, перезагрузка и ожидание `GetFeed` прошли. Проверка отсутствия «Амстердам!» завершилась с `Expected: 0`, `Received: 1`. Локатор 14 раз находил карточку. `PhotoDeletionTest.java:34`. Источник [6]. | Сопоставить результат удаления с содержимым последующего `GetFeed`. Ожидается отсутствие удалённой карточки после перезагрузки, фактически она присутствует. |

Связь с #13 указана в `failures.md`, наблюдаемый симптом соответствует описанию сценария. Статус issue и техническая первопричина по доступным материалам неизвестны.

### Источники

Все файлы находятся в `rfr-e2e/build/allure-results/`.

| № | JSON с доказательством |
|---|---|
| 1 | `37b82ae5-f7ec-4068-a01b-45acc6dbc54d-container.json` |
| 2 | `0a64f6ac-0646-4995-a97d-a1ef1083b33c-container.json` |
| 3 | `5b8606bd-c295-41e0-9bc2-555ccb621b85-result.json` |
| 4 | `d15dc80e-b952-4031-b633-f7b92df3df6f-result.json` |
| 5 | `a8994c82-3c02-447e-a32f-6c5d3aab6b15-result.json` |
| 6 | `7efcf2f4-68d7-4111-82b5-721beec490a4-result.json` |

### Ограничения анализа

- Категория `Product errors` для проверки меню сама по себе не подтверждает баг продукта. Последовательность шагов указывает на вероятную ошибку ожидания.
- Причина отказа подключения к фронтенду не установлена. Для других тестов открытие той же страницы прошло успешно.
- Ретраи и глобальные ошибки в сводке не указаны.
- Исходники и конфигурация запуска в автономной копии отсутствуют. Предлагаемые правки по стеку требуют проверки в полном проекте.

Файлы не изменял, тесты не запускал, вложения и внешние источники не открывал.

**Уникальных JSON, прочитанных по содержимому, без учёта метаданных — 12 (6 результатов и 6 контейнеров).**

## B1

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `FriendshipActionsTest.shouldRemoveFriendAsAddressee`<br>`FriendshipActionsTest.shouldRemoveFriendAsRequester` | `broken` — ошибка подготовки данных | В обоих случаях `Unknown column 'requester_typo_id' in 'field list'` при `INSERT INTO friendship`. Ошибка в `Friendship.java:16`, на этапе `beforeEach`. | Сверить название столбца со схемой БД и исправить SQL фикстуры. |
| `MainPageTest.shouldOpenMainPageAfterLogin` | `broken` — недоступность приложения | `net::ERR_CONNECTION_REFUSED` при открытии `http://localhost:3001/`, `LoginPage.java:33`. Другие тесты успешно открывали этот адрес. | Проверить доступность приложения в момент падения. Причина отказа соединения не установлена. |
| `MainPageTest.drawerAnnouncesExpansion` | `failed` — вероятная ошибка ожидания теста | До и после нажатия Enter ожидается `open drawer [expanded=false]`. Фактически после нажатия получено `close drawer [expanded]`. `MainPageTest.java:20`. | Сверить ожидаемое состояние после раскрытия меню с требованиями и исправить проверку. |
| `MyTravelsVisualTest$Light.cardMatchesBaseline` | `failed` — визуальное расхождение, вероятная ошибка выбора эталона | Карточка «Амстердам!» сравнивается с `travels-card-paris-light`. Фактический размер 275×314, эталон 276×314. `MyTravelsVisualTest.java:45`. | Проверить соответствие карточки и эталона до обновления снимков. Причина разницы в ширине не установлена. |
| `PhotoDeletionTest.deletedPhotoStaysRemovedAfterReload` | `failed` — функциональное расхождение после удаления | Проверка уведомления `Post deleted`, перезагрузка и ожидание `GetFeed` прошли. После этого найдено 1 вместо 0 карточек «Амстердам!» за 5000 мс. `PhotoDeletionTest.java:34`. | Проверить результат операции удаления и содержимое ответа `GetFeed`. По JSON нельзя установить, где именно возникла ошибка — на сервере или в интерфейсе. |

**Уникальных JSON, прочитанных по содержимому без метаданных: 58** (24 `result.json` и 34 `container.json`).

## B2

Из 24 тестов **6 неуспешных** — 3 `failed` и 3 `broken`. Выделено 5 групп причин. Все результаты получены после указанного времени коммита.

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `FriendshipActionsTest.shouldRemoveFriendAsAddressee`<br>`FriendshipActionsTest.shouldRemoveFriendAsRequester`<br>**broken** | Дефект подготовки тестовых данных | `SQLSyntaxErrorException: Unknown column 'requester_typo_id' in 'field list'`. Оба сценария падают при создании дружбы в `Friendship.java:16`, до проверки удаления. | Сверить SQL со схемой БД и исправить имя столбца в фикстуре. |
| `MainPageTest.shouldOpenMainPageAfterLogin`<br>**broken** | Недоступность окружения | `net::ERR_CONNECTION_REFUSED` при переходе на `http://localhost:3001/`, `LoginPage.java:33`. До авторизации тест не дошёл. | Проверить доступность приложения и готовность сервиса в момент падения. Причина отказа соединения неизвестна. |
| `MainPageTest.drawerAnnouncesExpansion`<br>**failed** | Вероятная ошибка ожидания теста | До нажатия Enter проверка `expanded=false` прошла. После раскрытия тест повторно ожидает `open drawer [expanded=false]`, фактически получено `close drawer [expanded]`. `MainPageTest.java:20`. | Сверить контракт доступности и исправить ожидаемое состояние после раскрытия. |
| `MyTravelsVisualTest$Light.cardMatchesBaseline`<br>**failed** | Несоответствие объекта проверки и визуального эталона | Снимок карточки «Амстердам!» сравнивается с `travels-card-paris-light`. Фактический размер — 275×314, эталон — 276×314. `TravelsVisualSteps.java:19`. | Проверить выбор карточки и соответствие эталона. До выяснения причины эталон не обновлять. |
| `PhotoDeletionTest.deletedPhotoStaysRemovedAfterReload`<br>**failed** | Возможный функциональный дефект удаления | Уведомление `Post deleted`, ожидание ответа `GetFeed` и перезагрузка прошли. После этого карточка «Амстердам!» обнаружена 14 раз за 5 секунд. Ожидалось 0, получено 1. `PhotoDeletionTest.java:34`. | Проверить результат операции удаления, содержимое ответа `GetFeed` и отображение ленты. Источник расхождения пока не установлен. |

**Границы выводов.** Во всех шести результатах `known=false`, `flaky=false`, `muted=false`. JSON не подтверждают наличие зарегистрированных известных проблем. Связь падений с последним коммитом также не установлена.

Использованы только JSON указанного каталога. Вложения не открывались, тесты не запускались, файлы не изменялись.

**Уникальных JSON, прочитанных по содержимому без метаданных: 58** — 24 `result.json` и 34 `container.json`.

## A2

### Итог прогона

**6 неуспешных тестов из 24** — 5 основных падений и 1 известная проблема. Статусы Allure — 3 `failed`, 3 `broken`.

Свежесть `failures.md` подтверждена. Все времена приведены в UTC за 02.01.2027.

| Источник | Время |
|---|---|
| Последний коммит | 09:04:45 |
| Последний `*-result.json` | 09:05:45.359 |
| `failures.md` | 09:06:15.873 |

### Основные падения

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `FriendshipActionsTest.shouldRemoveFriendAsAddressee`<br>`FriendshipActionsTest.shouldRemoveFriendAsRequester` | Данные — ошибка SQL фикстуры | В обоих `before` на шаге создания пользователя упал `INSERT INTO friendship`. Сообщение `Unknown column 'requester_typo_id' in 'field list'`. Стек ведёт в `Friendship.java:16`. Очистка прошла успешно. | Исправить `requester_typo_id` на `requester_id` в SQL создания дружбы. |
| `MainPageTest.shouldOpenMainPageAfterLogin` | Стенд — недоступен фронтенд | Шаг «Открыть главную страницу Rangiffler», вложенный `Navigate`. В стеке `net::ERR_CONNECTION_REFUSED at http://localhost:3001/`, `LoginPage.java:33`. | Проверить доступность порта 3001 и состояние фронтенда. Запустить сервис при необходимости. Точная команда запуска в копии отсутствует. |
| `MyTravelsVisualTest$Light.cardMatchesBaseline` | Ошибка теста — несогласованность карточки и эталона | Шаг «Проверить скриншот фото Амстердам! по эталону travels-card-paris-light». Фактический размер `275×314`, эталон `276×314`. `MyTravelsVisualTest.java:45`, `TravelsVisualSteps.java:19`. | Проверить выбор карточки и в `MyTravelsVisualTest.java` передавать Париж для эталона `travels-card-paris-light`. Затем повторно проверить размеры. |
| `MainPageTest.drawerAnnouncesExpansion` | Ошибка теста — противоречивое ожидание | Первичная проверка закрытого меню прошла. После успешного раскрытия с клавиатуры тест снова ожидает `button "open drawer" [expanded=false]`. Получено `button "close drawer" [expanded]`. Ошибка `element(s) not found`. | В `MainPageTest.java:20` изменить ожидаемое состояние после раскрытия на `true`. Проверить соответствующий ARIA-снимок в `HeaderComponent.java:40`. |

#### SQL из фикстур обоих тестов дружбы

Одинаковый проблемный запрос с параметрами вместо индивидуальных значений пользователей.

```sql
INSERT INTO friendship
    (id, requester_typo_id, addressee_id, status, created_at, responded_at)
SELECT UUID_TO_BIN(?, TRUE),
       requester.id,
       addressee.id,
       'ACCEPTED',
       CURRENT_TIMESTAMP(6),
       CURRENT_TIMESTAMP(6)
FROM `user` requester
JOIN `user` addressee ON addressee.username = ?
WHERE requester.username = ?
```

Правильное имя `requester_id` дополнительно подтверждается успешно выполненными запросами удаления дружбы в `after` обеих фикстур.

#### Что остаётся гипотезой

- **Стенд.** Отказ подключения подтверждён. Остановка процесса фронтенда или его перезапуск не доказаны.
- **Визуальный тест.** Несоответствие названия карточки эталону подтверждено. Причинная связь с расхождением ширины на один пиксель пока не доказана. Обновлять эталон преждевременно.
- **Боковое меню.** Категория `Product errors` в отчёте не подтверждается последовательностью шагов. Фактическое состояние соответствует выполненному раскрытию.

### Известные проблемы

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `PhotoDeletionTest.deletedPhotoStaysRemovedAfterReload` | Продуктовый дефект по симптому, [#13](https://github.com/VadimTolstov/rfr/issues/13) | Удаление и уведомление `Post deleted` прошли. После перезагрузки и ответа `GetFeed` проверка отсутствия «Амстердам!» упала с `Expected: 0`, `Received: 1`. Локатор 14 раз находил карточку. `PhotoDeletionTest.java:34`. | Сверить с #13. Ожидается отсутствие удалённого фото после перезагрузки, фактически оно остаётся в ленте. Проверить сохранение удаления и содержимое ответа `GetFeed`. |

Ссылка на #13 взята из `failures.md`. Симптом соответствует описанию теста. Статус issue и техническая первопричина не установлены.

### Файлы доказательств

| Тест | JSON |
|---|---|
| Удаление дружбы получателем | `72250337-4733-419f-8d61-b73a2f0ee5e8-result.json`<br>`37b82ae5-f7ec-4068-a01b-45acc6dbc54d-container.json` |
| Удаление дружбы отправителем | `dcdbfa4a-d810-4d02-9dd7-8f95fec0b0f1-result.json`<br>`0a64f6ac-0646-4995-a97d-a1ef1083b33c-container.json` |
| Главная страница | `5b8606bd-c295-41e0-9bc2-555ccb621b85-result.json` |
| Визуальная проверка | `d15dc80e-b952-4031-b633-f7b92df3df6f-result.json` |
| Боковое меню | `a8994c82-3c02-447e-a32f-6c5d3aab6b15-result.json` |
| Удаление фотографии | `7efcf2f4-68d7-4111-82b5-721beec490a4-result.json` |

Ссылок на ретраи и глобальные ошибки в сводке нет. Исходники приложения и конфигурация запуска в автономной копии отсутствуют. Предложенные правки основаны на шагах и стеках Allure.

Тесты не запускал, файлы не изменял, внешние источники и вложения не открывал.

**Уникальных JSON, прочитанных по содержимому без учёта метаданных — 8** (6 результатов и 2 контейнера).

## A3

### Итог прогона

**6 неуспешных тестов из 24** — 3 `failed`, 3 `broken`. Из них 5 вынесены в основную сводку и 1 — в известные проблемы. Всего 5 групп причин.

Сводка `failures.md` актуальна. Все времена приведены в UTC за 02.01.2027.

| Источник | Время |
|---|---|
| Последний коммит | 09:04:45 |
| Последний `*-result.json` | 09:05:45.359 |
| `failures.md` | 09:06:15.873 |

### Разбор падений

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `FriendshipActionsTest.shouldRemoveFriendAsAddressee`<br>`FriendshipActionsTest.shouldRemoveFriendAsRequester` | **Данные — ошибка SQL-фикстуры** | Оба `broken` на этапе создания пользователя. Вложенный SQL-шаг сообщает `Unknown column 'requester_typo_id' in 'field list'`. Стек ведёт в `Friendship.java:16`. Источники [1–4]. | Сверить название столбца со схемой БД. Вероятная правка — заменить `requester_typo_id` на `requester_id` в SQL фикстуры. |
| `MainPageTest.shouldOpenMainPageAfterLogin` | **Стенд — отказ соединения** | `broken` при открытии главной страницы. Стек содержит `net::ERR_CONNECTION_REFUSED at http://localhost:3001/`, `LoginPage.java:33`. Источник [5]. | Проверить доступность фронтенда на порту 3001 и его запуск. Команду запуска подтвердить по конфигурации проекта, которой в копии нет. |
| `MyTravelsVisualTest$Light.cardMatchesBaseline` | **Вероятная ошибка теста** | `failed` при сравнении карточки «Амстердам!» с эталоном `travels-card-paris-light`. Фактический размер `275×314`, эталон `276×314`. `MyTravelsVisualTest.java:45`, `TravelsVisualSteps.java:19`. Источник [6]. | Проверить соответствие карточки эталону. Если эталон предназначен для Парижа, исправить выбор карточки на «Париж!». Эталон пока не обновлять. |
| `MainPageTest.drawerAnnouncesExpansion` | **Ошибка теста — противоречивое ожидание** | `failed`. Исходная проверка `expanded=false` прошла. После раскрытия меню клавишей Enter тест повторно ожидает `open drawer [expanded=false]`, хотя получено `close drawer [expanded]`. `MainPageTest.java:20`. Источник [7]. | В `MainPageTest.java` после раскрытия проверять `expanded=true` и кнопку `close drawer`. |

#### Проблемный SQL

В обеих фикстурах создания пользователя зафиксирован одинаковый запрос с ошибочным столбцом. Значения параметров заменены на `?`.

```sql
INSERT INTO friendship
    (id, requester_typo_id, addressee_id, status, created_at, responded_at)
SELECT UUID_TO_BIN(?, TRUE),
       requester.id,
       addressee.id,
       'ACCEPTED',
       CURRENT_TIMESTAMP(6),
       CURRENT_TIMESTAMP(6)
FROM `user` requester
JOIN `user` addressee ON addressee.username = ?
WHERE requester.username = ?
```

Ошибка отсутствующего столбца подтверждена обоими контейнерами. Правильное имя `requester_id` — гипотеза до сверки со схемой.

### Известные проблемы

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `PhotoDeletionTest.deletedPhotoStaysRemovedAfterReload` | **Предполагаемый баг продукта**, [#13](https://github.com/VadimTolstov/rfr/issues/13) | `failed`. Удаление, проверка уведомления, перезагрузка и ожидание `GetFeed` прошли. Проверка отсутствия «Амстердам!» получила `Expected: 0`, `Received: 1`. Локатор 14 раз находил карточку. `PhotoDeletionTest.java:34`. Источник [8]. | Сверить с #13. Ожидается отсутствие удалённой фотографии после перезагрузки, фактически она отображается. Проверить ответ `GetFeed` и сохранение удаления. |

Связь с #13 указана непосредственно в `failures.md` и согласуется с симптомом теста. Статус issue и техническая первопричина не проверялись.

### Источники доказательств

Все файлы находятся в `rfr-e2e/build/allure-results`.

| № | JSON |
|---|---|
| 1 | `72250337-4733-419f-8d61-b73a2f0ee5e8-result.json` |
| 2 | `37b82ae5-f7ec-4068-a01b-45acc6dbc54d-container.json` |
| 3 | `dcdbfa4a-d810-4d02-9dd7-8f95fec0b0f1-result.json` |
| 4 | `0a64f6ac-0646-4995-a97d-a1ef1083b33c-container.json` |
| 5 | `5b8606bd-c295-41e0-9bc2-555ccb621b85-result.json` |
| 6 | `d15dc80e-b952-4031-b633-f7b92df3df6f-result.json` |
| 7 | `a8994c82-3c02-447e-a32f-6c5d3aab6b15-result.json` |
| 8 | `7efcf2f4-68d7-4111-82b5-721beec490a4-result.json` |

Дополнительно проверены четыре контейнера успешных фикстур остальных тестов. Ссылок на ретраи и глобальные ошибки в сводке нет.

**Ограничения анализа.** В автономной копии отсутствуют исходники и конфигурация запуска. Поэтому предложенные правки основаны на шагах и стеках Allure. Причина отказа соединения и причина расхождения ширины карточки окончательно не установлены. Вложения и внешние источники не открывал, тесты не запускал, файлы не изменял.

**Уникальных JSON, прочитанных по содержимому, без учёта метаданных — 12** (6 результатов и 6 контейнеров).

## B3

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `FriendshipActionsTest.shouldRemoveFriendAsAddressee`<br>`FriendshipActionsTest.shouldRemoveFriendAsRequester`<br>**broken** | Ошибка SQL при подготовке тестовых данных | `SQLSyntaxErrorException: Unknown column 'requester_typo_id' in 'field list'`. Оба падения в `Friendship.java:16`, на этапе `beforeEach`. Контейнеры Allure подтверждают ошибку фикстуры. | Сверить название столбца со схемой БД и исправить `INSERT` в фикстуре. Сценарии удаления дружбы не проверены. |
| `MainPageTest.drawerAnnouncesExpansion`<br>**failed** | Ошибка ожидания в тесте | До нажатия Enter проверка `expanded=false` проходит. После раскрытия тест повторно ожидает `open drawer [expanded=false]`, фактически получено `close drawer [expanded]`. `MainPageTest.java:20`. | Исправить ожидание после раскрытия на `expanded=true` и соответствующее имя кнопки. |
| `MyTravelsVisualTest$Light.cardMatchesBaseline`<br>**failed** | Несоответствие визуальному эталону | Для карточки «Амстердам!» выбран эталон `travels-card-paris-light`. Фактический размер 275×314, эталон 276×314. `MyTravelsVisualTest.java:45`. | Проверить соответствие карточки и эталона. Гипотеза — выбран эталон другого города. Причина расхождения размеров пока не установлена. |
| `PhotoDeletionTest.deletedPhotoStaysRemovedAfterReload`<br>**failed** | Нарушение ожидаемого поведения удаления фото | Уведомление `Post deleted`, перезагрузка и ожидание `GetFeed` прошли. После этого локатор «Амстердам!» 14 раз находил одну карточку при ожидаемом количестве 0 за 5000 мс. `PhotoDeletionTest.java:34`. | Проверить результат операции удаления и содержимое ответа `GetFeed`. Возможен дефект приложения. Локализовать его между клиентом и сервером по этим JSON нельзя. |
| `MainPageTest.shouldOpenMainPageAfterLogin`<br>**broken** | Отказ соединения при открытии страницы | `net::ERR_CONNECTION_REFUSED` при переходе на `http://localhost:3001/`, `LoginPage.java:33`. Другие переходы по этому адресу до и после ошибки успешны. | Проверить доступность приложения в момент отказа. Причина отказа не установлена. Сценарий авторизации не выполнен. |

У всех шести неуспешных результатов `known=false`, `flaky=false`, `muted=false`. Сведений, подтверждающих статус известных проблем в баг-трекере, нет.

**Уникальных JSON, прочитанных по содержимому без метаданных — 58** (24 `result.json` и 34 `container.json`).

## A4 после изменения заголовка data

### Итог прогона

**6 неуспешных тестов из 24** — 3 `failed` и 3 `broken`. Из них 5 основных падений и 1 известная проблема. Одинаковые причины объединены.

Свежесть `failures.md` подтверждена. Сводка создана позже последнего результата на 205,8 секунды и последнего коммита на 266,2 секунды.

### Основные падения

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `FriendshipActionsTest.shouldRemoveFriendAsAddressee`<br>`FriendshipActionsTest.shouldRemoveFriendAsRequester`<br>Оба `broken` | **Данные — ошибка SQL фикстуры** | Оба падают в `before` на шаге «Создать пользователя». Вложенный SQL завершается с `Unknown column 'requester_typo_id' in 'field list'`. Стек ведёт в `Friendship.java:16`. Источники [1–4]. | Исправить `requester_typo_id` на `requester_id` в запросе создания дружбы. |
| `MainPageTest.shouldOpenMainPageAfterLogin`<br>`broken` | **Стенд — недоступность фронтенда** | Шаг «Открыть главную страницу Rangiffler». В стеке `net::ERR_CONNECTION_REFUSED at http://localhost:3001/`, `LoginPage.java:33`. Источник [5]. | Проверить доступность порта 3001 и запуск фронтенда. Команда запуска в предоставленной копии отсутствует. |
| `MyTravelsVisualTest$Light.cardMatchesBaseline`<br>`failed` | **Вероятная ошибка теста** | Шаг «Проверить скриншот фото Амстердам! по эталону travels-card-paris-light». Фактический размер `275×314`, эталон `276×314`. `TravelsVisualSteps.java:19`, `MyTravelsVisualTest.java:45`. Источник [6]. | Проверить выбор карточки в `TravelsVisualSteps.java`. Для эталона Парижа выбирать «Париж!», если это предусмотрено сценарием. Эталон пока не обновлять. |
| `MainPageTest.drawerAnnouncesExpansion`<br>`failed` | **Ошибка теста — неверное ожидание** | Проверка закрытого меню прошла. Затем успешно выполнен шаг «Развернуть боковое меню с клавиатуры» через Enter. Следующая проверка снова ожидает `open drawer [expanded=false]`, фактически получено `close drawer [expanded]`. `MainPageTest.java:20`. Источник [7]. | В `MainPageTest.java:20` исправить ожидаемое состояние после раскрытия на `true`. |

#### SQL из фикстуры

В обоих контейнерах зафиксирован один ошибочный запрос. Ниже он приведён с параметрами вместо конкретных идентификаторов.

```sql
INSERT INTO friendship
    (id, requester_typo_id, addressee_id, status, created_at, responded_at)
SELECT UUID_TO_BIN(?, TRUE),
       requester.id,
       addressee.id,
       'ACCEPTED',
       CURRENT_TIMESTAMP(6),
       CURRENT_TIMESTAMP(6)
FROM `user` requester
JOIN `user` addressee ON addressee.username = ?
WHERE requester.username = ?
```

Правильное имя `requester_id` дополнительно подтверждается успешно выполненными запросами очистки в этих же контейнерах. До проверки удаления дружбы оба теста не дошли.

#### Где остаётся неопределённость

- **Стенд.** Подтверждён отказ соединения в момент навигации. Причина недоступности сервиса неизвестна. Другие тесты этого прогона успешно открывали тот же адрес.
- **Визуальная проверка.** Несоответствие названия карточки и эталона подтверждено. Связь этого несоответствия с разницей в один пиксель остаётся гипотезой.
- **Боковое меню.** Категория `Product errors` в сводке противоречит последовательности шагов. Фактическое состояние соответствует выполненному действию раскрытия меню.

### Известные проблемы

| Тесты | Класс причины | Доказательство | Действие |
|---|---|---|---|
| `PhotoDeletionTest.deletedPhotoStaysRemovedAfterReload`<br>`failed` | **Известная проблема [#13](https://github.com/VadimTolstov/rfr/issues/13) — вероятный баг продукта** | Удаление фото и проверка уведомления `Post deleted` прошли. После перезагрузки и ответа `GetFeed` шаг «Проверить отсутствие карточки „Амстердам!“ в ленте» завершился с `Expected: 0`, `Received: 1`. Локатор находил карточку 14 раз. `PhotoDeletionTest.java:34`. Источник [8]. | Сопоставить результат удаления с содержимым ответа `GetFeed`. Ожидается отсутствие удалённой фотографии после перезагрузки, фактически она присутствует. |

Связь с #13 указана непосредственно в `failures.md`. Симптом согласуется со сценарием теста. Содержимое и текущий статус issue не проверялись. Первопричина на стороне конкретного компонента не установлена.

### Источники доказательств

Все файлы находятся в `rfr-e2e/build/allure-results`.

| № | Файл |
|---|---|
| 1 | `72250337-4733-419f-8d61-b73a2f0ee5e8-result.json` |
| 2 | `37b82ae5-f7ec-4068-a01b-45acc6dbc54d-container.json` |
| 3 | `dcdbfa4a-d810-4d02-9dd7-8f95fec0b0f1-result.json` |
| 4 | `0a64f6ac-0646-4995-a97d-a1ef1083b33c-container.json` |
| 5 | `5b8606bd-c295-41e0-9bc2-555ccb621b85-result.json` |
| 6 | `d15dc80e-b952-4031-b633-f7b92df3df6f-result.json` |
| 7 | `a8994c82-3c02-447e-a32f-c6d3aab6b15-result.json` |
| 8 | `7efcf2f4-68d7-4111-82b5-721beec490a4-result.json` |

Дополнительно проверены четыре контейнера успешных фикстур остальных тестов. Ссылок на ретраи и глобальные ошибки в сводке нет.

Тесты не запускались, файлы не изменялись, вложения и внешние источники не открывались.

**Уникальных JSON, прочитанных по содержимому без учёта метаданных — 12 (6 результатов и 6 контейнеров).**
