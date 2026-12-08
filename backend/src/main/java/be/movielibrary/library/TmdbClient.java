package be.movielibrary.library;

import be.movielibrary.library.CatalogFilmImport.CastName;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriBuilder;
import tools.jackson.databind.JsonNode;

@Component
class TmdbClient implements RecommendationCatalog {
    private final RestClient client;
    private final boolean configured;

    TmdbClient(@Value("${movie.tmdb-base-url}") String baseUrl, @Value("${movie.tmdb-token}") String token) {
        configured = !token.isBlank();
        var requestFactory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(8));
        client = RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory)
            .defaultHeaders(headers -> headers.setBearerAuth(token.strip())).build();
    }

    boolean configured() {
        return configured;
    }

    List<FilmSummary> search(String query, Integer year, String language) {
        return summaries(get("/3/search/movie", language, uri -> {
            uri.queryParam("query", "{search}").queryParam("include_adult", false);
            if (year != null) {
                uri.queryParam("primary_release_year", year);
            }
            return uri.build(query.strip());
        }));
    }

    List<PersonSummary> findPeople(String query, String language) {
        List<PersonSummary> people = new ArrayList<>();
        for (JsonNode node : get("/3/search/person", language, uri -> uri.queryParam("query", "{search}")
            .queryParam("include_adult", false).build(query.strip())).path("results")) {
            int id = node.path("id").asInt();
            String name = string(node, "name");
            if (id > 0 && name != null) {
                people.add(new PersonSummary(id, name, string(node, "known_for_department")));
            }
        }
        return people;
    }

    List<FilmSummary> filmsWithActor(int actorId, String language) {
        return summaries(get("/3/discover/movie", language, uri -> uri
            .queryParam("with_cast", actorId).queryParam("include_adult", false).build()));
    }

    @Override
    public List<Candidate> directedFilms(int directorId, String language) {
        var credits = get("/3/person/{id}/movie_credits", language, uri -> uri.build(directorId));
        var films = new LinkedHashMap<Long, Candidate>();
        for (JsonNode credit : credits.path("crew")) {
            if ("Director".equals(credit.path("job").asString())) {
                var film = candidate(credit);
                if (film != null) {
                    films.putIfAbsent(film.film().id(), film);
                }
            }
        }
        return List.copyOf(films.values());
    }

    MovieInput details(long id, String language) {
        var movie = metadata(id, language).movie();
        return "ru".equals(movie.originalLanguage()) && !"ru".equals(language) && movie.descriptionRu() == null
            ? movie.withRussianTranslationFrom(metadata(id, "ru").movie()) : movie;
    }

    CatalogFilmImport metadataForImport(long id, String language) {
        var selected = metadata(id, language);
        boolean russianFilm = "ru".equals(selected.movie().originalLanguage());
        var russian = russianFilm ? ("ru".equals(language) ? selected : metadata(id, "ru")) : null;
        var englishCast = "en-US".equals(locale(language)) ? selected.facts().cast()
            : cast(get("/3/movie/{id}/credits", "en", uri -> uri.build(id)));
        var russianNames = russian == null ? Map.<Integer, String>of()
            : russian.facts().cast().stream().collect(Collectors.toMap(PersonSummary::id, PersonSummary::name,
                (name, duplicate) -> name));
        var actorNames = englishCast.stream()
            .map(person -> new CastName(person.id(), person.name(), russianNames.get(person.id())))
            .toList();
        var movie = selected.movie();
        return new CatalogFilmImport(russian == null ? movie : movie.withRussianTranslationFrom(russian.movie()), actorNames);
    }

    String personName(int id, String language) {
        var person = get("/3/person/{id}", language, uri -> uri.build(id));
        String name = string(person, "name");
        if (person.path("id").asInt() != id || name == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The catalogue did not return this actor's name.");
        }
        return name;
    }

    Metadata metadata(long id, String language) {
        JsonNode node = get("/3/movie/{id}", language,
            uri -> uri.queryParam("append_to_response", "credits,translations,keywords").build(id));
        if (node.path("id").asLong() != id) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The catalogue did not return this film.");
        }
        String original = string(node, "original_title");
        String title = first(string(node, "title"), original);
        if (title == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The catalogue returned a film without a title.");
        }
        String englishTitle = translated(node, "en", "US", "title");
        String russianTitle = translated(node, "ru", "RU", "title");
        String frenchTitle = translated(node, "fr", "FR", "title");
        String overview = string(node, "overview");
        String genres = StreamSupport.stream(node.path("genres").spliterator(), false)
            .map(genre -> genre.path("name").asString()).filter(genre -> !genre.isBlank()).collect(Collectors.joining(", "));
        var directors = StreamSupport.stream(node.path("credits").path("crew").spliterator(), false)
            .filter(person -> "Director".equals(person.path("job").asString()))
            .map(person -> new Director(person.path("id").asInt(), string(person, "name")))
            .filter(person -> person.name() != null).distinct().toList();
        String director = directors.stream().map(Director::name).distinct().collect(Collectors.joining(", "));
        MovieInput movie = new MovieInput(title, first(englishTitle, language.equals("en") ? title : null),
            first(russianTitle, language.equals("ru") ? title : null), original, year(node), director,
            genres, overview, poster(node),
            first(frenchTitle, language.equals("fr") ? title : null),
            first(translated(node, "en", "US", "overview"), language.equals("en") ? overview : null),
            first(translated(node, "ru", "RU", "overview"), language.equals("ru") ? overview : null),
            first(translated(node, "fr", "FR", "overview"), language.equals("fr") ? overview : null),
            string(node, "original_language"));
        return new Metadata(movie, facts(node), directors);
    }

    @Override
    public FilmDetails recommendationDetails(long id) {
        var metadata = metadata(id, "en");
        var movie = metadata.movie();
        var facts = metadata.facts();
        var titles = Stream.of(movie.title(), movie.originalTitle(), movie.titleEn(), movie.titleRu(), movie.titleFr())
            .filter(Objects::nonNull).toList();
        var cast = facts.cast().stream().map(person -> new CastMember(person.id(), person.name())).toList();
        return new FilmDetails(movie.releaseYear(), titles, metadata.directors(), facts.genres(), facts.keywords(), cast,
            facts.runtime());
    }

    @Override
    public List<Candidate> recommendations(long movieId, String language) {
        var result = get("/3/movie/{id}/recommendations", language, uri -> uri.build(movieId));
        return StreamSupport.stream(result.path("results").spliterator(), false).map(TmdbClient::candidate)
            .filter(Objects::nonNull).toList();
    }

    private static Candidate candidate(JsonNode node) {
        var film = filmSummary(node);
        return film == null ? null : new Candidate(film, facts(node).genres());
    }

    private static FilmSummary filmSummary(JsonNode node) {
        long id = node.path("id").asLong();
        String title = first(string(node, "title"), string(node, "original_title"));
        if (id <= 0 || title == null || node.path("adult").asBoolean()) return null;
        return new FilmSummary(id, title, year(node), poster(node), string(node, "overview"));
    }

    private static FilmFacts facts(JsonNode node) {
        List<Integer> genres = new ArrayList<>();
        for (JsonNode genre : node.path("genre_ids")) {
            if (genre.asInt() > 0) genres.add(genre.asInt());
        }
        for (JsonNode genre : node.path("genres")) {
            if (genre.path("id").asInt() > 0) genres.add(genre.path("id").asInt());
        }
        List<String> keywords = new ArrayList<>();
        for (JsonNode keyword : node.path("keywords").path("keywords")) {
            String label = string(keyword, "name");
            if (label != null) keywords.add(label);
        }
        int minutes = node.path("runtime").asInt();
        return new FilmFacts(List.copyOf(genres), List.copyOf(keywords), cast(node.path("credits")),
            minutes > 0 ? minutes : null);
    }

    private static List<PersonSummary> cast(JsonNode credits) {
        List<PersonSummary> cast = new ArrayList<>();
        for (JsonNode person : credits.path("cast")) {
            int id = person.path("id").asInt();
            String name = string(person, "name");
            if (id > 0 && name != null && cast.size() < 30) {
                cast.add(new PersonSummary(id, name, "Acting"));
            }
        }
        return List.copyOf(cast);
    }

    private JsonNode get(String path, String language, java.util.function.Function<UriBuilder, java.net.URI> uri) {
        if (!configured) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "TMDB is not configured.");
        }
        try {
            JsonNode result = client.get().uri(path, builder -> uri.apply(builder.queryParam("language", locale(language))))
                .retrieve().body(JsonNode.class);
            if (result == null || !result.isObject()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The catalogue returned an unreadable response.");
            }
            return result;
        } catch (RestClientException unavailable) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The film catalogue is temporarily unavailable.");
        }
    }

    private static List<FilmSummary> summaries(JsonNode result) {
        return StreamSupport.stream(result.path("results").spliterator(), false).map(TmdbClient::filmSummary)
            .filter(Objects::nonNull).toList();
    }

    private static String locale(String code) {
        return switch (code) {
            case "fr" -> "fr-FR";
            case "ru" -> "ru-RU";
            default -> "en-US";
        };
    }

    private static Integer year(JsonNode node) {
        String date = node.path("release_date").asString();
        return date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") ? Integer.parseInt(date.substring(0, 4)) : null;
    }

    private static String poster(JsonNode node) {
        String path = string(node, "poster_path");
        return path != null && path.matches("/[A-Za-z0-9_.-]+") ? "https://image.tmdb.org/t/p/w500" + path : null;
    }

    private static String translated(JsonNode node, String language, String country, String field) {
        String fallback = null;
        for (JsonNode translation : node.path("translations").path("translations")) {
            if (language.equals(translation.path("iso_639_1").asString())) {
                String value = string(translation.path("data"), field);
                if (value != null && country.equals(translation.path("iso_3166_1").asString())) {
                    return value;
                }
                fallback = first(fallback, value);
            }
        }
        return fallback;
    }

    private static String string(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (!value.isString()) {
            return null;
        }
        String text = value.asString().strip();
        return text.isEmpty() ? null : text;
    }

    private static String first(String value, String fallback) {
        return value != null ? value : fallback;
    }

    record Metadata(MovieInput movie, FilmFacts facts, List<Director> directors) {}
    record FilmFacts(List<Integer> genres, List<String> keywords, List<PersonSummary> cast, Integer runtime) {}
    record PersonSummary(int id, String name, String department) {}
}
