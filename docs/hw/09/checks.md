# Проверки ДЗ 09

Команды выполнялись из корня на Windows. В таблице приведены аргументы `.\gradlew.bat`. Перед сменой выборки исходные результаты Allure сохранялись отдельно, без удаления. Для Б4 и первоначального эксперимента использовались несколько запусков. Итоговый A/B от 2 января основан на одном запуске, описанном ниже.

| Команда | Наблюдение |
| --- | --- |
| `runAll` | При запуске порты 9001 и 8081 уже заняли процессы Rangiffler. Дубликаты завершились с ошибкой. Проверки выполнены на работающих сервисах и MySQL `rfr-mysql` |
| `:rfr-e2e:test --tests '*AllureSessionFixtureTest' --tests '*AllureUserFixtureTest' --tests '*SessionExtensionTest' --tests '*SecretRedactionTest'` | Успех, в том числе проверка JSON при неудачном входе и очистке |
| `:rfr-e2e:e2e --tests '*FriendshipActionsTest.recipientSeesInvitation' --tests '*LoginNegativeTest.shouldShowBadCredentialsForUnknownUsername'` | Два успешных запуска по два теста. Проверка утечки описана в [Б2](B2.md) |
| `:rfr-e2e:e2e --tests '*FriendshipActionsTest.shouldRemoveFriendAsRequester' --tests '*MyTravelsMockTest.countryFilterNarrowsFeedUntilReset' --tests '*FriendshipActionsTest.recipientSeesInvitation'` | 2 ожидаемых падения из 3, ошибка SQL и неверный размер ленты |
| `:rfr-e2e:test --tests '*FriendshipActionsTest.shouldAcceptInvitation' -Drfr.standCheck=false` | 1 ожидаемый сбой при выключенном Vite. После него в `rfr-gql-client` выполнено `npm run dev -- --host localhost` |
| `:rfr-e2e:allureReport` | Успех, [разбор трёх падений](B4.md). Скриншоты сняты через Playwright MCP |
| `:rfr-e2e:e2e --tests '*MainPageTest' --tests '*MyTravelsVisualTest$Light.cardMatchesBaseline' --tests '*MyTravelsMockTest.cardMatchesAriaSnapshot' --tests '*LoginNegativeTest' --tests '*GuestSessionIsolationTest' --tests '*ProfileTest'` | Ещё 16 тестов, 2 запланированных падения. Суммарно 5 из 20 для первого эксперимента, исключённого из итоговой оценки |
| `:rfr-e2e:allureReport --offline` | Успех, собрана первоначальная выборка |
| `:rfr-e2e:test` | 87 прошли, пропусков нет. Набор включает интеграционные проверки с БД |
| `e2e` до включения теста фото | Успех, 87 прошли и 1 исходный пропуск |
| `:rfr-e2e:e2e --tests '*PhotoDeletionTest'` | Два ожидаемых падения. В первом после перезагрузки виден Амстердам. Во втором искусственно проверено отсутствие Парижа (`bbccbd4`, откат `d592899`) |
| `:rfr-e2e:allureReport --offline` до правила | Подтверждён внешний ID JUnit и исходная категория Product errors |

Проверка Java через `check-code.bat` компилирует `:rfr-e2e:compileTestJava`. В Gradle были предупреждения AspectJ об устаревшем `Unsafe` и предупреждения о совместимости с Gradle 10.

Для проверки плагина выполнено `.\rfr-e2e\build\allure\node\node.exe --test rfr-e2e/failures-plugin.test.mjs`. Проверка категорий прошла. Первая версия проверки resolutions дала 7 новых падений вместо 6, поскольку Allure читает правила из первого аргумента `resolveConfig`. После исправления тест прошёл. В отдельной проверке `getResolutionByRules` на двух реальных JSON с тестовым идентификатором issue вернул `issue` для Амстердама и не нашёл правила для Парижа.

Обе точки входа skill прошли `quick_validate.py`. История первой серии измерений сохранена в коммите `03fbc58`.

### Итог после включения проверки удаления

`.\gradlew.bat e2e` завершился с кодом 1. Из 88 тестов прошли 87, упал только `PhotoDeletionTest.deletedPhotoStaysRemovedAfterReload` в проверке отсутствия Амстердама. Пропущенных тестов нет. При разборе 214 JSON подтверждены 12 пар фикстур с одним дочерним результатом каждая. В 6 сценариях `FriendshipActionsTest` открытие сессии содержало по 5 шагов.

Поиск из [Б2](B2.md) завершился с кодом 1 без совпадений. Все 170 параметров паролей в результатах и 22 в контейнерах имели режим `masked` и значение `******`. Файлы ZIP при поиске не распаковывались.

### Повторная проверка с issue #13

После первого ревью `AllureSessionFixtureTest` воспроизвёл утечку в диагностике результата. После исправления прошли `.\gradlew.bat :rfr-e2e:test --tests '*AllureSessionFixtureTest' --tests '*AllureUserFixtureTest' --tests '*SecretRedactionTest'` и полный `.\gradlew.bat :rfr-e2e:test`. У прерванного запуска E2E в XML было 88 тестов, а при возобновлении работы в каталоге Allure оказалось 74 результата. Причина расхождения не установлена. Для итоговой сверки использован отдельный полный запуск.

| Проверка | Результат |
| --- | --- |
| `.\rfr-e2e\build\allure\node\node.exe --test rfr-e2e/failures-plugin.test.mjs` | 1 из 1. Синтетическая задача 42, контроль другого метода и другой карточки |
| `.\gradlew.bat e2e` | Код 1, 87 из 88 прошли, только [#13](https://github.com/VadimTolstov/rfr/issues/13) на строке 34 PhotoDeletionTest |
| `.\gradlew.bat :rfr-e2e:allureReport --offline` | После предоставления доступа к кэшу Gradle сборка успешна. В сводке 0 новых из 88, 1 известная. В `build/known-issues.json` один номер 13 |
| Разбор JSON через Node и поиск из Б2 | 214 JSON, 88 результатов, 12 пар открытия и закрытия с одним владельцем, 170 + 22 замаскированных параметра, поиск без совпадений |
| `AllureReport` с той же конфигурацией для сохранённого результата Парижа | 1 новое падение из 1, категория Product errors, массив resolutionIssues пуст |
| Playwright в локальном Chromium | В карточке Амстердама есть вкладка Resolutions с номером 13 и типом github. В карточке Парижа такой вкладки нет |

### Повторный A/B от 2 января 2027

Ветка `hw-9`, исходный коммит `03fbc58`. Один временный коммит `72f872a` внес четыре изменения. В группе из 24 тестов они вызвали пять новых падений. Шестой сбой воспроизводит #13. Каталог предыдущего прогона сохранён отдельно до запуска.

```powershell
.\check-code.bat
.\gradlew.bat :rfr-e2e:e2e --offline --tests '*MainPageTest' --tests '*MyTravelsVisualTest$Light.cardMatchesBaseline' --tests '*PhotoDeletionTest' --tests '*FriendshipActionsTest' --tests '*LoginNegativeTest' --tests '*ProfileTest' --tests '*MyTravelsMockTest.cardMatchesAriaSnapshot' --tests '*MyTravelsMockTest.countryFilterNarrowsFeedUntilReset' --tests '*GuestSessionIsolationTest'
.\gradlew.bat :rfr-e2e:allureReport --offline --rerun
git revert --no-edit 72f872a
git diff --exit-code 03fbc58 c8e0fa0
```

- Компиляция успешна. E2E вернул код 1. В XML и Allure совпадают шесть неуспешных тестов, остальные 18 прошли. Пропусков нет.
- Сборка отчёта успешна. В сводке пять новых падений и одна известная проблема. Оба падения в категории data образовали одну группу.
- Откат `c8e0fa0` восстановил исходное дерево. Код возврата сравнения 0.
- Команда `.\rfr-e2e\build\allure\node\node.exe --test rfr-e2e/failures-plugin.test.mjs` до правки плагина выявила объединение трёх ошибок двух разных колонок. После правки прошла 1 проверка из 1. В разделе data получились группы из двух и одного сбоя с именами колонок и отдельная ошибка без вложенной причины.
- Повторная сборка отчёта той же командой на исходных JSON изменила только заголовок группы data. Для A, B и A4 проверено совпадение SHA-256 всех 59 JSON. Подробнее в [методике](benchmark.md) и [ответах](answers.md).
- Два раунда независимого ревью `test-reviewer`. В первом проверены изоляция поломок и XML, во втором — откат и изменение плагина. По замечанию второго раунда в README уточнены допустимые символы идентификатора колонки. Ревьюер сам тесты не запускал.
