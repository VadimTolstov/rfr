# Скриншоты профиля

В `ProfileVisualTest` классы Light и Dark выбирают тему через `@Theme`. Общая последовательность входа и проверок находится в `ProfileVisualSteps`.

Пользователь входит через UI с уникальными данными. Гостевая страница тоже выполняет GetUser и получает ответ без профиля. При ранней регистрации подмены обе проверки завершились с `No values matched the JSON path`. Теперь после открытия формы входа регистрируется замена только `$.data.user.username` на `travel_reader`. Остальные поля возвращает стенд.

На 390×844 высота main в браузере составила 100 px при высоте формы около 769 px. Поэтому снимок охватывает форму внутри main целиком. Проверяются значение Username, страна и готовность флага. При съёмке скрывается фиксированная шапка, отключаются анимации и курсор.

| Chromium на Windows | Светлая | Тёмная |
|---|---|---|
| 1920x1080 | [profile-light](../../../rfr-e2e/src/test/resources/screenshots/windows/chromium/1920x1080/profile-light.png) | [profile-dark](../../../rfr-e2e/src/test/resources/screenshots/windows/chromium/1920x1080/profile-dark.png) |
| 390x844 | [profile-light](../../../rfr-e2e/src/test/resources/screenshots/windows/chromium/390x844/profile-light.png) | [profile-dark](../../../rfr-e2e/src/test/resources/screenshots/windows/chromium/390x844/profile-dark.png) |

Все четыре PNG просмотрены. На широком экране аватар слева от формы, на узком над ней. Видны все поля, флаг, кнопки Reset и Save. При записи эталонов пропуск означает создание файла. Для сравнения повторяют обе команды без `--system-prop=rfr.updateScreenshots=true`.

```powershell
.\gradlew.bat --system-prop=rfr.updateScreenshots=true :rfr-e2e:e2e --tests '*ProfileVisualTest*'
.\gradlew.bat --system-prop=rfr.screenWidth=390 --system-prop=rfr.screenHeight=844 --system-prop=rfr.updateScreenshots=true :rfr-e2e:e2e --tests '*ProfileVisualTest*'
```
