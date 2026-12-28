# Movie Library

*Фильмотека*

Movie Library is a personal film collection and recommendation web application. I built it as my HackYourFuture Java final project to keep my film notes and ratings together and find new films based on the ones I already like.

*Movie Library — веб-приложение для личной коллекции и рекомендаций. Я создала его как выпускной проект курса Java в HackYourFuture, чтобы хранить оценки и заметки в одном месте и искать фильмы на основе тех, что мне уже понравились.*

## Two ways to open Movie Library

*Как открыть фильмотеку*

- ❗ **Cloud version.** Open the online app. Sign-in requires an account, and new accounts are created by invitation. The first request after a period of inactivity may take longer while the service starts. [Open on Render](https://movie-library-demo.onrender.com/) · [Cloud source snapshot](https://github.com/Mila9393/movie-library/tree/release/cloud)  
  *Облачная версия. Откройте онлайн-приложение. Для входа нужен аккаунт, регистрация доступна по приглашению. После простоя запуск сервиса может занять больше времени.*
- ❗ **Desktop version on Windows.** Open the local address after starting Spring Boot and PostgreSQL on your computer. [Open locally](http://127.0.0.1:8080/) · [Local setup](#run-locally) · [Original desktop snapshot](https://github.com/Mila9393/movie-library/tree/release/desktop)\
  *Локальная версия для Windows. Откройте локальный адрес после запуска Spring Boot и PostgreSQL на компьютере.*

The two deployments use separate databases and accounts. Films, ratings and notes are stored in the database of the version you open.

*У двух версий отдельные базы и аккаунты. Фильмы, оценки и заметки сохраняются в базе той версии, которую вы открыли.*

### Stay signed in

*Как сохранить вход*

On your own computer, select **Remember me on this device for 30 days** before signing in. You can close the browser and reopen Movie Library in the same browser profile. The 30 days start when you sign in. Opening the app again does not restart the countdown.

*На своём компьютере перед входом поставьте галочку **«Запомнить меня на этом устройстве на 30 дней»**. Можно закрыть браузер и снова открыть фильмотеку в том же профиле браузера. Срок отсчитывается с момента входа. При каждом открытии приложения отсчёт не начинается заново.*

With or without the checkbox, pressing F5 restores a valid session. The app renews its 30-minute access token when needed. Without the checkbox, the session lasts until the browser discards its session cookie or 24 hours pass, whichever comes first. On a shared computer, always use **Sign out**. [Session behavior](docs/requirements.md#remember-me)

*С галочкой и без неё F5 восстанавливает действующий сеанс. Приложение само обновляет 30-минутный токен доступа при необходимости. Без галочки вход сохраняется, пока браузер хранит сеансовый cookie, максимум 24 часа. На общем компьютере всегда нажимайте **«Выйти»**.*

## What you can do

*Возможности приложения*

Copy an alphabetical list from **My films** with one click. Choose **All** with no filters for the whole library, or choose a category and apply filters. [List format and manual copying](docs/requirements.md#copy-a-film-list)

*В «Моих фильмах» можно одним нажатием скопировать список по алфавиту. Для всей библиотеки выберите «Все» и очистите фильтры. Для подборки выберите категорию и задайте фильтры.*

- Build a private collection by adding films manually or importing details, posters and cast from TMDB. Organize films into Watched, Favorites and Watchlist. Add ratings, notes and personal edits to saved cards.  
  *Создавайте личную коллекцию вручную или импортируйте сведения, постеры и актёрский состав из TMDB. Отмечайте просмотренные, избранные и фильмы на будущее. Сохраняйте оценки, заметки и личные правки карточек.*
- Search the collection and TMDB by title, director or actor. Browse regular or compact posters and load additional cards as you scroll. Use the interface in English, French or Russian.  
  *Ищите по названию, режиссёру или актёру в коллекции и в TMDB. Просматривайте обычные или компактные постеры и подгружайте карточки при прокрутке. Переключайте интерфейс между английским, французским и русским.*
- Pick films from the collection as starting points. TMDB supplies candidates, and Movie Library ranks them using the enabled criteria, such as genre, themes, director or cast. The app skips saved and hidden titles and gives a reason for each suggestion.  
  *Выбирайте фильмы-ориентиры из коллекции. TMDB возвращает кандидатов, а Movie Library ранжирует их по включённым критериям, например жанру, темам, режиссёру и актёрскому составу. Приложение пропускает сохранённые и скрытые фильмы и объясняет, почему предложило каждый результат.*
- Manage account settings and, as the verified owner, invite users and manage their access. Account email supports invitations, address confirmation and password recovery when delivery is configured.  
  *Управляйте своим аккаунтом. Владелец с подтверждённым адресом может приглашать пользователей и управлять их доступом. При настроенной доставке работают письма с приглашениями, подтверждением адреса и восстановлением пароля.*

See [Application features](docs/requirements.md) for poster behavior, search filters, recommendation feedback, actor preferences and account workflows.

*Поведение постеров, фильтры, обратная связь по рекомендациям, актёрские предпочтения и работа с аккаунтами описаны в документе «Функции приложения».*

## Technology and architecture

*Технологии и архитектура*

The application uses Java 21, Spring Boot, Spring Web MVC and a JSON REST API. Spring Security, BCrypt and JWT handle authentication. PostgreSQL stores the data through Spring Data JPA, Hibernate and Spring JDBC. Flyway applies versioned schema migrations. The browser interface uses HTML, CSS and JavaScript with Fetch.

*Приложение использует Java 21, Spring Boot, Spring Web MVC и REST API с JSON. За вход отвечают Spring Security, BCrypt и JWT. Данные хранятся в PostgreSQL через Spring Data JPA, Hibernate и Spring JDBC. Flyway применяет версионные миграции схемы. Интерфейс работает на HTML, CSS и JavaScript с Fetch.*

The desktop setup runs Spring Boot on Windows with local PostgreSQL and can send mail over SMTP. The cloud setup runs Spring Boot in Docker on Render, uses PostgreSQL on Neon and sends account emails through Brevo's HTTPS API. The Java server reads the external film catalog through TMDB's API.

*Локальная версия запускает Spring Boot на Windows, использует локальную PostgreSQL и может отправлять письма через SMTP. В облаке Spring Boot работает в Docker на Render, PostgreSQL размещена на Neon, а письма отправляются через HTTPS API Brevo. Java-сервер получает данные внешнего каталога через API TMDB.*

I built on the Movie Review API exercise from week 12, the layered design from week 13 and the registration and login exercise from week 14. [Architecture and code responsibilities](docs/architecture.md) · [Architecture diagram](docs/movie-library-architecture.svg)

*Я опиралась на учебный Movie Review API двенадцатой недели, слоистую архитектуру тринадцатой и задание по регистрации и входу четырнадцатой. В документации есть схема, роли основных классов, модель данных и раздел об асинхронных операциях.*

## Run locally

*Запуск на компьютере*

1. Install JDK 21 and PostgreSQL. Create an empty `movie_library` database owned by the database role the application will use. Flyway creates the tables on the first launch.  
   *Установите JDK 21 и PostgreSQL. Создайте пустую базу `movie_library`, назначив владельцем роль, от которой будет подключаться приложение. При первом запуске Flyway создаст таблицы.*
2. From the repository root in PowerShell 7, set the connection values and a JWT signing secret in the current shell, then start Spring Boot. Replace the placeholders with your own values. For macOS or Linux, export the same variables and run `./mvnw spring-boot:run` from `backend`.  
   *В PowerShell 7 из корня проекта задайте параметры подключения и ключ подписи JWT для текущего окна, затем запустите Spring Boot. Вместо заполнителей подставьте свои данные. На macOS и Linux задайте те же переменные окружения и выполните `./mvnw spring-boot:run` в папке `backend`.*

```powershell
$env:MOVIE_DB_URL = 'jdbc:postgresql://127.0.0.1:5432/movie_library'
$env:MOVIE_DB_USER = '<database-user>'
$env:MOVIE_DB_PASSWORD = '<database-password>'
$env:MOVIE_JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))

Set-Location backend
.\mvnw.cmd spring-boot:run
```

3. Open the [local app](http://127.0.0.1:8080/) and create an account. If port 8080 is occupied, set `PORT` before starting and use that port in the browser.\
   *Откройте локальное приложение и создайте аккаунт. Если порт 8080 занят, укажите другой порт в переменной `PORT` до запуска и откройте его в браузере.*

### Catalog access and mail delivery

*Подключение каталога и почты*

Set `TMDB_API_TOKEN` to a TMDB API Read Access Token in the server's environment to enable direct catalog search, imports and recommendations. Manual collection management is available without a token. [TMDB authentication](https://developer.themoviedb.org/docs/authentication-application)

*Чтобы включить поиск по каталогу, импорт и рекомендации, задайте серверу `TMDB_API_TOKEN` со значением TMDB API Read Access Token. Вести коллекцию вручную можно без токена.*

For local SMTP, configure `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`, a sender in `MOVIE_MAIL_FROM` and the address used in email links in `MOVIE_PUBLIC_URL`. The cloud deployment uses `MOVIE_BREVO_API_KEY` with a verified sender. Keep all credentials in the environment of the server. [Account email and deployment settings](docs/architecture.md#5-desktop-and-cloud-deployment)

*Для локального SMTP задайте `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`, отправителя `MOVIE_MAIL_FROM` и адрес приложения для ссылок `MOVIE_PUBLIC_URL`. Облачная версия использует `MOVIE_BREVO_API_KEY` и подтверждённого отправителя. Храните учётные данные в настройках окружения сервера.*

## Run the tests

*Запуск тестов*

Run the Java tests from `backend` using Maven Wrapper. On Windows use `.\mvnw.cmd test`. On macOS or Linux use `./mvnw test`. From the repository root run the frontend tests with Node.js. [What the tests cover](docs/architecture.md#8-build-and-verification)

*Java-тесты запускаются из папки `backend` через Maven Wrapper. В Windows выполните `.\mvnw.cmd test`, в macOS или Linux — `./mvnw test`. Тесты интерфейса запускайте через Node.js из корня проекта.*

```shell
node --test tests/frontend/collection-sync.test.mjs tests/frontend/library-pages.test.mjs tests/frontend/session.test.mjs tests/frontend/list-copy.test.mjs
```

## Attribution

*Источники и лицензии*

This product uses the TMDB API but is not endorsed or certified by TMDB. [The Movie Database](https://www.themoviedb.org/)

*Приложение использует API TMDB. TMDB не одобряет и не сертифицирует это приложение.*

The bundled Space Grotesk font is distributed under the [SIL Open Font License](frontend/assets/OFL.txt).

*Шрифт Space Grotesk распространяется по лицензии SIL Open Font License.*

