## Запуск
Нужны `rfr-auth` (`9001`), `rfr-api` (`8081`); фронт работает на `3001`.

```bash
cd rfr-gql-client
npm ci
npm run dev
```

## Интеграционные контракты
- Порт `3001` используется в OAuth redirect URI; не меняй его отдельно.
- В `rfr-api` отправляй только `access_token`, не `id_token`.
- Ответ Apollo mutation и snackbar не доказывают сохранение: проверь независимым чтением.
- Маршруты: `/` (Login/Register), `/my-travels`, `/people`, `/profile` (protected).
- Каждая GraphQL-операция — отдельный хук в `src/hooks` с постоянным `operationName`.

## Версия

При изменениях модуля поднимай минорную версию один раз за PR относительно точки ответвления от основной ветки (`X.Y.Z` → `X.(Y+1).0`). Повысь версию в `package.json` и синхронизируй версию корневого пакета в `package-lock.json`. Проверку выполняет хук Codex `Stop` из `.codex/hooks/version-bump.ps1`. См. раздел «Версия» в README модуля.
