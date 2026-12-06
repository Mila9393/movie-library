# Movie Library

Movie Library is a personal film collection and recommendation web application built as a standalone final project for the HackYourFuture Java course.

## What you can do

- Create an account and keep a private collection.
- Add films manually or import film details, posters, and cast from The Movie Database (TMDB).
- Organize films into Watched, Favorites, and Watchlist. Save ratings, notes, favorite actors, and performances you liked.
- Search by title, director, or actor. Filter by genre, year, or minimum personal rating.
- Use the interface in English, French, or Russian and switch between regular and compact poster views.

## What makes this project different

The Week 12 Movie Review API was the starting point. For the final project, I wanted a browser-based collection that helps you decide **what to watch next based on the films you already like**.

- **A two-step recommendation process.** Choose films from your collection as starting points. TMDB supplies similar films, and the application ranks them using the criteria you enable, such as genre, themes, directors, and cast. It excludes saved and hidden titles and explains why it suggested each result.
- **Two ways to express a preference for an actor.** You can mark an actor as a favorite across your collection or record that you liked a specific performance. Each preference can be enabled independently in recommendations.
- **Shared film data, personal impressions.** Accounts can use the same TMDB film details while keeping their own lists, ratings, notes, and actor preferences.
- **Language-aware film cards.** Cards for films whose original language is Russian use Russian titles, descriptions, and cast names when available in TMDB. Other films use cast names from the English catalog response.

## Technology

- **Backend** — Java 21, Spring Boot, Spring Web MVC, REST endpoints, JSON, Java record DTOs, and Jakarta Bean Validation.
- **Database** — PostgreSQL, Spring Data JPA with Hibernate, JDBC through `JdbcTemplate` for selected queries, transactions, and Flyway migrations.
- **Account security** — Spring Security, BCrypt password hashing, and JWT authentication.
- **Frontend** — HTML, CSS, and vanilla JavaScript modules using the Fetch API. Spring Boot serves the frontend with the API.
- **External catalog** — the TMDB API, accessed by the Java backend through Spring's `RestClient`.
- **Build and tests** — Maven Wrapper, JUnit Jupiter, and Mockito.

The project applies the REST API and database concepts from the Week 12 Movie Review API exercise, the layered design taught in Week 13, and the registration and login approach from Week 14.

## Architecture and main classes

Java code lives in [backend/src/main/java/be/movielibrary](backend/src/main/java/be/movielibrary).

- **Application entry and health check** — `MovieLibraryApplication` starts the server and `HealthController` reports its status.
- **Accounts** — `SessionController` handles registration, login, and profile requests. `AccountService`, `AccountConfiguration`, `AccountRepository`, and `Account` handle password verification, tokens, security configuration, and account persistence.
- **Personal collection** — `LibraryController` and `LibraryService` manage cards, filters, and pagination. `Movie` and `LibraryEntry` represent shared film details and personal impressions. `MovieRepository` and `LibraryEntryRepository` handle persistence. `MovieInput`, `Impressions`, and `LibraryEntryView` define the data exchanged with the browser.
- **Catalog and actors** — `CatalogController` exposes TMDB search and import. `TmdbClient` calls the catalog, and `CatalogImportService` and `CatalogImportRepository` save the results from `CatalogFilmImport`. `CatalogLanguageRefresh` can fill missing language data for saved films and actors. `ActorController` and `ActorPreferences` handle actor lists and personal preferences, with `Actor` and `MovieActor` representing the stored cast.
- **Recommendations** — `DiscoveryController` accepts a `RecommendationRequest`. `DiscoveryService` coordinates the catalog and database reads through `RecommendationCatalog` and `RecommendationLibrary`. `RecommendationRanker` ranks candidates, while `ActorPreferenceRule` and `GenreMatchRule` implement `RecommendationRule`. The API returns `RecommendationPick` results containing a `FilmSummary` and reasons. `DiscoveryFeedback` stores hidden suggestions.

The [frontend](frontend) keeps general UI and form handling in `app.js`, recommendation and cast interactions in `assets/discovery.js`, and genre labels in `assets/genres.js`. The Java backend reads the same genre definitions through `LibraryGenres`.

## Run locally

Install JDK 21 and PostgreSQL. Create an empty `movie_library` database owned by the database role the application will use. Flyway creates the tables on first launch.

From the repository root in PowerShell 7, enter your own database credentials and generate a signing key for the local server.

```powershell
$env:MOVIE_DB_URL = 'jdbc:postgresql://127.0.0.1:5432/movie_library'
$env:MOVIE_DB_USER = '<database-user>'
$env:MOVIE_DB_PASSWORD = '<database-password>'
$env:MOVIE_JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))

Set-Location backend
.\mvnw.cmd spring-boot:run
```

For catalog imports and recommendations, set `TMDB_API_TOKEN` to your own TMDB API Read Access Token in the same shell before starting. Manual collection management is available without a token.

Open [Movie Library locally](http://127.0.0.1:8080/) and create an account. On macOS or Linux, set the same environment variables and run `./mvnw spring-boot:run` from `backend`.

## Run the tests

From `backend`, run `.\mvnw.cmd test` on Windows or `./mvnw test` on macOS and Linux. The tests cover ranking, exclusion of saved and hidden films, actor preferences, catalog errors, and duplicate imports. The test suite uses simulated catalog and database responses.

## Attribution

This product uses the TMDB API but is not endorsed or certified by TMDB. [The Movie Database](https://www.themoviedb.org/)

The bundled Space Grotesk font is distributed under the [SIL Open Font License](frontend/assets/OFL.txt).
