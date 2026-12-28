# Movie Library architecture

*Архитектура Movie Library*

Movie Library is a Java 21 and Spring Boot web application. The same application serves the HTML, CSS and JavaScript frontend and the JSON REST API. The browser handles the interface, Spring Boot handles application rules, and PostgreSQL stores the data.

*Movie Library — веб-приложение на Java 21 и Spring Boot. Одно приложение отдаёт HTML, CSS и JavaScript для интерфейса и предоставляет REST API с данными в JSON. Браузер отвечает за интерфейс, Spring Boot выполняет правила приложения, PostgreSQL хранит данные.*

The functional specification is in [Application features](requirements.md). The deployment descriptions distinguish the local desktop code from the published cloud code. [Local launch instructions](../README.md#run-locally) · [Desktop and cloud links](../README.md#two-ways-to-open-movie-library)

*Функции описаны в документе «Функции приложения». В разделе о развёртывании отдельно рассмотрены локальный код и опубликованный код облачной версии.*

## 1. Request flow and component boundaries

*Путь запроса и зоны ответственности компонентов*

![Movie Library architecture from the browser and Spring MVC through domain services to PostgreSQL, TMDB and email](movie-library-architecture.svg)

*Схема показывает путь запроса от браузера до PostgreSQL, роли основных классов и различия между локальным и облачным запуском. [Открыть схему в полном размере](movie-library-architecture.svg).*

For example, opening a saved film calls `GET /api/library/{id}`. `LibraryController` passes the signed-in identity and entry ID to `LibraryService`. The service loads the entry for that owner through `LibraryEntryRepository` and maps it to `LibraryEntryView`. The browser receives a view that combines catalog details, personal edits and impressions.

*Например, при открытии сохранённого фильма браузер вызывает `GET /api/library/{id}`. `LibraryController` передаёт в `LibraryService` данные вошедшего пользователя и ID записи. Сервис загружает запись этого владельца через `LibraryEntryRepository` и преобразует её в `LibraryEntryView`. Браузер получает карточку со сведениями каталога, личными правками и впечатлениями.*

- **Startup and web layer.** `MovieLibraryApplication` starts Spring Boot. `HealthController` provides `GET /api/health`. Spring MVC controllers map the routes and validate request DTOs with Jakarta Bean Validation. Java records such as `MovieInput`, `Impressions` and `RecommendationRequest` describe the JSON input. [Backend source](../backend/src/main/java/be/movielibrary)  
  *Запуск и веб-слой. `MovieLibraryApplication` запускает Spring Boot. `HealthController` отвечает на `GET /api/health`. Контроллеры Spring MVC сопоставляют запросы с маршрутами и проверяют DTO через Jakarta Bean Validation. Java record, например `MovieInput`, `Impressions` и `RecommendationRequest`, описывают входные данные JSON.*
- **Services and persistence.** Services own application rules and transaction boundaries. Spring Data JPA and Hibernate map entities to tables, and Spring JDBC handles explicit SQL through `JdbcTemplate` or `JdbcClient`. Flyway runs versioned SQL migrations and Hibernate validates the schema. [Database migrations](../backend/src/main/resources/db/migration)  
  *Сервисы и хранение. Сервисы выполняют правила приложения и задают границы транзакций. Spring Data JPA и Hibernate связывают сущности с таблицами, а Spring JDBC выполняет явные SQL-запросы через `JdbcTemplate` или `JdbcClient`. Flyway применяет версионные SQL-миграции, Hibernate проверяет схему.*
- **Separation of responsibilities.** Collection management, film detail edits, account lifecycle, email delivery and recommendation scoring have separate components. `DiscoveryService` reads catalog data through `RecommendationCatalog`, and `RecommendationRanker` takes `RecommendationRule` implementations such as `GenreMatchRule` and `ActorPreferenceRule`. Individual rules can be tested independently.  
  *Разделение ответственности. Коллекция, правки карточек, жизненный цикл аккаунта, отправка писем и оценка рекомендаций вынесены в отдельные компоненты. `DiscoveryService` читает каталог через `RecommendationCatalog`, а `RecommendationRanker` использует реализации `RecommendationRule`, например `GenreMatchRule` и `ActorPreferenceRule`. Правила можно тестировать отдельно.*

## 2. Browser modules

*Модули браузерного интерфейса*

`index.html` and `styles.css` provide the interface structure and styling. `app.js` manages application state, navigation, translations and the collection view. `session.js` handles authenticated Fetch requests and holds the access token in page memory. Browser storage retains the language and poster display preferences for that browser.

*`index.html` и `styles.css` задают структуру и оформление. `app.js` управляет состоянием интерфейса, навигацией, переводами и видом коллекции. `session.js` отвечает за авторизованные запросы Fetch и хранит токен доступа в памяти страницы. В браузере сохраняются настройки языка и отображения постеров.*

- `account.js` handles account and owner forms. `catalog.js` handles direct TMDB search. `discovery.js` handles recommendation controls, feedback and actor preferences. `movie-card.js` renders shared card elements. [Frontend modules](../frontend/assets)  
  *`account.js` отвечает за формы аккаунта и владельца. `catalog.js` обрабатывает прямой поиск в TMDB. `discovery.js` управляет параметрами подбора, обратной связью и актёрскими предпочтениями. `movie-card.js` отрисовывает общие элементы карточек.*
- `library-pages.js` loads collection pages, cancels outdated requests and avoids rendering duplicate IDs. `movie-details-editor.js` handles private detail edits. `genres.js` and the backend's `LibraryGenres` use the shared `genres.json` definitions.  
  *`library-pages.js` загружает страницы коллекции, отменяет устаревшие запросы и исключает повторную отрисовку одинаковых ID. `movie-details-editor.js` работает с личными правками. `genres.js` и класс `LibraryGenres` используют общий справочник `genres.json`.*

## 3. Films, personal entries and catalog integration

*Фильмы, личные записи и интеграция с каталогом*

- **Shared and private data.** `Movie` maps to `movie`, which stores basic film data and a unique TMDB ID for imported films. `LibraryEntry` maps to `library_entry`. Each account can have one entry per film, with its own status flags, ratings, note, main genre and poster override. `MovieDetailsService` saves edits in `PersonalMovieDetails` on the entry. Restoring a TMDB card clears these overrides while retaining impressions. [Collection classes](../backend/src/main/java/be/movielibrary/library)  
  *Общие и личные данные. `Movie` соответствует таблице `movie`, где лежат сведения о фильме и уникальный ID TMDB для импортированных записей. `LibraryEntry` соответствует таблице `library_entry`. У аккаунта одна запись на фильм со своими статусами, оценками, заметкой, основным жанром и ссылкой на постер. `MovieDetailsService` сохраняет правки в `PersonalMovieDetails` внутри этой записи. Восстановление сведений TMDB очищает личные правки и сохраняет впечатления.*
- **Catalog and actors.** `CatalogController` exposes search, details and import under `/api/catalog`. `TmdbClient` uses Spring `RestClient` and the server-side `TMDB_API_TOKEN`. `CatalogImportService` and `CatalogImportRepository` save the film, cast and user entry. `CatalogLanguageRefresh` can fill missing localization data. `ActorPreferences` reads and writes favorites for the account and liked performances for an individual entry.  
  *Каталог и актёры. `CatalogController` предоставляет поиск, карточки и импорт через `/api/catalog`. `TmdbClient` использует Spring `RestClient` и токен `TMDB_API_TOKEN` на сервере. `CatalogImportService` и `CatalogImportRepository` сохраняют фильм, актёрский состав и запись пользователя. `CatalogLanguageRefresh` может дополнить недостающие данные локализации. `ActorPreferences` работает с любимыми актёрами аккаунта и понравившимися ролями в отдельной записи.*
- **Recommendations.** `DiscoveryController` accepts selected library-entry IDs and active criteria at `POST /api/discovery/recommendations`. `RecommendationLibrary` reads the user's TMDB anchors and saved films. `DiscoveryService` obtains related movies or director filmographies. `RecommendationRanker` shortlists, filters and scores the candidates, then returns cards with reasons. `DiscoveryFeedback` persists hidden TMDB IDs per user and can store the selected hide reason.  
  *Рекомендации. `DiscoveryController` принимает ID записей и выбранные критерии через `POST /api/discovery/recommendations`. `RecommendationLibrary` читает сохранённые фильмы пользователя и ориентиры из TMDB. `DiscoveryService` получает похожие фильмы или фильмографии режиссёров. `RecommendationRanker` формирует список кандидатов, фильтрует и оценивает их, затем возвращает карточки с причинами. `DiscoveryFeedback` сохраняет ID скрытых фильмов отдельно для каждого пользователя и может хранить причину скрытия.*

## 4. Accounts, authorization and email

*Аккаунты, права доступа и почта*

- **Identity and authorization.** `SessionController` exposes registration, sign-in and account actions. `AccountService` checks credentials and `AccessTokens` issues signed JWT bearer tokens. `AccountConfiguration` uses Spring Security, validates the token and checks the account's current ID, enabled state and session version on protected requests. Passwords are hashed with BCrypt. The collection queries use the authenticated owner, and administration checks the configured owner email and its verified status. [Account classes](../backend/src/main/java/be/movielibrary/account)\
  *Личность и доступ. `SessionController` предоставляет регистрацию, вход и действия с аккаунтом. `AccountService` проверяет учётные данные, а `AccessTokens` выдаёт подписанные JWT. `AccountConfiguration` использует Spring Security, проверяет токен, текущий ID аккаунта, его активность и версию сеанса при защищённых запросах. Пароли хешируются с BCrypt. Запросы к коллекции учитывают вошедшего владельца записи, а административные операции проверяют заданную почту владельца сайта и её подтверждение.*
- **Lifecycle and one-time links.** `AccountLifecycle` handles verification, password changes and resets, and self-deletion. `AccountAdminController` and `AccountAdministration` handle owner operations. `AccountEmailLinks` stores a SHA-256 token hash and expiration in `account_email_link`. `AccountMail` queues email delivery after the transaction commits. Password changes and resets invalidate prior sessions. Deleting an account cascades to personal collection records and related preferences.  
  *Жизненный цикл и одноразовые ссылки. `AccountLifecycle` подтверждает почту, меняет и сбрасывает пароль и удаляет собственный аккаунт. `AccountAdminController` и `AccountAdministration` обрабатывают действия владельца сайта. `AccountEmailLinks` хранит SHA-256-хеш токена и срок действия в `account_email_link`. `AccountMail` ставит письмо в очередь после фиксации транзакции. При смене и сбросе пароля старые сеансы прекращают действовать. При удалении аккаунта удаляются личные записи и связанные предпочтения.*

### Browser sessions

*Как устроен сеанс браузера*

1. **Sign in.** `SessionController` receives `POST /auth/login` with the optional `remember` flag. `AccountService` checks the credentials using BCrypt. `RefreshTokenService` starts an independent session for the browser. `AccessTokens` issues a signed JWT with a 30-minute lifetime and the session ID. [Account classes](../backend/src/main/java/be/movielibrary/account)\
   *Вход. Контроллер принимает данные формы и флаг «Запомнить меня». Сервис аккаунта проверяет пароль через BCrypt. Сервис сеансов создаёт запись для этого браузера. Отдельный класс выпускает подписанный JWT на 30 минут с идентификатором сеанса.*
2. **Remember the browser.** `OpaqueToken` generates a random refresh token. The browser receives it in an HttpOnly, SameSite=Strict cookie scoped to `/auth`. HTTPS deployments set Secure via `MOVIE_PUBLIC_URL`. PostgreSQL stores the SHA-256 hash in `browser_session`. The absolute deadline is 24 hours for a session cookie or 30 days for a persistent cookie. [Flyway migration V8](../backend/src/main/resources/db/migration/V8__browser_sessions.sql)\
   *Запоминание браузера. Сам токен продления находится в cookie, недоступном для чтения из JavaScript. В PostgreSQL хранится его хеш. Для облака укажите HTTPS-адрес в MOVIE_PUBLIC_URL. От входа отсчитываются максимум сутки без галочки или 30 дней с галочкой.*
3. **Restore and rotate.** When the page loads or a protected request returns 401, [session.js](../frontend/assets/session.js) can call `POST /auth/refresh`. `RefreshTokenRepository` replaces the hash in one conditional SQL update. The service checks the account and session within the same transaction. The old refresh token stops working and the deadline stays fixed.\
   *Восстановление. При загрузке страницы или ответе 401 браузер запрашивает новый JWT. Репозиторий за одну операцию заменяет хеш токена продления. Сервис проверяет владельца и сеанс в той же транзакции. Прежний токен перестаёт действовать, срок входа сохраняется.*
4. **Revoke access.** `POST /auth/logout` deletes the current session and clears its cookie. Spring Security checks the signed JWT against the live session and account through `AccountRepository.findForSession`. This extra database lookup lets the next request detect revocation even before the JWT expires. Other browsers keep separate sessions.\
   *Выход. Сервер удаляет запись текущего сеанса и очищает cookie. Дополнительная проверка в базе при каждом защищённом запросе позволяет прекратить доступ сразу после выхода, даже если у JWT ещё не закончились 30 минут. Остальные браузеры сохраняют свои сеансы.*

Refresh and logout require `X-Movie-Library: 1`. When the browser sends `Sec-Fetch-Site`, the server accepts only `same-origin`. A tab with an active session sends `X-Session-Id` during renewal so it cannot retry a request as a different user after another tab switches accounts.

*Для продления и выхода нужен специальный заголовок. Если браузер сообщает источник запроса, приложение принимает запросы только со своего сайта. При продлении вкладка передаёт идентификатор текущего сеанса, чтобы после смены аккаунта в другой вкладке случайно не выполнить действие от имени другого пользователя.*

## 5. Desktop and cloud deployment

*Развёртывание локальной и облачной версий*

- **Desktop on Windows.** Spring Boot runs locally, the browser opens [the local address](http://127.0.0.1:8080/), and the application connects to a local PostgreSQL database. The desktop code uses Spring Boot Mail over SMTP when configured. Sign-in, password change and personal collection management can work without a mail transport. Email verification and recovery require working delivery. [Original desktop snapshot](https://github.com/Mila9393/movie-library/tree/fe5797e941496c1b6cc48ed6886cb81a64f55dcd)\
  *Локальная версия Windows. Spring Boot запускается на компьютере, браузер открывает локальный адрес, а приложение подключается к локальной PostgreSQL. При настроенном SMTP локальный код отправляет письма через Spring Boot Mail. Вход, смена пароля и ведение коллекции могут работать без почтового транспорта. Для подтверждения почты и восстановления доступа нужна работающая отправка.*
- **Cloud on Render.** The published Dockerfile builds the backend and frontend into a runnable JAR, and Render runs it in a container and provides the public HTTPS address. Neon hosts a separate PostgreSQL database. At the original deployment, this avoided the 30-day limit on Render’s free PostgreSQL service. The deployment uses `BrevoAccountMail` to send account emails through Brevo's HTTPS API. This transport was chosen because outgoing SMTP was unavailable on the selected Render plan. The cloud source also includes `AccountOwnerBootstrap` to issue the initial owner invitation when enabled. Once the owner account exists, the owner sends subsequent invitations from the administration interface. [Cloud Dockerfile](https://github.com/Mila9393/movie-library/blob/e0733b69cbeb511e9d71c2afe75fa7d5bd142848/Dockerfile) · [Brevo adapter](https://github.com/Mila9393/movie-library/blob/e0733b69cbeb511e9d71c2afe75fa7d5bd142848/backend/src/main/java/be/movielibrary/account/BrevoAccountMail.java) · [Cloud application](https://movie-library-demo.onrender.com/)  
  *Облачная версия на Render. Опубликованный Dockerfile собирает сервер и интерфейс в запускаемый JAR. Render запускает его в контейнере и предоставляет публичный адрес HTTPS. Neon размещает отдельную PostgreSQL. При первом развёртывании это позволило избежать 30-дневного ограничения бесплатной базы Render. В облаке `BrevoAccountMail` отправляет письма через HTTPS API Brevo. Этот способ выбрали, потому что на выбранном тарифе Render исходящий SMTP был недоступен. `AccountOwnerBootstrap` может отправить первое приглашение владельцу при включённой настройке. Последующие приглашения зарегистрированный владелец отправляет из административного интерфейса.*
- **Configuration and data boundaries.** Database credentials and the JWT signing secret are supplied through environment variables. The TMDB and Brevo credentials stay on the server. Flyway applies migrations to the database selected at startup. The desktop and cloud databases have independent accounts and collections, with no automatic synchronization. [Local configuration](../backend/src/main/resources/application.properties) · [Cloud configuration](https://github.com/Mila9393/movie-library/blob/e0733b69cbeb511e9d71c2afe75fa7d5bd142848/backend/src/main/resources/application.properties)  
  *Настройки и границы данных. Данные подключения к базе и ключ подписи JWT передаются через переменные окружения. Ключи TMDB и Brevo остаются на сервере. Flyway применяет миграции к базе, выбранной при запуске. У локальной и облачной баз отдельные аккаунты и коллекции, автоматической синхронизации нет.*

### Cloud account settings

*Настройки облачных аккаунтов*

In a new cloud deployment, configure `MOVIE_PUBLIC_URL`, `MOVIE_MAIL_FROM` and `MOVIE_BREVO_API_KEY` before sending invitations. Set `MOVIE_OWNER_EMAIL` to the intended owner's address and `MOVIE_ACCOUNT_INVITE_ONLY=true` to require an invitation. When a new database has no owner, `MOVIE_OWNER_INVITE_ON_STARTUP=true` can issue the initial owner invitation at startup. After the owner registers, confirms the address and can open account administration, turn off `MOVIE_OWNER_INVITE_ON_STARTUP` and keep invitation-only registration enabled. `MOVIE_REQUIRE_VERIFIED_EMAIL` controls whether users must confirm their email before signing in.

*В новом облачном развёртывании до отправки приглашений задайте `MOVIE_PUBLIC_URL`, `MOVIE_MAIL_FROM` и `MOVIE_BREVO_API_KEY`. Укажите адрес владельца в `MOVIE_OWNER_EMAIL` и включите обязательное приглашение через `MOVIE_ACCOUNT_INVITE_ONLY=true`. Если в новой базе ещё нет владельца, настройка `MOVIE_OWNER_INVITE_ON_STARTUP=true` позволяет отправить первое приглашение при запуске. Когда владелец зарегистрируется, подтвердит адрес и сможет открыть управление аккаунтами, выключите `MOVIE_OWNER_INVITE_ON_STARTUP` и оставьте регистрацию по приглашениям. Переменная `MOVIE_REQUIRE_VERIFIED_EMAIL` определяет, требуется ли подтвердить почту перед входом.*

## 6. Asynchronous work and concurrency

*Асинхронные операции и параллельность*

- **Browser requests.** The frontend uses JavaScript `async`/`await` and Fetch. It uses `Promise.all` to request the collection and genre options together, and briefly delays search while the user is typing. When the query or the active account changes, `AbortController` cancels outdated requests so that their responses do not replace the current view. With **Show all posters** enabled, `IntersectionObserver` requests the next page when the user reaches the marker below the grid. [Browser request flow](../frontend/app.js) · [Collection pagination](../frontend/assets/library-pages.js)  
  *Запросы браузера. Интерфейс использует `async`/`await` и Fetch. `Promise.all` позволяет одновременно запросить коллекцию и список жанров. Поиск запускается с небольшой задержкой во время набора текста. При смене запроса или аккаунта `AbortController` отменяет устаревшие запросы, чтобы их ответы не подменяли текущую выдачу. В режиме «Показывать все постеры» `IntersectionObserver` запрашивает следующую страницу, когда пользователь доходит до маркера под сеткой.*
- **Session renewal.** Concurrent requests in one tab share a single renewal promise. Web Locks coordinate cookie updates across tabs where supported. The client retries an authenticated request once after a 401. It does not replay writes on a network error or a 403.\
  *Продление входа. Одновременные запросы одной вкладки ожидают один общий Promise. В браузерах с Web Locks вкладки обновляют cookie по очереди. Клиент повторяет запрос после 401 один раз. При потере связи или ответе 403 автоматического повтора записи нет.*
- **Copying a collection.** [list-copy.js](../frontend/assets/list-copy.js) reads the active query through the same authenticated `GET /api/library` endpoint as the grid. It fetches each page, retains only IDs, titles and years, checks totals and duplicate IDs, then uses `Intl.Collator` and the Clipboard API. Changing filters cancels pending reads. The browser offers manual selection if clipboard access fails.\
  *Копирование. Отдельный модуль запрашивает страницы по текущим фильтрам, проверяет количество и идентификаторы, сортирует названия с учётом языка и передаёт в буфер только нумерованные названия с годом. При смене фильтра чтение отменяется. Если доступ к буферу закрыт, текст можно скопировать вручную.*
- **Parallel recommendation lookups.** For each recommendation request, `DiscoveryService` uses `CompletableFuture.supplyAsync` with a four-thread executor. First it retrieves data and candidates for the selected films. After shortlisting, it fetches additional details for the candidates in parallel and scores them. It joins those tasks before returning the ranked results in the REST response. [Recommendation orchestration](../backend/src/main/java/be/movielibrary/library/DiscoveryService.java)  
  *Параллельные запросы для подбора. Для одного запроса на подбор `DiscoveryService` запускает задачи через `CompletableFuture.supplyAsync` в пуле из четырёх потоков. Сначала он получает сведения и варианты для выбранных фильмов. Затем отбирает кандидатов, параллельно запрашивает их подробности и оценивает их. После завершения задач REST API возвращает упорядоченный список.*
- **Background account email.** `AccountEmailLinks` records the link and publishes an event. After the database transaction commits, `AccountMail` queues the send through `@TransactionalEventListener` and Spring's `ThreadPoolTaskExecutor`. The current configuration uses two worker threads and an in-memory queue of 32 tasks. Mail transport can complete after the HTTP response, and a queue or delivery failure can be reported separately from the account operation. [Email coordinator](../backend/src/main/java/be/movielibrary/account/AccountMail.java) · [Executor configuration](../backend/src/main/java/be/movielibrary/account/AccountConfiguration.java)  
  *Фоновая отправка писем. `AccountEmailLinks` сохраняет ссылку и публикует событие. После фиксации транзакции `AccountMail` ставит отправку в очередь через `@TransactionalEventListener` и Spring `ThreadPoolTaskExecutor`. В текущей конфигурации два рабочих потока и очередь в памяти на 32 задачи. Отправка может завершиться после HTTP-ответа. Состояние очереди и ошибки доставки обрабатываются отдельно от операции с аккаунтом.*

## 7. API entry points

*Основные маршруты API*

- **Public entry points.** `GET /api/health` checks whether the application answers. `GET /auth/options` supplies the registration and email options for the login screen. `POST /auth/register` and `POST /auth/login` handle sign-up and sign-in. Account mail requests and one-time link confirmation also run under `/auth`.  
  *Общедоступные маршруты. `GET /api/health` проверяет, отвечает ли приложение. `GET /auth/options` сообщает экрану входа, какие способы регистрации и почтовые функции включены. `POST /auth/register` и `POST /auth/login` выполняют регистрацию и вход. Запросы почтовых ссылок и их подтверждение также находятся в `/auth`.*
- **Protected entry points.** `GET /api/user/profile` returns the signed-in profile. `/api/library`, `/api/catalog` and `/api/discovery` handle collection, catalog and recommendation requests. The browser sends the JWT in the `Authorization: Bearer …` header. Routes under `/api/admin/accounts` additionally require the verified owner.  
  *Защищённые маршруты. `GET /api/user/profile` возвращает профиль вошедшего пользователя. `/api/library`, `/api/catalog` и `/api/discovery` обрабатывают запросы коллекции, каталога и рекомендаций. Браузер передаёт JWT в заголовке `Authorization: Bearer …`. Маршруты `/api/admin/accounts` дополнительно проверяют, что запрос отправил подтверждённый владелец.*

## 8. Build and verification

*Сборка и проверки*

Maven Wrapper builds the application and runs Java tests with JUnit Jupiter and Mockito. The tests cover account session revocation and owner privileges, film import and editing, and recommendation ranking and exclusions. Node.js tests cover pagination, saved-film indicators, renewal races, retry limits, list ordering and cancellation. The cloud code also tests the Brevo adapter. [Java tests](../backend/src/test) · [Browser module tests](../tests/frontend)

*Maven Wrapper собирает приложение и запускает Java-тесты на JUnit Jupiter и Mockito. Тесты проверяют отзыв сеансов и права владельца, импорт и редактирование фильма, ранжирование и исключение рекомендаций. Тесты Node.js проверяют постраничную загрузку, отметки о сохранении, одновременное продление входа, ограничение повторов, сортировку и отмену копирования. В облачном коде также есть тесты адаптера Brevo.*

[Run the backend and frontend tests](../README.md#run-the-tests)

*Команды запуска серверных и браузерных тестов приведены в README.*
