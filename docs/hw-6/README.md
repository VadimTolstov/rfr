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
