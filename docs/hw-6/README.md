# Домашнее задание 6

## Б1. Отмена исходящей заявки

В [FriendshipActionsTest](../../rfr-e2e/src/test/java/io/student/rangiffler/test/people/FriendshipActionsTest.java) существующий сценарий отмены заменён на `cancelledInvitationLeavesAddressee`. Фикстура готовит Alice одну исходящую заявку. Alice отменяет её в своей сессии и дожидается `INVITATION_CANCELLED`. После этого адресат входит в отдельном контексте, впервые открывает People и видит пустую вкладку входящих.

Прежний сценарий также проверял отправку заявки через UI и пустые исходящие у Alice. Сценарий Б1 изолирует отмену и её результат у адресата.

### Проверки

9 декабря 2026 года на локальном тестовом стенде с Java 25 выполнена команда

```powershell
.\gradlew.bat :rfr-e2e:e2e --tests 'io.student.rangiffler.test.people.FriendshipActionsTest.cancelledInvitationLeavesAddressee'
```

| Прогон | Результат | Время теста по JUnit XML |
|---|---|---:|
| Предварительный | 1 прошёл | 8,952 с |
| С неверным ожиданием | 1 упал на итоговой проверке | 12,004 с |
| После отката, № 1 | 1 прошёл | 6,628 с |
| После отката, № 2 | 1 прошёл | 6,577 с |
| После отката, № 3 | 1 прошёл | 6,801 с |

`check-code.bat` дважды вернул `CHECK OK: rfr-e2e` при ручном запуске для рабочего сценария и красной правки. Автоматический запуск хука не завершился к концу проверок и был остановлен. Остальные тесты и отдельную браузерную проверку через Playwright MCP не запускали.

### Красная проверка

В итоговом шаге временно ожидали, что во входящих адресата есть заявка Alice. Сообщение из отчёта JUnit для PR

```text
org.opentest4j.AssertionFailedError: Locator expected to have count
Expected: 1
Received: 0

Call log:
  - Assert "hasCount" getByRole(AriaRole.TABPANEL).getByTestId("people-row") with timeout 5000ms
  - waiting for getByRole(AriaRole.TABPANEL).getByTestId("people-row")
    14 × locator resolved to 0 elements
       - unexpected value "0"
```

Ассерт упал в `PeopleTable.checkThatIncomeInvitationIsDisplayed`, вызванном на строке 125 теста. Рабочий сценарий сохранён в `4761353`, красная проверка — в `f079c52`. Коммит `7e1332f`, созданный через `git revert f079c52`, вернул файл теста к содержимому `4761353`.

См. [итог независимого ревью](#независимое-ревью) после выполнения всех заданий.

После третьего прогона в рабочем дереве появилось отдельное изменение `PeoplePage.java`: метод `clickCancel` переименован в `йclickCancel`. Результаты выше получены до этого изменения. Вызов в тесте использует имя `clickCancel` из коммита реализации.

## Б2. Выход в одном контексте сохраняет сессию в другом

[LogoutIsolationTest](../../rfr-e2e/src/test/java/io/student/rangiffler/test/auth/LogoutIsolationTest.java) входит под Bob в двух браузерных контекстах. Фикстура заранее создаёт Bob и одного друга. В основном контексте тест нажимает Logout и проверяет, что на гостевой странице доступны Login и Register. Затем во втором контексте впервые открывает People → Friends и проверяет единственную строку с именем ожидаемого друга.

При первом открытии Friends приложение загружает список друзей запросом `GetFriends`. Ответ на `GetUser`, полученный при входе, содержит данные профиля. Появление строки конкретного друга подтверждает, что второй контекст смог получить данные списка после выхода из первого.

### Проверки

9 декабря 2026 года на локальном тестовом стенде с Java 25 трижды выполнена команда

```powershell
.\gradlew.bat :rfr-e2e:e2e --tests 'io.student.rangiffler.test.auth.LogoutIsolationTest.logoutKeepsOtherContextSignedIn'
```

| Прогон | Результат | Время теста по JUnit XML |
|---|---|---:|
| № 1 | 1 прошёл | 7,143 с |
| № 2 | 1 прошёл | 7,096 с |
| № 3 | 1 прошёл | 7,109 с |

`check-code.bat` вернул `CHECK OK: rfr-e2e`. Playwright MCP подтвердил кнопку Login и ссылку Register на гостевой странице. Нажатие Logout и результат в обоих контекстах проверены в трёх E2E-прогонах. Остальные тесты не запускались.

См. [итог независимого ревью](#независимое-ревью) после выполнения всех заданий.

### Регрессия после выноса имён локаторов

Локальные имена из `setName(...)` вынесены в константы соответствующих Page Objects и компонентов. Общие имена Login, Sign in и Sign up объявлены в `AuthLabel`. Сохранены значения имён, роли и параметры точного совпадения. Поиск по `ui/page` и `ui/component` подтвердил отсутствие строковых литералов и встроенных регулярных выражений в аргументах `setName(...)`.

`check-code.bat` вернул `CHECK OK: rfr-e2e`. На локальном стенде все 19 тестов из семи классов прошли без пропусков.

```powershell
.\gradlew.bat :rfr-e2e:e2e --tests '*LogoutIsolationTest' --tests '*LoginNegativeTest' --tests '*RegistrationTest' --tests '*MainPageTest' --tests '*FriendshipActionsTest' --tests '*ProfileTest' --tests '*MyTravelsMockTest'
```

## Б3. Trace второго контекста

`SessionExtension` запускает отдельную трассировку для каждого `BrowserContext` до входа через UI и сохраняет её по ключу `trace-<index>`. В `afterTestExecution` расширение останавливает трассировки и прикладывает ZIP при ошибке. Основной trace при падении тела теста завершается в `afterTestExecution`, а `afterEach` сохраняет основной trace при сбоях подготовки или очистки.

Правило 7 `rfr-test-review` дополнено двумя предложениями. В JUnit 6.1.3 Store закрывается при очистке контекста до события `executionFinished`, в котором Allure 3.0.0 записывает результат. Публикация в `afterTestExecution` выполняется до закрытия браузерного контекста, когда ошибка сценария уже доступна.

### Проверки

9 декабря 2026 года на локальном стенде прошли компиляция через `check-code.bat` и проверка skill через `quick_validate.py`. В целевом зелёном прогоне прошли 8 тестов, новых ZIP в Allure не появилось.

```powershell
.\gradlew.bat :rfr-e2e:e2e --tests '*LogoutIsolationTest' --tests '*FriendshipActionsTest' --tests '*MainPageTest'
```

Четыре временные JUnit-пробы намеренно упали. После проверки код проб убран.

| Сбой | Фактический результат |
|---|---|
| `@BeforeEach` | Один основной trace |
| `@AfterEach` | Один основной trace |
| `@Test` с двумя дополнительными контекстами | Основной trace и два отдельных вложения для сессий 1 и 2 |
| Экспорт trace при падении `@Test` | Исходный `AssertionError` остался основной ошибкой, ошибка экспорта записана как `Suppressed` |

```powershell
.\gradlew.bat :rfr-e2e:e2e --tests '*TraceBeforeEachFailureProbe' --tests '*TraceAfterEachFailureProbe' --tests '*TraceMultipleSessionsFailureProbe' --tests '*TraceExportFailureProbe'
```

### Красная проверка Б2

В `6186301` последняя проверка временно ожидала, что у Bob нет друзей. `LogoutIsolationTest.java:30` упал на `checkThatFriendsAreEmpty()` с сообщением `AssertionFailedError: Locator expected to be visible`. В результате теста Allure появились ровно два ZIP-вложения.

| Вложение | Файл в `rfr-e2e/build/allure-results` |
|---|---|
| `Playwright trace` | `d1bc2a60-2d1c-46ee-936e-049f00f5962b-attachment.zip` |
| `Playwright trace (session 1)` | `9b68fa50-3e3d-4ad8-ac33-57e91f2ab058-attachment.zip` |

```powershell
.\gradlew.bat :rfr-e2e:showTrace '-Ptrace=rfr-e2e/build/allure-results/9b68fa50-3e3d-4ad8-ac33-57e91f2ab058-attachment.zip'
```

Архив сессии открыт через `showTrace`. Снимок для PR сделан через Playwright MCP в том же локальном Trace Viewer и показывает выбор Friends и строку друга. [Скриншот шага во втором окне](b3-session-trace.png).

Реализация Б3 сохранена в `e691969`. Коммит `7444c1c`, созданный через `git revert 6186301`, восстановил правильное ожидание. Красный и контрольный прогоны выполнены одной командой. После отката один тест прошёл, новых ZIP в Allure не появилось.

```powershell
.\gradlew.bat :rfr-e2e:e2e --tests '*LogoutIsolationTest'
```

См. [итог независимого ревью](#независимое-ревью) после выполнения всех заданий.

## Задания со звёздочкой

### Гостевой контекст и экран 390×844

[GuestSessionIsolationTest](../../rfr-e2e/src/test/java/io/student/rangiffler/test/auth/GuestSessionIsolationTest.java) сначала входит в основном контексте и дожидается авторизованной страницы. Затем заново открывает стартовую страницу гостя. Приложение во втором контексте определяет состояние сессии заново, после чего тест проверяет кнопку Login и ссылку Register.

```powershell
.\gradlew.bat '-Drfr.screenWidth=390' '-Drfr.screenHeight=844' :rfr-e2e:e2e --tests '*FriendshipActionsTest.cancelledInvitationLeavesAddressee' --tests '*LogoutIsolationTest.logoutKeepsOtherContextSignedIn' --tests '*GuestSessionIsolationTest'
```

Все три теста прошли во всех трёх последовательных прогонах. Время ниже взято из JUnit XML.

| Тест | Прогон 1 | Прогон 2 | Прогон 3 |
|---|---:|---:|---:|
| Б1, отмена заявки | 7,962 с | 7,713 с | 7,807 с |
| Б2, выход в одном контексте | 8,206 с | 8,235 с | 8,260 с |
| Вход и независимый гостевой контекст | 5,962 с | 5,952 с | 5,892 с |

### План подписок

[План подписок на изменения дружбы](../plans/2026-12-09-friendship-subscriptions.md) описывает согласованное поведение People, техническое предложение агента и будущие критерии приёмки. Утечка данных и прекращение потока после истечения токена вынесены в отдельные транспортные проверки. Для сценариев восстановления описаны управляемый обрыв канала и источник пропущенных изменений.

### Проверка trace во вложенных запусках

В первом полном прогоне `:rfr-e2e:test` и `e2e` прошли, но пять ZIP от намеренно падающих вложенных тестов `SessionExtensionTest` оказались вложениями в зелёных результатах внешних проб. Поток EngineTestKit наследовал контекст Allure внешнего теста. Теперь этот поток запускается без наследования thread-local, а трассировка без активного результата Allure останавливается без экспорта.

`check-code.bat` подтвердил компиляцию. Целевой прогон `.\gradlew.bat :rfr-e2e:e2e --tests '*SessionExtensionTest'` дал 8 успешных проб и 0 новых ZIP. Контрольное падение `.\gradlew.bat :rfr-e2e:e2e --tests '*LogoutIsolationTest'` после правки по-прежнему дало два вложения. Временная проверка возвращена к рабочему виду.

Исходные 24 ZIP, включая архивы красной проверки Б3, сохранены в `rfr-e2e/build/.allure-results.20261209-140609.bak`. Пять ZIP первого полного прогона и два ZIP контрольного падения сохранены в `rfr-e2e/build/.allure-results.20261209-141203.bak`.

### Материалы для описания PR

- **Б1. Сообщение падения:** `org.opentest4j.AssertionFailedError: Locator expected to have count`, `Expected: 1`, `Received: 0`. [Полный фрагмент сообщения](#красная-проверка).
- **Б3. TraceViewer:** [снимок выбора Friends во втором контексте](b3-session-trace.png).

**Промпт по правилу владения**

> В `.claude/skills/rfr-test-review/SKILL.md` дополни правило 6 (у нас возможно оно не 6) (владение вторым контекстом) трассировкой сессии: стартует `SessionExtension` сразу после создания контекста и до входа; `Tracing` лежит в Store по ключу `trace-<index>`; останавливает и прикладывает `SessionExtension.afterTestExecution`, а не `close()` фикстуры, потому что Store закрывается после завершения теста в Allure; у зеленого теста trace не сохраняется. Одно-два предложения, стиль остальных правил.

**Ответ агента**

> Правило 7 `rfr-test-review` обновлено.

Фактический путь правила — `.agents/skills/rfr-test-review/SKILL.md`. Проверка исходников JUnit и Allure уточнила порядок. Store закрывается до `executionFinished`. Callback `afterTestExecution` позволяет остановить trace по известному результату, пока браузерный контекст открыт.

В [правило 7](../../.agents/skills/rfr-test-review/SKILL.md) добавлено следующее.

> `SessionExtension` запускает трассировку сразу после создания и настройки дополнительного контекста, до входа через UI, и хранит `Tracing` в Store под ключом `trace-<index>`. Останавливай trace в `SessionExtension.afterTestExecution` до закрытия контекста фикстурой и записи результата Allure, прикладывай ZIP только при ошибке теста.

### Итоговые проверки

| Команда | Результат |
|---|---|
| `check-code.bat` | `CHECK OK: rfr-e2e` |
| `.\gradlew.bat :rfr-e2e:test` | 75 тестов прошли, пропусков нет |
| `.\gradlew.bat e2e` | 38 тестов прошли, пропусков нет |
| `git grep -n "newContext" -- rfr-e2e/src/test/java/io/student/rangiffler/test` | Совпадений нет. Новый гостевой тест проверен отдельно, так как он ещё не в индексе Git. |

В свежем `rfr-e2e/build/allure-results` 113 записей со статусом `passed` и 0 ZIP.

### Независимое ревью

Ревьюер `test-reviewer` проверил изменения Б1–Б3, новый гостевой тест и исправление вложений Allure от базы `b3a0438`. Он использовал результаты запусков основного агента и чтение кода. Подтверждённых замечаний, требующих исправления, нет.

| Вопрос ревью Б3 | Проверка и вывод |
|---|---|
| Владелец и момент запуска | `SessionExtension.prepare` регистрирует фикстуру в Store до настройки, запускает `session.tracing()` и кладёт его под ключом параметра до `fixture.create()`. Фикстура закрывает только свой контекст. |
| Ошибка входа в `create()` | Проверено по `TestMethodTestDescriptor.execute` из JUnit 6.1.3. После сбоя в `beforeTestExecution` JUnit пропускает тело теста и вызывает `afterTestExecution`. Сохранённый trace ещё доступен. Отдельный сценарий падения именно в `create()` не запускался. |
| Неверные `@Session` и `@User` | `SessionExtension.beforeTestExecution` валидирует весь список до `newContext`. Без созданного trace остановка пропускает пустой ключ. Целевой `SessionExtensionTest` прошёл, включая проверки неверных параметров. |
| Временный файл | `BrowserTraceExtension.saveTrace` закрывает поток чтения и удаляет временный ZIP в `finally`. |
| Гипотеза о повторной остановке | Не подтвердилась. `stopStoredTrace` извлекает ключ из Store с удалением. После ранней остановки `afterEach` уже не получает тот же trace. |
| Гипотеза о потере исходной ошибки | Не подтвердилась. При сбое экспорта ошибка добавляется через `addSuppressed`. В пробе Б3 первичным остался исходный `AssertionError`. |
| Вложения вложенных проб | Дефект найден до ревью на полном прогоне и исправлен. Целевой повтор дал 0 новых ZIP, повторный красный Б2 сохранил оба вложения. |

При падении тела теста основной trace останавливается по этому сбою. Действия последующей очистки в него уже не попадут. Локальные ZIP со входом содержат данные синтетической сессии, поэтому для PR подготовлен только снимок шага Friends.
