# Почему браузер с DARK показал светлую ленту

Эксперимент повторён после Б1. В `lesson-8` и в текущей ветке совпадают исходные настройки `BrowserOptions`, `main.tsx` и `theme.tsx`. Для повтора я временно заменил `ColorScheme.LIGHT` на `ColorScheme.DARK` и запустил сценарий без `@Theme` в новом контексте Chromium. После загрузки четырёх карточек снял ленту и прочитал состояние страницы. Временные изменения убраны, эталоны Б2 не перезаписывались.

```powershell
.\gradlew.bat :rfr-e2e:e2e --tests '*MyTravelsMockTest.onlyMyTravelsShowsOwnPhotos'
```

| Измерение | Значение |
|---|---|
| `matchMedia('(prefers-color-scheme: dark)').matches` | `true` |
| `localStorage.getItem('mui-mode')` | `null` |
| Класс корневого элемента | `light` |
| Вычисленный фон body | `rgb(244, 246, 245)` |

![Светлая лента при тёмном системном предпочтении](images/dark-browser-light-app.png)

Playwright передал браузеру тёмное системное предпочтение. [MUI использует локальное хранилище для выбора режима](https://mui.com/material-ui/customization/dark-mode/#storage-manager). Если сохранённого выбора нет, [режим задаёт defaultMode](https://mui.com/material-ui/customization/dark-mode/#setting-the-default-mode). В [main.tsx](../../../rfr-gql-client/src/main.tsx#L12) явно задан `light`. Системное предпочтение определяло бы цвет при `system`. В [MenuAppBar](../../../rfr-gql-client/src/components/MenuAppBar/index.tsx#L34) переключатель через `useColorScheme` меняет выбор MUI.

Поэтому Б1 устанавливает `mui-mode` до выполнения приложения и отдельно согласует эмуляцию браузера. Первую отрисовку не приходится исправлять кликом.
