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

Независимое ревью отложено до отдельной команды после выполнения всех заданий.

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

Независимое ревью отложено до отдельной команды после выполнения всех заданий.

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

Независимое ревью отложено до отдельной команды.
