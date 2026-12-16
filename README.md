# Movie Library
RU: Фильмотека

Movie Library is a personal film collection and recommendation web application built as a standalone final project for the HackYourFuture Java course.\
RU: Movie Library — веб-приложение для личной коллекции фильмов и рекомендаций. Это отдельный выпускной проект курса Java в HackYourFuture.

## Guest demo
RU: Гостевая демостраница

The cloud edition includes a read-only page at `/demo` with three films from the silent era. The sample cards and posters ship with the application. Visitors can open each card without signing in. The page makes no requests to the film catalog or to a user's collection.\
RU: В облачной версии предусмотрена страница `/demo` с тремя фильмами эпохи немого кино. Карточки и постеры входят в сборку. Их можно открыть без входа. Страница не обращается к внешнему кинокаталогу и личным коллекциям.

To publish the page on Render, deploy this cloud branch and set `MOVIE_DEMO_ENABLED=true`. Keep `MOVIE_ACCOUNT_INVITE_ONLY=true` for account registration. Verify `GET /demo` in a private browser window before adding the public URL to the project’s main README.\
RU: Для публикации на Render разверните эту облачную ветку и задайте `MOVIE_DEMO_ENABLED=true`. Оставьте `MOVIE_ACCOUNT_INVITE_ONLY=true` для регистрации по приглашениям. Перед добавлением публичной ссылки в основной README откройте `/demo` в приватном окне.

## What you can do
RU: Возможности приложения

- Keep a private collection and manage it through **My account**. Change your password, confirm your email, recover access, or delete your account and its personal collection. Email features use SMTP or Brevo's HTTPS API.\
  RU: Ведите личную коллекцию и управляйте аккаунтом в разделе **«Мой аккаунт»**. Можно сменить пароль, подтвердить почту, восстановить доступ или удалить аккаунт вместе с личной коллекцией. Для отправки писем используется SMTP или HTTPS API Brevo.
- As the verified site owner, send invitations, disable and re-enable accounts, or delete them. The server can require an invitation for registration.\
  RU: Владелец сайта с подтверждённым адресом может отправлять приглашения, отключать, включать и удалять аккаунты. На сервере можно включить регистрацию по приглашениям.
- Add films manually or import film details, posters, and cast from The Movie Database (TMDB).\
  RU: Добавлять фильмы вручную или загружать описание, постер и актёрский состав из The Movie Database (TMDB).
- Organize films into Watched, Favorites, and Watchlist. Save ratings, notes, favorite actors, and performances you liked.\
  RU: Раскладывать фильмы по спискам «Просмотрено», «Избранное» и «Хочу посмотреть». Сохранять оценки, заметки, любимых актёров и понравившиеся роли.
- Search your collection by title, director, or actor. Filter by genre, year, or minimum personal rating.\
  RU: Искать в своей коллекции по названию, режиссёру или актёру. Фильтровать по жанру, году или минимальной личной оценке.
- Search TMDB directly by title, director, or actor, read film summaries, and add films to your watchlist. Cards show films already in your collection and update after marking a recommendation as watched.\
  RU: Искать напрямую в TMDB по названию, режиссёру или актёру, читать описания и добавлять фильмы в «Хочу посмотреть». Карточки отмечают уже сохранённые фильмы и обновляются после отметки рекомендации как просмотренной.
- Use the interface in English, French, or Russian and switch between regular and compact poster views.\
  RU: Пользоваться интерфейсом на английском, французском или русском и переключаться между обычным и компактным видом постеров.
- Browse poster grids with room for two title lines. In compact view, two fixed lines under the title show the year and genre, then one collection status. Open the saved film to see its rating and full details.\
  RU: Просматривать сетку постеров, где для названия отведены две строки. В компактном виде под названием закреплены ещё две строки: год и жанр, затем одна отметка коллекции. Откройте сохранённый фильм, чтобы увидеть его оценку и подробности.

## What makes this project different
RU: Особенности проекта

The Week 12 Movie Review API was the starting point. For the final project, I wanted a browser-based collection that helps you decide **what to watch next based on the films you already like**.\
RU: Отправной точкой стал учебный Movie Review API двенадцатой недели. В финальном проекте я сделала фильмотеку с браузерным интерфейсом, которая помогает выбрать, **что посмотреть дальше, опираясь на фильмы, которые уже понравились**.

- **A two-step recommendation process.** Choose films from your collection as starting points. TMDB supplies similar films, and the application ranks them using the criteria you enable, such as genre, themes, directors, and cast. It excludes saved and hidden titles and explains why it suggested each result.\
  RU: **Подбор в два этапа.** Вы выбираете фильмы-ориентиры из коллекции. TMDB предлагает похожие фильмы, а приложение упорядочивает их по включённым критериям, например жанру, темам, режиссёру и актёрскому составу. Сохранённые и скрытые фильмы исключаются, а рядом с каждым предложением видны причины подбора.
- **Two ways to express a preference for an actor.** You can mark an actor as a favorite across your collection or record that you liked a specific performance. Each preference can be enabled independently in recommendations.\
  RU: **Две отметки для актёров.** Актёра можно добавить в общий список любимых или отметить его игру в конкретном фильме. В рекомендациях эти критерии включаются независимо друг от друга.
- **Shared film data, personal impressions.** Accounts can use the same TMDB film details while keeping their own lists, ratings, notes, and actor preferences.\
  RU: **Общие сведения о фильме и личные впечатления.** Пользователи могут сохранять один фильм из TMDB, при этом списки, оценки, заметки и актёрские предпочтения у каждого свои.
- **Language-aware film cards.** Cards for films whose original language is Russian use Russian titles, descriptions, and cast names when available in TMDB. Other films use cast names from the English catalog response.\
  RU: **Язык карточки учитывает язык оригинала.** Для русскоязычных фильмов используются русские названия, описания и имена актёров, если они доступны в TMDB. Для остальных фильмов имена берутся из английской выдачи каталога.

## Technology
RU: Технологии

- **Backend** — Java 21, Spring Boot, Spring Web MVC, REST endpoints, JSON, Java record DTOs, and Jakarta Bean Validation.\
  RU: **Серверная часть** — Java 21, Spring Boot, Spring Web MVC, REST-эндпоинты, JSON, DTO на основе Java record и Jakarta Bean Validation.
- **Database** — PostgreSQL, Spring Data JPA with Hibernate, Spring JDBC (`JdbcTemplate` and `JdbcClient`), transactions, and Flyway migrations.\
  RU: **База данных** — PostgreSQL, Spring Data JPA с Hibernate, Spring JDBC (`JdbcTemplate` и `JdbcClient`), транзакции и миграции Flyway.
- **Account security** — Spring Security, BCrypt for passwords, and JWTs checked against the account's current session version.\
  RU: **Безопасность аккаунтов** — Spring Security, BCrypt для паролей и JWT, которые сверяются с текущей версией сеанса аккаунта.
- **Account email** — Spring Boot Mail and SMTP for confirmation, recovery, and invitations. One-time links have an expiration time. PostgreSQL stores a SHA-256 hash of each token.\
  RU: **Письма для аккаунтов** — Spring Boot Mail и SMTP для подтверждения адреса, восстановления доступа и приглашений. Одноразовые ссылки имеют срок действия. В PostgreSQL хранится SHA-256-хеш каждого токена.
- **Frontend** — HTML, CSS, and vanilla JavaScript modules using the Fetch API. Spring Boot serves the frontend with the API.\
  RU: **Интерфейс** — HTML, CSS и модули чистого JavaScript с Fetch API. Spring Boot отдаёт интерфейс и API из одного приложения.
- **External catalog** — the TMDB API, accessed by the Java backend through Spring's `RestClient`.\
  RU: **Внешний каталог** — TMDB API, к которому Java-сервер обращается через `RestClient` в Spring.
- **Build and tests** — Maven Wrapper, JUnit Jupiter, Mockito, and the Node.js test runner for frontend regression checks.\
  RU: **Сборка и тестирование** — Maven Wrapper, JUnit Jupiter, Mockito и встроенный тестовый инструмент Node.js для проверок интерфейса.

The project applies the REST API and database concepts from the Week 12 Movie Review API exercise, the layered design taught in Week 13, and the registration and login approach from Week 14.\
RU: В проекте применены REST API и работа с базой из задания Movie Review API двенадцатой недели, слоистая архитектура из примеров тринадцатой недели и подход к регистрации и входу из урока четырнадцатой недели.

## Architecture and main classes
RU: Архитектура и основные классы

Java code lives in [backend/src/main/java/be/movielibrary](backend/src/main/java/be/movielibrary).\
RU: Код Java находится в каталоге [backend/src/main/java/be/movielibrary](backend/src/main/java/be/movielibrary).

- **Application entry and health check** — `MovieLibraryApplication` starts the server and `HealthController` reports its status.\
  RU: **Запуск и проверка состояния** — `MovieLibraryApplication` запускает сервер, `HealthController` сообщает о его доступности.
- **Accounts** — `SessionController` accepts account requests. `AccountService` handles registration and sign-in, and `AccountLifecycle` handles email confirmation, password changes and resets, and self-deletion. `AccountConfiguration` checks tokens and current account status.\
  RU: **Аккаунты** — `SessionController` принимает запросы. `AccountService` отвечает за регистрацию и вход, а `AccountLifecycle` — за подтверждение почты, смену и сброс пароля и удаление своего аккаунта. `AccountConfiguration` проверяет токены и текущий статус аккаунта.
- **Owner tools and email** — `AccountAdminController` accepts administrative requests, and `AccountAdministration` enforces owner permissions and manages access. `AccountEmailLinks` manages one-time links, and `AccountMail` delivers messages.\
  RU: **Управление доступом и почта** — `AccountAdminController` принимает запросы владельца сайта, а `AccountAdministration` проверяет права и управляет доступом. `AccountEmailLinks` работает с одноразовыми ссылками, а `AccountMail` отправляет письма.
- **Personal collection** — `LibraryController` and `LibraryService` manage cards, filters, and pagination. `Movie` and `LibraryEntry` represent shared film details and personal impressions. `MovieRepository` and `LibraryEntryRepository` handle persistence. `MovieInput`, `Impressions`, and `LibraryEntryView` define the data exchanged with the browser.\
  RU: **Личная коллекция** — `LibraryController` и `LibraryService` управляют карточками, фильтрами и разбивкой на страницы. `Movie` и `LibraryEntry` представляют общие сведения о фильме и личную запись пользователя. `MovieRepository` и `LibraryEntryRepository` работают с базой. `MovieInput`, `Impressions` и `LibraryEntryView` задают структуру данных для обмена с браузером.
- **Catalog and actors** — `CatalogController` exposes TMDB search and import. `TmdbClient` calls the catalog, and `CatalogImportService` and `CatalogImportRepository` save the results from `CatalogFilmImport`. `CatalogLanguageRefresh` can fill missing language data for saved films and actors. `ActorController` and `ActorPreferences` handle actor lists and personal preferences, with `Actor` and `MovieActor` representing the stored cast.\
  RU: **Каталог и актёры** — `CatalogController` предоставляет поиск и импорт из TMDB. `TmdbClient` обращается к каталогу, а `CatalogImportService` и `CatalogImportRepository` сохраняют сведения из `CatalogFilmImport`. `CatalogLanguageRefresh` заполняет недостающие языковые данные сохранённых фильмов и актёров. `ActorController` и `ActorPreferences` управляют списками и личными отметками, а `Actor` и `MovieActor` представляют сохранённый состав.
- **Recommendations** — `DiscoveryController` accepts a `RecommendationRequest`. `DiscoveryService` coordinates the catalog and database reads through `RecommendationCatalog` and `RecommendationLibrary`. `RecommendationRanker` ranks candidates, while `ActorPreferenceRule` and `GenreMatchRule` implement `RecommendationRule`. The API returns `RecommendationPick` results containing a `FilmSummary` and reasons. `DiscoveryFeedback` stores hidden suggestions.\
  RU: **Рекомендации** — `DiscoveryController` принимает `RecommendationRequest`. `DiscoveryService` получает сведения через `RecommendationCatalog` и `RecommendationLibrary`. `RecommendationRanker` упорядочивает кандидатов, а `ActorPreferenceRule` и `GenreMatchRule` реализуют интерфейс `RecommendationRule`. API возвращает `RecommendationPick` с краткой карточкой `FilmSummary` и причинами подбора. `DiscoveryFeedback` хранит сведения о скрытых предложениях.

The [frontend](frontend) keeps general UI in `app.js`, account forms in `assets/account.js`, catalog search in `assets/catalog.js`, recommendation and cast interactions in `assets/discovery.js`, and shared film cards in `assets/movie-card.js`. Genre labels live in `assets/genres.js`; the Java backend reads the same definitions through `LibraryGenres`.\
RU: Во [фронтенде](frontend) `app.js` отвечает за общий интерфейс, `assets/account.js` — за формы аккаунта, `assets/catalog.js` — за поиск в каталоге, `assets/discovery.js` — за рекомендации и актёрский состав, а `assets/movie-card.js` — за общую часть карточек фильмов. Подписи жанров находятся в `assets/genres.js`; Java-сервер читает тот же справочник через `LibraryGenres`.

## Run locally
RU: Запуск на компьютере

Install JDK 21 and PostgreSQL. Create an empty `movie_library` database owned by the database role the application will use. Flyway creates the tables on first launch.\
RU: Установите JDK 21 и PostgreSQL. Создайте пустую базу `movie_library` и назначьте её владельцем роль, от которой будет подключаться приложение. При первом запуске Flyway создаст таблицы.

From the repository root in PowerShell 7, enter your own database credentials and generate a signing key for the local server.\
RU: В PowerShell 7, находясь в корне репозитория, укажите свои данные подключения к PostgreSQL и сгенерируйте ключ подписи для локального сервера.

```powershell
$env:MOVIE_DB_URL = 'jdbc:postgresql://127.0.0.1:5432/movie_library'
$env:MOVIE_DB_USER = '<database-user>'
$env:MOVIE_DB_PASSWORD = '<database-password>'
$env:MOVIE_JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))

Set-Location backend
.\mvnw.cmd spring-boot:run
```

For catalog imports and recommendations, set `TMDB_API_TOKEN` to your own TMDB API Read Access Token in the same shell before starting. Manual collection management is available without a token.\
RU: Для импорта и рекомендаций перед запуском укажите свой TMDB API Read Access Token в переменной `TMDB_API_TOKEN` в том же окне. Ручное ведение коллекции доступно без токена.

Open [Movie Library locally](http://127.0.0.1:8080/) and create an account. On macOS or Linux, set the same environment variables and run `./mvnw spring-boot:run` from `backend`.\
RU: Откройте [фильмотеку в браузере](http://127.0.0.1:8080/) и создайте аккаунт. На macOS и Linux задайте те же переменные окружения и выполните `./mvnw spring-boot:run` из папки `backend`.

## Account management and email
RU: Управление аккаунтами и почта

From **My account**, users can change their password or delete their account and personal collection. Password changes and resets invalidate existing sign-in tokens. The verified site owner can invite, disable, re-enable, or delete other accounts.\
RU: В разделе **«Мой аккаунт»** можно сменить пароль или удалить аккаунт и личную коллекцию. Смена или сброс пароля прекращает действие старых токенов. Владелец сайта с подтверждённой почтой может приглашать, отключать, включать и удалять другие аккаунты.

Select your name in the header to open **My account**. Local registration, sign-in, password changes, and account deletion work without mail settings. Configure mail delivery for invitations, email confirmation, and password recovery. An invitation-only deployment can start with registration closed while mail is being configured.\
RU: Нажмите на своё имя в шапке, чтобы открыть **«Мой аккаунт»**. Локальная регистрация, вход, смена пароля и удаление аккаунта работают без настройки почты. Для приглашений, подтверждения адреса и восстановления пароля настройте доставку писем. При развёртывании в режиме приглашений сервис может запуститься с закрытой регистрацией до настройки почты.

- `MOVIE_PUBLIC_URL` — the site's base URL for links in emails / адрес приложения для ссылок в письмах.
- `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`, `MOVIE_MAIL_FROM` — SMTP connection and sender settings / параметры SMTP и адрес отправителя. SMTP authentication and STARTTLS are enabled by default.
- `MOVIE_OWNER_EMAIL` — verified email of the site owner / подтверждённый адрес владельца.
- `MOVIE_REQUIRE_VERIFIED_EMAIL=true` — require email confirmation before sign-in / требовать подтверждение почты перед входом.
- `MOVIE_BREVO_API_KEY` — enables Brevo HTTPS delivery with a verified `MOVIE_MAIL_FROM` / включает отправку через Brevo по HTTPS с подтверждённого адреса отправителя.
- `MOVIE_OWNER_INVITE_ON_STARTUP=true` — sends the first invitation to `MOVIE_OWNER_EMAIL` in invitation-only mode. Turn it off after creating the owner account / отправляет первое приглашение владельцу при закрытой регистрации. Выключите настройку после создания аккаунта.
- `MOVIE_ACCOUNT_INVITE_ONLY=true` — require an invitation for registration / разрешить регистрацию по приглашениям.

Create and verify the owner account on a private instance with open registration before enabling invitations only. Existing accounts keep their email and password when Flyway applies the account migration. Users sign in again after the update.\
RU: Создайте и подтвердите аккаунт владельца в закрытом окружении с включённой регистрацией, затем включите режим приглашений. Миграция Flyway сохраняет почту и пароли существующих пользователей. После обновления нужно войти заново.

## Run the tests
RU: Запуск тестов

From `backend`, run `.\mvnw.cmd test` on Windows or `./mvnw test` on macOS and Linux. The tests cover ranking, exclusion of saved and hidden films, actor preferences, catalog errors, duplicate imports, session revocation, and the verified-owner policy. The test suite uses simulated catalog and database responses.\
RU: Из папки `backend` выполните `.\mvnw.cmd test` на Windows или `./mvnw test` на macOS и Linux. Тесты покрывают ранжирование, исключение сохранённых и скрытых фильмов, актёрские предпочтения, ошибки каталога, повторный импорт, отзыв сеансов и проверку полномочий подтверждённого владельца. В тестах используются имитации ответов каталога и базы данных.

Frontend regression checks run from the repository root with Node.js: `node --test tests/frontend/collection-sync.test.mjs`. They verify cached catalog updates after saving a watched film, failed requests, and responses arriving after sign-out.\
RU: Проверки интерфейса запускаются из корня репозитория через Node.js: `node --test tests/frontend/collection-sync.test.mjs`. Они проверяют обновление открытого каталога после сохранения просмотренного фильма, ошибки запросов и ответы после выхода из аккаунта.

## Attribution
RU: Источники и лицензии

This product uses the TMDB API but is not endorsed or certified by TMDB. [The Movie Database](https://www.themoviedb.org/)\
RU: Приложение использует API TMDB. TMDB не одобряет и не сертифицирует это приложение. [The Movie Database](https://www.themoviedb.org/)

The bundled Space Grotesk font is distributed under the [SIL Open Font License](frontend/assets/OFL.txt).\
RU: Входящий в проект шрифт Space Grotesk распространяется по [лицензии SIL Open Font License](frontend/assets/OFL.txt).
