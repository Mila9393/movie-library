package be.movielibrary.library;

import java.util.List;

interface RecommendationCatalog {
    FilmDetails recommendationDetails(long filmId);

    List<Candidate> recommendations(long filmId, String language);

    List<Candidate> directedFilms(int directorId, String language);

    record Candidate(FilmSummary film, List<Integer> genres) {}

    record FilmDetails(Integer year, List<String> titles, List<Director> directors, List<Integer> genres,
                       List<String> keywords, List<CastMember> cast, Integer runtime) {}

    record Director(int id, String name) {}

    record CastMember(int id, String name) {}
}
