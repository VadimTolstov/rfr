# AGENTS.md — Rangiffler

> Контекст для AI-агентов и новых участников проекта.

---

## 0. Обязательное независимое ревью автотестов

После создания или изменения автотестов, Page Objects, компонентов, API-клиентов, фикстур, JUnit Extensions, конфигурации и других частей тестовой инфраструктуры основной агент обязан:

1. Завершить реализацию изменений в разрешённых границах задачи.
2. Выполнить необходимые разрешённые проверки согласно глобальным и проектным правилам. Если запуск тестов не разрешён, провести проверку по коду и указать ограничение.
3. Запустить отдельного субагента `test-reviewer` для независимого ревью целевого diff текущей задачи. Передать цель, базу сравнения, относящиеся к задаче изменения (включая новые файлы), список затронутых файлов, применимые правила, результаты и разрешения проверок, чужие изменения и согласованные остаточные риски. Не изменять проверяемые файлы до получения результата ревью.
4. Дождаться результата работы `test-reviewer` и проанализировать замечания. Проверить их обоснованность, не исправлять код вслепую.
5. Исправить подтверждённые нарушения в рамках задачи, не ослабляя действующие правила. После существенных исправлений повторить независимое ревью исправленных замечаний и затронутых ими контрактов; передать предыдущие замечания и изменения после последнего ревью.
6. Ограничить цикл тремя раундами независимого ревью (первый и не более двух повторных). Если после третьего раунда остаются замечания, требующие исправления, остановиться и сообщить пользователю о них. Не считать код прошедшим ревью при наличии нерешённых замечаний.
7. В итоговом ответе указать, был ли действительно запущен `test-reviewer`, результаты его ревью, исправленные и оставшиеся замечания, выполненные и невыполненные проверки.

Перед реализацией установи границы текущей задачи и состояние относящихся к ней файлов; при наличии накопленных незакоммиченных изменений выделяй изменения текущей задачи по исходному состоянию и конкретным участкам diff, а не только по списку файлов или `git diff HEAD`. Учитывай staged, unstaged и относящиеся к задаче untracked-файлы. Не создавай коммиты или stash ради ревью. Передавай краткий контекст вместо всей истории. Не повторяй аудит завершённых этапов без влияния на текущие контракты; полный аудит выполняй по отдельному явному запросу. Если границы нельзя достоверно установить, сообщи об этом, не объявляй чужие изменения новыми.

Запрещено подменять независимое ревью самостоятельной проверкой основного агента. Если запуск `test-reviewer` невозможен, явно сообщить об этом пользователю и не заявлять, что независимое ревью выполнено.

Это требование относится только к основному агенту, реализующему изменения. Субагент `test-reviewer` работает только в режиме ревью: не меняет файлы и не запускает других субагентов, включая самого себя. Для консультаций и задач без изменений тестового кода или тестовой инфраструктуры обязательный запуск не требуется; явный запрос пользователя на ревью выполняется отдельно.

---

## 1. Структура проекта

Проект — **мультипроект Gradle** с тремя подпроектами (`rfr-api`, `rfr-auth`, `rfr-e2e`) и отдельной React SPA (`rfr-gql-client`).

```
rfr/
├── rfr-api/          # Spring Boot GraphQL API (port 8081)
├── rfr-auth/         # Spring Boot OAuth2 Authorization Server (port 9001)
├── rfr-e2e/          # E2E-тесты (JUnit 6 + Playwright Java)
└── rfr-gql-client/   # React/TypeScript SPA (Vite + MUI, port 3001)
```

> 💡 **Модульные инструкции:**
> - `rfr-auth/AGENTS.md` — OAuth Server, токены, CSRF
> - `rfr-api/AGENTS.md` — GraphQL API, что mock, а что реально
> - `rfr-e2e/AGENTS.md` — E2E-тесты, Page Objects, фикстуры
> - `rfr-gql-client/AGENTS.md` — React SPA, Apollo, MUI
>
> При работе в модуле **обязательно** читай соответствующий файл.

### rfr-api (GraphQL API)
- **Пакет:** `io.student.rangiffler`
- **Технологии:** Spring Boot 4.1.1, DGS codegen, Spring GraphQL, Spring Data JPA, Flyway, Lombok, MySQL 8
- **Структура:**
    - `config/` — конфигурации (GraphQlExceptionResolver, CorsCustomizer)
    - `controller/` — GraphQL-контроллеры (User, Country, Feed, Photo)
    - `data/entity/` — JPA-сущности (User, Country, Friendship)
    - `data/repository/` — Spring Data репозитории
    - `service/api/` — бизнес-логика (UserService, CountryService)
    - `service/mock/` — мок-данные для Feed
    - `exception/` — пользовательские исключения
    - `util/` — утилиты (BytesAsString, GqlQueryPaginationAndSort)
- **Schema:** `src/main/resources/graphql/query.graphqls`
- **DB migration:** `src/main/resources/db/migration/rangiffler-api/`
- **База данных:** MySQL `rangiffler-api` (localhost:3306)

### rfr-auth (OAuth2 Authorization Server)
- **Пакет:** `io.student.rangiffler`
- **Технологии:** Spring Boot 4.1.1, OAuth2 Authorization Server, Thymeleaf, Spring Data JPA, Flyway, Lombok, MySQL 8
- **Структура:**
    - `config/` — Security, AccessTokenCustomizer, ThemeCookieFilter
    - `controller/` — Login, Register, CustomError
    - `data/` — UserEntity, AuthorityEntity, UserRepository
    - `model/` — RegistrationForm
    - `service/` — UserService, DatabaseUserDetailsService, GlobalExceptionHandler
    - `validation/` — кастомные валидаторы (EqualPasswords, NoWhitespace)
- **Темплейты:** `src/main/resources/templates/{login,register,error}.html`
- **Статика:** шрифты, изображения, CSS
- **DB migration:** `src/main/resources/db/migration/rangiffler-auth/`
- **База данных:** MySQL `rangiffler-auth` (localhost:3306)

### rfr-e2e (E2E-тесты)
- **Пакет:** `io.student.rangiffler`
- **Технологии:** JUnit Jupiter 6.1.3, Playwright Java 1.63.0, Allure 3, AspectJ
- **Конфигурация параллелизма:** `src/test/resources/junit-platform.properties`
    - Параллельное выполнение классов и методов, параллелизм = 3

### rfr-gql-client (Frontend)
- **Технологии:** React 19, TypeScript 6, Vite 8, MUI 9, Apollo Client 4, React Router 8
- **Структура:**
    - `src/api/` — GraphQL-клиент (Apollo)
    - `src/pages/` — страницы приложения
    - `src/components/` — переиспользуемые компоненты
    - `src/context/` — React Context
    - `src/hooks/` — кастомные хуки
    - `src/types/` — TypeScript-типы
    - `src/utils/` — утилиты
    - `src/assets/` — статика
- **ESLint:** flat config, strict mode, no unused locals/params

---

## 2. Порты сервисов

| Сервис | Порт |
|--------|------|
| Frontend (Vite) | **3001** |
| rfr-api (GraphQL) | **8081** |
| rfr-auth (OAuth2) | **9001** |
| MySQL | **3306** |

---

## 3. Команды сборки, запуска, тестов

### Gradle (Java-модули: rfr-api, rfr-auth, rfr-e2e)

```bash
# Сборка всего проекта
./gradlew build

# Сборка конкретного модуля
./gradlew :rfr-api:build
./gradlew :rfr-auth:build

# запустить auth + api параллельно
./gradlew runAll        
            
# тесты модуля без UI по умолчанию
./gradlew :rfr-e2e:test

# UI E2E: ожидание стенда, проверка миграций, запуск тестов с тегом ui
./gradlew e2e
```

### npm (rfr-gql-client)

```bash
cd rfr-gql-client

# Установка зависимостей
npm install

# Режим разработки (port 3001)
npm run dev

# Сборка продакшн-бандла
npm run build

# Линтинг
npm run lint

# Превью собранного бандла
npm run preview
```

### Docker (MySQL)

```bash
# Поднять MySQL (если ещё не поднят)
docker compose up -d --wait

# Остановить (данные в volume сохраняются)
docker compose down
```

---

## 4. Формат веток

Наблюдение по git-истории:

| Префикс | Назначение | Пример |
|---------|------------|--------|
| `hw/` | Домашние задания | `hw/01-profile-tests` |
| `vN/` | Версии уроков | `v3/l01-first-e2e` |
| `feature/` | Новые фичи (фронтенд) | `feat/user-friends` |
| `master` | Основная ветка | `master` |

Имя ветки: `hw/N-имя` для домашних заданий, `feature/описание` для фич.

---

## 5. Формат коммитов

История показывает два стиля:

### С префиксом (Conventional Commits)
```
type: описание
```

Типы:
- `feat:` — новая функциональность
- `fix:` — исправление бага
- `build:` — изменения сборки/зависимостей
- `docs:` — документация
- `change:` — изменение языка/стиля

Примеры:
```
feat: redesign UI, add country filter and single-row friendship model
build: upgrade frontend dependencies to latest versions
docs: actualize README for current backend, frontend and e2e stack
fix: resolve audit defects in friendship, GraphQL contracts and frontend
```

### Без префикса
```
Описание действия
```

Примеры:
```
Use access_token instead id_token. Update README
Resize map component
Change language
```

### Merge-коммиты
```
Merge pull request #N from branch-name
```

### Рекомендуемый формат
```
type: краткое описание на английском (Imperative mood)

Детали (опционально)
```

---

## 6. Зависимости и версии

| Компонент | Версия |
|-----------|--------|
| Java | 25 |
| Gradle | 9.7.1 |
| Spring Boot | 4.1.1 |
| JUnit Jupiter | 6.1.3 |
| Playwright | 1.63.0 |
| Allure | 3.0.0 (Java), 3.17.0 (report) |
| AspectJ | 1.9.25.1 |
| Lombok | 1.18.48 |
| MySQL Server (в Compose) | 8.4.7 |
| MySQL Connector/J (JDBC-драйвер) | 8.0.33 |
| Flyway | 13.7.0 |
| React | 19.3.0 |
| TypeScript | ~6.0.3 |
| Vite | 8.3.0 |
| MUI | 9.4.0 |
| Apollo Client | 4.3.0 |

---

## 7. Локальная настройка

### Подъём MySQL (безопасно)

```bash
# удаляет только rfr-mysql, данные в volume сохраняются
bash localenv.sh   
```

Или вручную: `docker compose up -d --wait`

### Запуск сервисов (в порядке важности)

```bash
./gradlew runAll   # поднимает rfr-auth и rfr-api параллельно
cd rfr-gql-client && npm run dev   # фронт на :3001
```

## 8. Запрещено

### Удаление файлов
- **Не удаляй файлы никаким способом.** Ни `rm`, ни `unlink`, ни `find -delete`, ни `git rm`, ни `rd /s /q`, ни `del /f`, ни `Remove-Item`, ни `mv file NUL`.
- Единственный разрешённый способ: переименовать в `.<имя>.<timestamp>.bak` (например, `mv file.txt .file.txt.20231102.bak`) и сообщить мне, что можно удалить позже.
- `mv` внутри проекта разрешён. `mv` за пределы проекта (в `/dev/null`, `NUL`, `C:\Windows\Temp`) — запрещён.

### Публикация изменений
- **Не отправляй код в удалённый репозиторий никаким способом.** Ни `git push` (с любыми флагами: `--force`, `-u`, `origin branch`), ни `git -C . push`, ни `git -C D:/path push`.
- Не используй `gh pr create`, `git send-email`, `git request-pull`.
- Единственный разрешённый способ публикации: я сам нажимаю `git push` в терминале или кнопку в IDE.

### Конфигурация и запреты
- **Не запускать `ports.sh`** — он убивает процессы на портах 3001/8081/9001/3306.
- **Не трогать `application.yml`, `build.gradle`, `compose.yaml` без явной просьбы.**
- **Не менять файлы вне `rfr-e2e/` при работе над тестами** (auth/api/frontend — чужая зона).
- **Не делать `git commit` без явной просьбы.**
- **При сомнениях — спрашивать, не догадываться.**

---

## 9. Язык общения

- **Общайся со мной исключительно на русском языке.**
- Код, названия переменных и классов, пути к файлам, команды терминала, логи и сообщения коммитов оставляй на английском (как принято в проекте).

---

## 10. Автоматическая проверка (Feedback Loop)
Проектный `PostToolUse` хук автоматически запускает `check-code.bat` после `apply_patch`, если патч меняет файл Java, TS или TSX. Хук должен быть просмотрен и доверен в Codex; для изменений через IDE или другие инструменты запусти `check-code.bat` вручную. Скрипт сам определит, какой модуль скомпилировать.

Правила цикла:
- Если скрипт упал — прочитай ошибку, исправь код, запусти снова.
- **Максимум 3 итерации.** Если после 3 попыток ошибка сохраняется — остановись и напиши мне: "STUCK: ошибка не исправляется автоматически, нужна помощь. Ошибка: <текст>".
- **Если одна и та же ошибка повторяется 2 раза подряд** — не пытайся исправить её тем же способом. Напиши мне: "LOOP DETECTED: <текст ошибки>" и остановись.
- **Запрещено** «обходить» ошибку: комментировать код, ставить `// TODO`, удалять методы, менять `build.gradle`.

Пример работы петли: `docs/hw4/hooks-java.log`, `docs/hw4/hooks-tsx.log`.

## 11. Версии модулей и хуки Codex

Для изменённых `rfr-api`, `rfr-auth` и `rfr-gql-client` поднимай минорную версию один раз за PR по правилам модуля. Проверяй изменения от общего предка HEAD и основной ветки. Учитывай коммиты, индекс, рабочее дерево и новые неигнорируемые файлы. Если версия уже поднята, повторно её не меняй. Для `rfr-e2e` это правило не действует.

В `.codex/hooks.json` зарегистрирован `Stop` со скриптом `.codex/hooks/version-bump.ps1`. Он только читает данные. База определяется по `origin/HEAD`, при отсутствии ссылки используется локальный `master`. При проблеме Codex получает одно продолжение. При повторном срабатывании в том же ходе хук выводит предупреждение. Сообщи о нерешённых нарушениях. Хук не разрешает правки вне задачи, изменение `build.gradle` без явного запроса или запуск тестов.

После изменения хуков проверь их определения и доверие через `/hooks` в Codex CLI. Ручной запуск скрипта не подтверждает автоматический вызов.
