# rfr-e2e

E2E-тесты Rangiffler: JUnit Jupiter 6.1.3, Playwright Java 1.63, Allure 3 и Spring `JdbcClient`. Аннотация `@UiTest` задаёт тег `ui` и подключает Playwright с `BrowserOptions`. Playwright передаёт `Page` в параметры тестов. По умолчанию размер экрана и области просмотра составляет 1920 × 1080, `getByTestId()` использует `data-test-id`, а браузер запускается в режиме headless.

`@UiTest` задаёт по умолчанию 5 секунд для действий Playwright (например, `click()` и `fill()`) и 30 секунд для навигации. Оба значения настраиваются в миллисекундах и применяются к отдельным операциям.

## Запуск

```bash
./gradlew :rfr-e2e:installPlaywright
./gradlew :rfr-e2e:test
./gradlew :rfr-e2e:test --tests '*UserExtensionTest'
./gradlew :rfr-e2e:e2e --tests '*MyTravelsMockTest'
./gradlew :rfr-e2e:e2e --tests '*TabTest'
./gradlew :rfr-e2e:allureReport
```

## Отчёт Allure 3

После запуска тестов выполните `.\gradlew.bat :rfr-e2e:allureReport` из корня проекта. В `rfr-e2e/build/reports/allure-report/allureReport/` появятся HTML-отчёт `index.html` и сводка `failures.md`. Задача очищает каталог отчёта при генерации и учитывает изменения плагина. Исходные JSON в `rfr-e2e/build/allure-results` могут сохраняться между запусками. Для разбора одного прогона заранее сохраните предыдущие результаты отдельно.

[allurerc.mjs](allurerc.mjs) подключает отчёт `awesome` и три категории ошибок. В `visual` попадают тесты со статусом `failed` и `ScreenshotMismatchError` в стеке. В `stand` попадают `failed` и `broken` с сетевыми ошибками Playwright, отказом в подключении или ошибкой соединения MySQL. Категория `data` объединяет `broken` с `BadSqlGrammarException`, `SQLSyntaxErrorException` или `DataIntegrityViolationException`. Allure выбирает первое совпадение, поэтому `stand` идёт перед `data`, чтобы сбой подключения к MySQL оставался проблемой стенда.

[failures-plugin.mjs](failures-plugin.mjs) группирует падения по категории и первой содержательной строке сообщения. Для Playwright берётся строка `message='…'`. Заголовок ограничен 120 символами, в абсолютных путях остаются два последних сегмента. Под каждым тестом идут относительные ссылки на результат, контейнеры с фикстурами и повторные попытки. В конце отдельно показаны глобальные ошибки из `*-globals.json`, например сбой до запуска тестов класса. При копировании отчёта сохраняйте расположение каталога результатов относительно него.

Для MySQL при вложенном `java.sql.SQLSyntaxErrorException` с сообщением `Unknown column '…' in 'field list'` сводка группирует ошибки по имени неизвестной колонки. Распознаются латинские буквы ASCII, цифры, точка и подчёркивание. Для остальных имён сохраняется обычная группировка по сообщению. Сам SQL проверяйте в контейнере фикстуры.

Для упавших проверок сводка показывает первый неуспешный шаг верхнего уровня тела теста. Для ошибок подготовки смотрите контейнер с фикстурами. При сбое подготовки `FixtureReport` передаёт значения помеченных параметров в область текущего теста как скрытые и исключённые из истории. Это позволяет `SecretRedaction` замаскировать их и в исключении, которое JUnit передаёт в результат теста.

Правила `resolutions.rules` и шаблон ссылки GitHub в [allurerc.mjs](allurerc.mjs) связывают конкретный симптом с зарегистрированной проблемой. Плагин помещает падения с `resolution: "issue"` в «Известные проблемы» и исключает их из числа новых. Статус теста и код возврата Gradle сохраняются. После исправления бага и закрытия issue удалите соответствующее правило и проверьте тест на реальном API. Генерируемый файл `build/known-issues.json` в Git не нужен.

Для проверки плагина после установки Allure через Gradle выполните `.\rfr-e2e\build\allure\node\node.exe --test rfr-e2e/failures-plugin.test.mjs`. Проверка читает синтетические результаты в отдельном каталоге и не требует стенда.

### Фикстуры, SQL и маскировка

`UserExtension` оборачивает корневую фикстуру каждого `@User` в `AllureUserFixture` до регистрации в Store. Создание и удаление пользователя видны как отдельные фикстуры с SQL всего дерева связей. Один и тот же `P6DataSource` используется клиентом и менеджером транзакций. Владельцем Hikari-пулов остаётся `DatabasePoolsExtension`. p6spy не пишет `spy.log`.

`AllureSql` добавляет запросы в текущий шаг, тест или фикстуру. Ошибка SQL отмечается как `FAILED`. В запросах с полем `password` вместо значений остаются плейсхолдеры. Пароли в шагах входа и регистрации помечены `@Param(mode = Parameter.Mode.MASKED)`. Слушатель `SecretRedaction` заменяет значения `HIDDEN` и `MASKED` на `******` в параметрах, названиях, сообщениях, стеках ошибок и полях сравнения `actual` и `expected` в пределах результата или контейнера. Вложения и ранее записанные файлы он не обрабатывает.

## Выбор тестов

Задача `:rfr-e2e:test` по умолчанию исключает тесты с тегом `ui`. Фильтр `--tests` позволяет запустить выбранный UI-тест напрямую. Браузерная проба `BrowserDimensionsTest` работает без стенда.

Задачи `test` и `e2e` исключают мишени `@ProbeTarget` по тегу `probe-target`, в том числе при использовании `--tests`. Проверяющие тесты запускают эти мишени через отдельный запрос `EngineTestKit`.

Задача `e2e` запускает только UI-тесты и включает `rfr.standCheck` и `rfr.migrationCheck`. `StandReadinessExtension` ждёт доступности MySQL, auth, API и фронтенда, затем `StandSchemaExtension` проверяет миграции. Ожидание выполняется внутри Jupiter через `SuiteExtension`; зависимости задачи `e2e` от `waitForStand` больше нет. Расширение не запускает и не перезапускает сервисы.

Ручная задача `:rfr-e2e:waitForStand` сохранена для запуска `scripts/wait-for-stand.sh`, принимает `WAIT_TIMEOUT` и требует Bash. Только эта задача выбирает Bash из `RFR_BASH`, `rfr.bash`, стандартного каталога Git Bash или `PATH`; Java-ожидание внутри тестов от Bash не зависит.

## Конфигурация

`TestConfig` проверяет системное свойство, затем переменную окружения и затем значение по умолчанию. Gradle передаёт системные свойства `rfr.*` из JVM сборки в тестовую JVM. Например, `rfr.authUrl` соответствует `RFR_AUTH_URL`.

| Системное свойство | Переменная окружения | По умолчанию |
|---|---|---|
| `rfr.frontUrl` | `RFR_FRONT_URL` | `http://localhost:3001` |
| `rfr.authUrl` | `RFR_AUTH_URL` | `http://localhost:9001` |
| `rfr.apiUrl` | `RFR_API_URL` | `http://localhost:8081` |
| `rfr.dbUrl` | `RFR_DB_URL` | `jdbc:mysql://localhost:3306` |
| `rfr.dbUser` | `RFR_DB_USER` | `root` |
| `rfr.dbPassword` | `RFR_DB_PASSWORD` | `secret` |
| `rfr.migrationCheck` | `RFR_MIGRATION_CHECK` | `false` |
| `rfr.environmentDb` | `RFR_ENVIRONMENT_DB` | `false` (`e2e` включает `true`) |
| `rfr.standCheck` | `RFR_STAND_CHECK` | `false` |
| `rfr.standTimeout` | `RFR_STAND_TIMEOUT` | `180` секунд |
| `rfr.authMigrations` | `RFR_AUTH_MIGRATIONS` | `../rfr-auth/src/main/resources/db/migration/rangiffler-auth` |
| `rfr.apiMigrations` | `RFR_API_MIGRATIONS` | `../rfr-api/src/main/resources/db/migration/rangiffler-api` |
| `rfr.browser` | `RFR_BROWSER` | `chromium` |
| `rfr.headless` | `RFR_HEADLESS` | `true` |
| `rfr.testIdAttribute` | `RFR_TEST_ID_ATTRIBUTE` | `data-test-id` |
| `rfr.screenshotDir` | `RFR_SCREENSHOT_DIR` | `src/test/resources/screenshots` |
| `rfr.updateScreenshots` | `RFR_UPDATE_SCREENSHOTS` | `false` |
| `rfr.browserTimezone` | `RFR_BROWSER_TIMEZONE` | `UTC` |
| `rfr.browserLocale` | `RFR_BROWSER_LOCALE` | `en-US` |
| `rfr.screenWidth` | `RFR_SCREEN_WIDTH` | `1920` |
| `rfr.screenHeight` | `RFR_SCREEN_HEIGHT` | `1080` |
| `rfr.actionTimeoutMs` | `RFR_ACTION_TIMEOUT_MS` | `5000` |
| `rfr.navigationTimeoutMs` | `RFR_NAVIGATION_TIMEOUT_MS` | `30000` |
| `rfr.commit` | `RFR_COMMIT` | `unavailable` при запуске вне Gradle |

`dbUrl` задаёт базовый JDBC URL. Конфигурация добавляет к нему схему `rangiffler-auth` или `rangiffler-api` и `?serverTimezone=UTC`. При запуске через Gradle пути миграций по умолчанию передаются в тестовую JVM как абсолютные пути. `BrowserOptions` применяет настройки браузера из `TestConfig`. Ключи `screenWidth` и `screenHeight` задают одну пару размеров для экрана и области просмотра. Для мобильного окна используй `-Drfr.screenWidth=390 -Drfr.screenHeight=844`.

## Архитектура

Один source set `src/test`, пакет `io.student.rangiffler`:

| Пакет | Что лежит |
|---|---|
| `config` | `TestConfig` |
| `jupiter` | интеграция с JUnit: `annotation` (`@UiTest`, `@User`, `@Session`, `@Theme`, `@ProbeTarget`), `extension` (`BrowserOptions`, `UserExtension`, `SessionExtension`, `ThemeExtension`), `condition` (`ProbeTargetCondition`), `probe` (`UserExtensionTest`, `SessionExtensionTest`, `ThemeExtensionTest`) |
| `visual` | `BaselineStore` хранит эталоны, `ScreenshotAssertions` сравнивает PNG через `image-comparison`, `ScreenshotDiff` содержит изображения для отчёта |
| `network` | `GqlStubs` перехватывает GraphQL-операции в одном браузерном контексте. `hold` удерживает запрос, `shouldReturnBody` возвращает подготовленный ответ, `error` моделирует ошибку, `shouldPatchBody` меняет значения настоящего ответа по JSON Path и отменяет запрос при отсутствии совпадений |
| `session` | `GuestSession` и `UserSession` для параметров UI-тестов, `fixture` — владельцы дополнительных браузерных контекстов |
| `data` | `TestUser`, `TearDown` |
| `data.fixture` | `UserRequest`, `UserFixture`, `AllureUserFixture`, `SingleUserFixture`, `UserWithRelationsFixture`, `Relation` и `StaticUserFixture` |
| `report` | `SecretRedaction` обрабатывает результаты тестов и контейнеры перед записью Allure |
| `data.db` | `Databases` с ленивыми Hikari-пулами (максимум четыре соединения на схему), `Jdbc`, модели и операции для профилей, учётных записей и связей |
| `utils` | `RandomDataUtils` — генерация тестовых имён и паролей |
| `ui` | `page` — Page Objects, `component` — общие части страниц |
| `test` | тесты в корневом пакете и по сценариям `auth`, `people`, `profile`, `travels` и `demo` |

Правила: в `jupiter` нет SQL и локаторов; в `data` нет JUnit; в `test` нет локаторов и SQL; `ThreadLocal` для состояния теста не используется — фикстуры хранятся в Store расширения.

`UserExtension` подготавливает пользователя для каждого `@User` и выдаёт `TestUser` соответствующему параметру. Другие расширения получают подготовленного пользователя по индексу в `beforeTestExecution`. Динамическая фикстура освобождает успешно созданные записи по UUID, в том числе когда JUnit не смог разрешить параметр. `@StaticUser` проверяет типы параметров до получения первой фикстуры. Проверка очистки заявки использует отдельный Store отправителя и проверяет состояние после его закрытия. Проба очереди проверяет доступность всех трёх пар одновременно после сбоя.

В `@UiTest` параметр `@Session GuestSession` получает открытую публичную страницу, а `@Session @User UserSession` получает пользователя и `MainPage` после входа через UI. Каждая сессия использует отдельный контекст того же браузера. JUnit закрывает дополнительные контексты через Store. `AllureSessionFixture` показывает открытие и закрытие сессии в Set up и Tear down этого теста. Шаги входа вложены в открытие. Для гостя используется имя `guest`, для пользователя — `username`.

`MyTravelsMockTest` проверяет состав ленты по ожидаемым странам, описаниям и фрагментам изображений из `MockPhoto`. Карточки проверяются независимо от порядка.

`ExtendWithPlacesTest` через `EngineTestKit` проверяет, что при регистрации на уровне класса `beforeAll` и `afterAll` оборачивают оба теста ровно один раз. Примеры локальной регистрации используют отдельный резолвер параметров без callbacks уровня класса.

Семь проб `ThemeExtensionTest` проверяют выбор `@Theme` для метода, класса и вложенного класса, режим по умолчанию, дополнительные страницы и сессии. Для запуска используйте `./gradlew :rfr-e2e:e2e --tests '*ThemeExtensionTest'`.

## Скриншоты и ARIA

Для Windows и Chromium есть эталоны при 1920×1080 и 390×844. В обоих режимах `MyTravelsVisualTest` проверяет карточку и ленту, `PeopleVisualTest` — друзей, `ProfileVisualTest` — форму профиля. Имена оканчиваются на `-light` или `-dark`. Фильтр `--tests '*VisualTest*'` включает вложенные классы обеих тем.

`MyTravelsVisualTest` сравнивает карточку Парижа и ленту своих фото с файлами `<rfr.screenshotDir>/<ОС>/<браузер>/<ширина>x<высота>/<имя>.png`. Относительный путь считается от каталога модуля. Поддерживаются `macos`, `windows` и `linux`. В комплекте урока есть эталоны только для macOS и Chromium при 1920×1080. Размеры каталога берутся из `rfr.screenWidth` и `rfr.screenHeight`. Снимки при 390×844 записываются в отдельный каталог `390x844`.

`BrowserOptions` задаёт основному и дополнительным контекстам масштаб 1, светлую схему и ограничение анимации. Размер экрана и окна, локаль и часовой пояс берутся из `TestConfig`. Для сравнения используйте те же настройки, что при записи.

Цветовой допуск равен нулю. По умолчанию даже один отличающийся пиксель вызывает ошибку. При отсутствии файла `MissingBaselineException` прерывает тест. Несовпадение размера или изображения приводит к `ScreenshotMismatchError`. Расширение `ScreenshotDiffExtension` из `@UiTest` находит ошибки в том числе внутри `assertAll`, причин и подавленных исключений и прикладывает эталон, снимок и разницу в формате `application/vnd.allure.image.diff`. При разных размерах изображений маска совмещает их по левому верхнему углу. Красным отмечены изменившиеся пиксели, оранжевым — исчезнувшие, синим — добавленные. Остальные области прозрачны.

Для явной записи эталонов используйте `./gradlew :rfr-e2e:e2e --tests "*MyTravelsVisualTest" -Drfr.updateScreenshots=true`. Отсутствующие и отличающиеся файлы записываются, а тест завершается со статусом пропуска через `BaselineWrittenException`. Совпавший файл остаётся без изменений. Проверьте записанные изображения и повторите запуск без флага.

`MyTravelsMockTest` проверяет ARIA-снимки карточек. Для Friends, Income и Outcome при ширине от 900 пикселей проверяется строка таблицы `row`, при меньшей ширине — карточка `listitem`. В обоих случаях проверяются данные пользователя и действия для его статуса.

### Что проверяет MyTravelsVisualTest

В обеих темах `feedMatchesBaseline` сравнивает содержимое ленты. Только на время снимка ленты Playwright скрывает шапку и кнопку `Add photo`. Этот снимок не показывает, перекрывают ли они карточки.

Отдельный тест `photoActionsOpenInFeedLayout` оставляет стили приложения без изменений. Для каждой из четырёх собственных фотографий он прокручивает ленту к центру карточки, проверяет, что вся карточка находится в границах экрана, нажимает `Photo actions` и проверяет появление пункта `Delete`. Так тест обнаружит перекрытие, которое мешает открыть меню. Частичное перекрытие других участков карточки эта проверка не исключает.

Для проверки мобильной компоновки на Windows выполните `.\gradlew.bat --system-prop=rfr.screenWidth=390 --system-prop=rfr.screenHeight=844 :rfr-e2e:e2e --tests '*MyTravelsVisualTest*'`.

## Изоляция стабов в ДЗ 07

[Задание 07, раздел Б1](https://github.com/qa-guru/rfr-lessons/blob/master/docs/lessons/07/homework/README.md)

> Подмените `GetFriends` и покажите, что стабы основного контекста и сессии не мешают друг другу.

В `GqlStubsIsolationTest` сохранены оба сценария для `GetFriends` на вкладке Friends. По [замечанию к PR № 10](https://github.com/VadimTolstov/rfr/pull/10#discussion_r5096787515) добавлены те же два направления для `GetPeople` на вкладке All People.

В каждом сценарии один контекст видит только пользователя из JSON. Второй получает настоящий ответ. Для `GetFriends` это единственный друг из фикстуры, для `GetPeople` — результат поиска по уникальному имени второго участника теста. Поиск исключает зависимость от порядка пользователей и состава первой страницы.

## Агент

При изменении Page Objects следуй `.agents/skills/rfr-page-objects/SKILL.md`. UI-локаторы проверяются в браузере через Playwright MCP.

Подтверждение результата теста — запуск соответствующей Gradle-задачи.

## Ожидание стенда

`StandReadinessExtension` использует адреса из `TestConfig` и те же признаки готовности, что и `scripts/wait-for-stand.sh`:

| Сервис | Признак готовности | Команда запуска в ошибке |
|---|---|---|
| MySQL | TCP-соединение к хосту и порту `rfr.dbUrl`, порт по умолчанию 3306 | `docker compose up -d --wait` |
| rfr-auth | GET `rfr.authUrl/.well-known/openid-configuration`, HTTP-код меньше 400 | `./gradlew runAll` |
| rfr-api | POST `rfr.apiUrl/graphql`, `Content-Type: application/json`, тело `{"query":"{__typename}"}`, любой HTTP-ответ | `./gradlew runAll` |
| rfr-gql-client | GET `rfr.frontUrl`, HTTP-код меньше 400 | `cd rfr-gql-client && npm run dev` |

Для GraphQL любой HTTP-ответ подтверждает доступность API. Auth и фронтенд должны вернуть статус ниже 400. HTTP-пробы используют HTTP/1.1 с отключённым `Upgrade`, чтобы Vite обработал запрос страницы. Если `localhost` разрешается в IPv4 и IPv6, Apache HttpClient 5 при отказе соединения пробует следующий адрес в пределах срока ожидания. Vite может слушать только один из этих адресов.

Общий срок считается по монотонным часам. Попытка ограничена меньшим из оставшегося времени и пяти секунд; отдельно ограничены подключение и HTTP-запрос. Внешний лимит `Future.get` ограничивает также DNS и чтение тела ответа. Между попытками — не больше 200 мс. Сервисы, которые уже ответили, повторно не опрашиваются, как в скрипте. Значение `standTimeout` должно быть положительным целым числом секунд. Прерывание восстанавливает флаг потока и прекращает ожидание; отмена виртуальных потоков не задерживает выход за пределы общего срока.

При истечении срока исключение перечисляет оставшиеся сервисы и команды их запуска. `SuiteRun` сохраняет исходный `RuntimeException` или `Error` в корневом Store. Каждый зависимый класс получает ту же ошибку без повторной подготовки. `afterSuite` вызывается однократно. Если завершение также падает, ошибка подготовки сохраняется в `suppressed`. Миграции и тела тестов после ошибки готовности не выполняются.

### Порядок расширений

В одном `META-INF/services/org.junit.jupiter.api.extension.Extension` зарегистрированы четыре расширения в порядке `AllureEnvironmentExtension` → `DatabasePoolsExtension` → `StandReadinessExtension` → `StandSchemaExtension`. Jupiter выполняет before-callbacks в порядке регистрации. Параллельные классы ожидают результат общей подготовки через `SuiteRun`. При ошибке readiness дальнейшие before-callbacks не вызываются. `StandReadinessExtensionTest` проверяет относительный порядок этих четырёх провайдеров через `ServiceLoader`.

Источники: [ServiceLoader — порядок провайдеров](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/ServiceLoader.html), [автоматическая регистрация расширений Jupiter](https://docs.junit.org/6.1.0/extensions/registering-extensions).

### Запуск из IDE

В JUnit-конфигурации UI-теста задать VM options `-Drfr.standCheck=true`; для короткой проверки добавить `-Drfr.standTimeout=2`. По согласованному правилу значение по умолчанию — `false`: прямой UI-запуск без свойства ожидание не включает. При необходимости сверки миграций отдельно включить `-Drfr.migrationCheck=true` и корректно задать пути миграций. `:rfr-e2e:test` свойство `standCheck` не включает.

Через MCP `idea` проверен запуск `MainPageTest` с `standCheck=true`, сроком 2 секунды и адресом фронтенда на свободном loopback-порту без сервиса. Работающий фронтенд не останавливался. IDE показывает ошибку `Class Configuration` с текстом `Stand did not become ready within 2 seconds; unavailable services: rfr-gql-client (start with 'cd rfr-gql-client && npm run dev')`, код завершения `-1`; UI-тест отмечен пропущенным, его тело и Playwright-навигация не выполняются. Лог сохранён в `build/verification/readiness/idea-unavailable-front.log`.

### Проверки расширения

`StandReadinessExtensionTest` запускает мишень `@ProbeTarget` через `EngineTestKit`. Каждый тест создаёт свой `HttpServer` на эфемерном порту и TCP-слушатель вместо MySQL; системные свойства JVM не меняются. Адреса, флаг и срок передаются параметрами вложенного запуска Jupiter; вне таких запусков используются значения `TestConfig`.

Проверены: фронтенд начинает отвечать через 2 секунды и тест выполняется; фронтенд не отвечает до срока и тест не запускается, а ошибка содержит его имя и команду; выключенная проверка не отправляет HTTP-запросов; зависшее тело HTTP-ответа не продлевает общий срок; ServiceLoader ставит ожидание раньше сверки миграций. Подставной сервер отклоняет протокольный Upgrade, чтобы проверять совместимость с обычной HTTP readiness-точкой.

```bash
./gradlew :rfr-e2e:test --tests '*StandReadinessExtensionTest'
./gradlew :rfr-e2e:test
./gradlew :rfr-e2e:e2e --tests '*MyTravelsMockTest'
```

Проверено 2026-11-11: все пять проверок `StandReadinessExtensionTest`, обычная задача `test` и 16 UI-тестов `e2e` прошли. `check-code.bat` и проверки новых классов в IDEA завершились без ошибок и предупреждений. Итоговый лог Gradle: `build/verification/readiness/final.log`; задачи `waitForStand` в нём нет.

## Окружение в Allure

`AllureEnvironmentExtension` реализует `SuiteExtension` и пишет `environment.properties` в `afterSuite`. Каталог задаётся системным свойством `allure.results.directory`; без него используется `rfr-e2e/build/allure-results` относительно рабочей директории. Gradle-плагин Allure передаёт абсолютный каталог результатов. Для собственного запуска из IDE при необходимости задайте абсолютный путь явно.

| Ключ | Источник |
|---|---|
| `frontUrl`, `authUrl`, `apiUrl` | `TestConfig` |
| `browser`, `headless` | `TestConfig` |
| `commit` | Короткий хеш HEAD, полученный Gradle через `git rev-parse --short HEAD` и переданный как `rfr.commit` |
| `migration.rangiffler-auth` | Текущая применённая версия auth-схемы из `Flyway.info().current()` |
| `migration.rangiffler-api` | Текущая применённая версия API-схемы из `Flyway.info().current()` |

Тестовый Java-код не запускает Git. При переданном вручную `-Drfr.commit=...` Gradle сохраняет это значение. Чтение версий включается только при `rfr.environmentDb=true`. Задача `e2e` включает этот флаг. При выключенном флаге Allure сохраняет все восемь ключей и пишет `unavailable` для обеих схем без подключения к MySQL. При включённом флаге версии читаются отдельными подключениями с JDBC `connectTimeout=1000` и `socketTimeout=1000`, без повторных подключений Flyway и без Hikari-пулов фикстур. Если схему прочитать нельзя, записывается `unavailable`. Если история не содержит текущей версионной миграции, записывается `none`. Ключи `dbUser` и `dbPassword` в файл не записываются. Ошибка записи файла передаётся вызывающей стороне.

### Почему расширение зарегистрировано первым

Порядок в одном service-файле: **AllureEnvironmentExtension → DatabasePoolsExtension → StandReadinessExtension → StandSchemaExtension**. Эксперимент `AllureEnvironmentExtensionTest` подтверждает: когда `beforeSuite` другой реализации падает, Jupiter прекращает цепочку `beforeAll`. Поэтому Allure и управление пулами регистрируют завершение до ожидания стенда и сверки миграций.

`DatabasePoolsExtension` сохраняет один `PoolLease` в корневом Store каждого запуска Jupiter. Регистрация не создаёт пулы и не открывает соединения. Вложенные и параллельные запуски в одной JVM разделяют счётчик владельцев. Когда Jupiter закрывает последний `PoolLease`, расширение закрывает оба пула. Запуски `EngineTestKit`, использующие общие пулы и ограничивающие автоподключение, включают `DatabasePoolsExtension` в свой список.

Первая регистрация успевает поместить свой `SuiteRun` в корневой `ExtensionContext.Store` до проверки готовности и миграций. JUnit закрывает Store и вызывает `SuiteRun.close()` даже после ошибки подготовки; тот вызывает `AllureEnvironmentExtension.afterSuite`. Это гарантирует запись и после ошибки другого `beforeSuite`, пока процесс JVM штатно завершает работу JUnit. При аварийном завершении JVM callbacks не гарантируются.

Проверки `EngineTestKit` подтверждают запись `environment.properties` после успешного запуска и сбоя подготовки. Недоступная MySQL при включённом чтении даёт две версии `unavailable`. Проверка значения по умолчанию выполняется в отдельной JVM. Пробы с явными `false` и `true` используют локальный TCP-счётчик и проверяют, что свойства родительской JVM сохранились. В отдельных тестах readiness метаданные Allure исключены из измерения таймаута.

Раздел описывает содержимое `environment.properties`. Пароли синтетических пользователей и OAuth-данные могут попадать в шаги и браузерные артефакты текущей интеграции. Исправление этого риска отложено.

```bash
./gradlew :rfr-e2e:test --tests '*AllureEnvironmentExtensionTest'
./gradlew allureServe
```

Перепроверка 2026-11-12 на `aca8baf` подтвердила два успешных `e2e`: по 16 UI-тестов без ошибок и пропусков. Прежняя недоступность фронтенда воспроизвелась как различие IPv4/IPv6: Java не подключалась к `localhost:3001`, хотя curl получал ответ через `[::1]`. После запуска Vite на `127.0.0.1:3001` первый e2e дождался сервиса и прошёл за 2 мин 41 с, второй прошёл за 22 с. Подробности и отдельные XML обоих запусков — в [отчёте ДЗ 4](../docs/hw4/README.md).
