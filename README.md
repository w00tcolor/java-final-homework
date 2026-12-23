# Media Portal CMS

Бэкенд системы управления контентом для мультиформатного медиапортала. Приложение предоставляет REST API
для статей, видео и подкастов с эпизодами, хранит данные в PostgreSQL и запускается в Docker одной командой.

**Стек:** Java 21, Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Bean Validation), Hibernate 7,
PostgreSQL 17, Flyway, springdoc-openapi (Swagger UI), Docker Compose, JUnit, Mockito, Testcontainers.

## Содержание

- [Требования к окружению](#требования-к-окружению)
- [Запуск](#запуск)
- [Адреса](#адреса)
- [Остановка](#остановка)
- [Настройка](#настройка)
- [API](#api)
- [Демонстрационный сценарий](#демонстрационный-сценарий)
- [Postman-коллекция](#postman-коллекция)
- [Тесты](#тесты)
- [Локальная разработка](#локальная-разработка)
- [База данных](#база-данных)
- [Структура проекта](#структура-проекта)

## Требования к окружению

| Для чего | Что нужно |
|---|---|
| Запуск приложения | Docker Engine 24+ (или Docker Desktop) с Docker Compose v2 (команда `docker compose`) |
| Запуск тестов и разработка | JDK 21+ и запущенный Docker (интеграционные тесты поднимают PostgreSQL через Testcontainers) |
| Демонстрация (необязательно) | Postman или `curl` |

Устанавливать Maven не нужно: в репозитории есть Maven Wrapper (`mvnw`, `mvnw.cmd`).

По умолчанию заняты порты **8080** (приложение) и **5432** (PostgreSQL). Их можно изменить, см. [Настройка](#настройка).

## Запуск

```bash
git clone https://github.com/w00tcolor/java-final-homework.git
cd java-final-homework
docker compose up -d --build
```

Команда собирает образ приложения, запускает PostgreSQL и приложение. Приложение стартует, когда база
готова (healthcheck), и при запуске применяет миграции Flyway, поэтому работает на пустой базе.
Первая сборка занимает несколько минут: скачиваются Maven и зависимости.

Проверить, что всё запустилось:

```bash
docker compose ps              # postgres — healthy, app — running
docker compose logs -f app     # дождаться строки "Started MediaPortalApplication"
```

## Адреса

| Что | Адрес |
|---|---|
| REST API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| PostgreSQL | `localhost:5432`, база `media_portal`, пользователь и пароль `media_portal` |

## Остановка

```bash
docker compose stop      # остановить контейнеры, не удаляя их
docker compose down      # удалить контейнеры; данные БД сохраняются в томе postgres-data
docker compose down -v   # удалить контейнеры и данные БД (следующий запуск — на пустой базе)
```

## Настройка

Параметры задаются переменными окружения или файлом `.env` рядом с `docker-compose.yml`
(файл `.env` не попадает в репозиторий).

| Переменная | По умолчанию | Назначение |
|---|---|---|
| `DB_NAME` | `media_portal` | Имя базы данных |
| `DB_USERNAME` | `media_portal` | Пользователь БД |
| `DB_PASSWORD` | `media_portal` | Пароль БД |
| `APP_HOST_PORT` | `8080` | Порт приложения на хосте |
| `POSTGRES_HOST_PORT` | `5432` | Порт PostgreSQL на хосте |

Пример `.env`, если порты 8080 и 5432 уже заняты:

```dotenv
APP_HOST_PORT=9090
POSTGRES_HOST_PORT=15432
```

## API

Все запросы и ответы — в формате JSON. Полное описание с моделями и примерами — в Swagger UI.

| Метод | Путь | Описание | Успех |
|---|---|---|---|
| `GET` | `/api/articles` | Список статей (сначала новые) | 200 |
| `POST` | `/api/articles` | Создать статью | 201 |
| `GET` | `/api/articles/{id}` | Получить статью | 200 |
| `PUT` | `/api/articles/{id}` | Обновить статью | 200 |
| `DELETE` | `/api/articles/{id}` | Удалить статью | 204 |
| `GET` | `/api/videos` | Список видео | 200 |
| `POST` | `/api/videos` | Создать видео | 201 |
| `GET` | `/api/videos/{id}` | Получить видео | 200 |
| `PUT` | `/api/videos/{id}` | Обновить видео | 200 |
| `DELETE` | `/api/videos/{id}` | Удалить видео | 204 |
| `GET` | `/api/podcasts` | Список подкастов с эпизодами | 200 |
| `POST` | `/api/podcasts` | Создать подкаст (можно сразу с эпизодами) | 201 |
| `GET` | `/api/podcasts/{id}` | Получить подкаст с эпизодами | 200 |
| `PUT` | `/api/podcasts/{id}` | Изменить заголовок подкаста | 200 |
| `DELETE` | `/api/podcasts/{id}` | Удалить подкаст вместе с эпизодами | 204 |
| `GET` | `/api/podcasts/{podcastId}/episodes` | Список эпизодов подкаста | 200 |
| `POST` | `/api/podcasts/{podcastId}/episodes` | Добавить эпизод | 201 |
| `GET` | `/api/podcasts/{podcastId}/episodes/{episodeId}` | Получить эпизод | 200 |
| `PUT` | `/api/podcasts/{podcastId}/episodes/{episodeId}` | Обновить эпизод | 200 |
| `DELETE` | `/api/podcasts/{podcastId}/episodes/{episodeId}` | Удалить эпизод | 204 |

При создании (`201 Created`) в заголовке `Location` возвращается адрес нового объекта.

### Модели

| Сущность | Поля запроса | Правила |
|---|---|---|
| Статья | `title`, `content`, `author`, `publishedAt` | `title`, `content`, `author` обязательны. `publishedAt` (ISO-8601) необязателен: при создании по умолчанию — текущее время, при обновлении сохраняется прежняя дата |
| Видео | `title`, `url`, `durationSeconds` | Все поля обязательны; `url` — корректный URL; длительность в секундах > 0 |
| Подкаст | `title`, `episodes` | `title` обязателен; `episodes` необязателен, номера эпизодов в нём не должны повторяться. `PUT` меняет только `title` |
| Эпизод | `number`, `title`, `audioUrl`, `durationSeconds` | Все поля обязательны; `number` > 0 и уникален в пределах подкаста; `audioUrl` — корректный URL; длительность > 0 |

### Ошибки

Все ошибки возвращаются в одном формате:

```json
{
  "timestamp": "2026-12-01T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/articles",
  "fieldErrors": [
    { "field": "content", "message": "must not be blank" },
    { "field": "title", "message": "must not be blank" }
  ]
}
```

| Статус | Когда |
|---|---|
| 400 Bad Request | Ошибки валидации (перечислены в `fieldErrors`), некорректный JSON, нечисловой `id` |
| 404 Not Found | Объект не найден (в том числе эпизод из другого подкаста) или неизвестный адрес |
| 405 Method Not Allowed | HTTP-метод не поддерживается эндпоинтом |
| 409 Conflict | Номер эпизода уже занят в этом подкасте |
| 415 Unsupported Media Type | Тело запроса передано не в JSON |
| 500 Internal Server Error | Непредвиденная ошибка; подробности пишутся только в лог |

## Демонстрационный сценарий

Сценарий показывает CRUD всех типов контента, валидацию, обработку ошибок и связь подкаста с эпизодами.
Его можно пройти тремя способами:

- **Swagger UI** — откройте http://localhost:8080/swagger-ui.html, выберите эндпоинт, нажмите
  **Try it out** и **Execute**. Примеры тел запросов уже заполнены.
- **Postman** — запустите коллекцию целиком (см. [Postman-коллекция](#postman-коллекция)); она повторяет этот
  сценарий и сама проверяет ответы.
- **curl** — команды ниже. Они рассчитаны на bash (Linux, macOS, Git Bash в Windows).

Идентификаторы в командах указаны для пустой базы. Чтобы начать с чистого состояния:

```bash
docker compose down -v && docker compose up -d --build
```

**1. Создать статью без даты публикации — будет подставлено текущее время.**

```bash
curl -i -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -d '{"title": "What is new in Spring Boot 4", "content": "A short overview of the release.", "author": "Jane Doe"}'
```

Ответ `201 Created`, заголовок `Location: http://localhost:8080/api/articles/1`, в теле — статья с `id` 1
и заполненным `publishedAt`.

**2. Обновить статью и получить список статей.**

```bash
curl -X PUT http://localhost:8080/api/articles/1 \
  -H "Content-Type: application/json" \
  -d '{"title": "Spring Boot 4 overview", "content": "Updated text.", "author": "Jane Doe"}'

curl http://localhost:8080/api/articles
```

`PUT` возвращает `200 OK` с новыми полями, дата публикации сохраняется. Список содержит обновлённую статью.

**3. Ошибка валидации — пустой заголовок и нет текста.**

```bash
curl -i -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -d '{"title": "", "author": "Jane Doe"}'
```

Ответ `400 Bad Request` в едином формате, в `fieldErrors` — поля `content` и `title`.

**4. Запрос несуществующего объекта.**

```bash
curl -i http://localhost:8080/api/articles/999
```

Ответ `404 Not Found` с сообщением `Article with id 999 not found`.

**5. Создать и удалить видео.**

```bash
curl -X POST http://localhost:8080/api/videos \
  -H "Content-Type: application/json" \
  -d '{"title": "Spring Boot in 10 minutes", "url": "https://cdn.example.com/videos/intro.mp4", "durationSeconds": 600}'

curl -i -X DELETE http://localhost:8080/api/videos/1
```

Создание возвращает `201 Created`, удаление — `204 No Content`.

**6. Создать подкаст сразу с двумя эпизодами.**

```bash
curl -X POST http://localhost:8080/api/podcasts \
  -H "Content-Type: application/json" \
  -d '{
        "title": "Backend Talks",
        "episodes": [
          {"number": 1, "title": "Pilot", "audioUrl": "https://cdn.example.com/audio/1.mp3", "durationSeconds": 1800},
          {"number": 2, "title": "Databases", "audioUrl": "https://cdn.example.com/audio/2.mp3", "durationSeconds": 2400}
        ]
      }'
```

Ответ `201 Created`: подкаст с `id` 1 и эпизодами с `id` 1 и 2, отсортированными по номеру.

**7. Добавить эпизод и попробовать занять существующий номер.**

```bash
curl -X POST http://localhost:8080/api/podcasts/1/episodes \
  -H "Content-Type: application/json" \
  -d '{"number": 3, "title": "Testing", "audioUrl": "https://cdn.example.com/audio/3.mp3", "durationSeconds": 2700}'

curl -i -X POST http://localhost:8080/api/podcasts/1/episodes \
  -H "Content-Type: application/json" \
  -d '{"number": 1, "title": "Duplicate", "audioUrl": "https://cdn.example.com/audio/x.mp3", "durationSeconds": 60}'
```

Первый запрос — `201 Created` (эпизод с `id` 3). Второй — `409 Conflict`:
`Podcast with id 1 already has an episode with number 1`.

**8. Удалить эпизод и посмотреть подкаст.**

```bash
curl -i -X DELETE http://localhost:8080/api/podcasts/1/episodes/3
curl http://localhost:8080/api/podcasts/1
```

Удаление — `204 No Content`; у подкаста снова два эпизода.

**9. Удалить подкаст — эпизоды удаляются вместе с ним.**

```bash
curl -i -X DELETE http://localhost:8080/api/podcasts/1
curl -i http://localhost:8080/api/podcasts/1/episodes
```

Удаление — `204 No Content`, запрос эпизодов — `404 Not Found`.

**10. Данные хранятся в PostgreSQL и переживают перезапуск приложения.**

```bash
docker compose restart app
curl http://localhost:8080/api/articles
```

После перезапуска статья из шагов 1–2 на месте.

## Postman-коллекция

Файл: [`postman/media-portal.postman_collection.json`](postman/media-portal.postman_collection.json).
Коллекция покрывает все эндпоинты: 36 запросов, сгруппированных по папкам «Статьи», «Видео», «Подкасты» и
вложенной папке «Эпизоды», включая ошибочные сценарии (400, 404, 409).

1. Запустите приложение (`docker compose up -d --build`).
2. В Postman: **Import** → выберите файл коллекции.
3. Запустите коллекцию целиком: **Run collection** → **Run**.

Запросы выполняются в порядке сценария: создание, чтение, обновление, ошибки, удаление. Идентификаторы
созданных объектов сохраняются в переменные коллекции (`articleId`, `videoId`, `podcastId`, `episodeId`),
а тесты в каждом запросе проверяют статус и тело ответа. Адрес приложения задаёт переменная `baseUrl`
(по умолчанию `http://localhost:8080`).

Коллекцию можно запустить и из консоли через [Newman](https://www.npmjs.com/package/newman) (нужен Node.js):

```bash
npx newman run postman/media-portal.postman_collection.json
```

## Тесты

```bash
./mvnw test        # Linux, macOS, Git Bash
.\mvnw.cmd test    # Windows (PowerShell, cmd)
```

Перед запуском должен работать Docker: интеграционные тесты сами поднимают контейнер `postgres:17-alpine`
через Testcontainers.

- **Модульные тесты** (`src/test/java/.../service`, `.../validation`) проверяют бизнес-логику сервисов с
  замоканными репозиториями (Mockito): успешные операции, отсутствие объекта, конфликт номеров эпизодов,
  дату публикации по умолчанию, проверку уникальности номеров.
- **Интеграционные тесты** (`src/test/java/.../controller`) поднимают приложение целиком на настоящем
  PostgreSQL и проверяют API через MockMvc: коды ответов, заголовок `Location`, формат ошибок, валидацию,
  каскадное удаление эпизодов. `DatabaseMigrationIntegrationTest` проверяет, что все миграции Flyway
  применяются к пустой базе.

## Локальная разработка

Приложение можно запускать вне Docker, а базу — в контейнере:

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

По умолчанию приложение подключается к `localhost:5432`. Параметры подключения меняются переменными
`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`; порт приложения — переменной `SERVER_PORT`.

## База данных

Схема создаётся и изменяется только миграциями Flyway (`src/main/resources/db/migration`). Hibernate
схему не меняет, а лишь сверяет с ней сущности (`spring.jpa.hibernate.ddl-auto=validate`).

| Миграция | Что создаёт |
|---|---|
| `V1__create_articles.sql` | Таблица `articles` и индекс по дате публикации |
| `V2__create_videos.sql` | Таблица `videos` |
| `V3__create_podcasts_and_episodes.sql` | Таблицы `podcasts` и `episodes` |

```mermaid
erDiagram
    PODCASTS ||--o{ EPISODES : "содержит"
    ARTICLES {
        bigint id PK
        varchar title
        text content
        varchar author
        timestamptz published_at
    }
    VIDEOS {
        bigint id PK
        varchar title
        varchar url
        int duration_seconds
    }
    PODCASTS {
        bigint id PK
        varchar title
    }
    EPISODES {
        bigint id PK
        bigint podcast_id FK
        int number
        varchar title
        varchar audio_url
        int duration_seconds
    }
```

Связь подкаста с эпизодами — один ко многим (`@OneToMany` / `@ManyToOne`). Эпизоды сохраняются и удаляются
вместе с подкастом (каскад в JPA и `ON DELETE CASCADE` в БД). Пара `(podcast_id, number)` уникальна, а
длительности и номера ограничены `CHECK`-условиями.

## Структура проекта

```text
src/main/java/com/mediaportal
├── config/        конфигурация: OpenAPI, системные часы
├── controller/    REST-контроллеры (только HTTP: маршруты, валидация входа, коды ответов)
├── dto/           входные и выходные DTO, формат ошибки
├── entity/        JPA-сущности
├── exception/     исключения и глобальный обработчик ошибок
├── mapper/        преобразование между сущностями и DTO
├── repository/    репозитории Spring Data JPA
├── service/       бизнес-логика и транзакции
└── validation/    собственное ограничение Bean Validation (уникальные номера эпизодов)
src/main/resources
├── application.yml
└── db/migration/  миграции Flyway
src/test/java/com/mediaportal
├── controller/    интеграционные тесты API (MockMvc + Testcontainers)
├── service/       модульные тесты сервисов (Mockito)
├── validation/    модульные тесты валидатора
└── support/       общая конфигурация интеграционных тестов
postman/           Postman-коллекция
Dockerfile         многоэтапная сборка образа приложения
docker-compose.yml приложение + PostgreSQL
```
