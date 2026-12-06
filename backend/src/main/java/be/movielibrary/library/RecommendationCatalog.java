package be.movielibrary.library;

import java.util.List;

interface RecommendationCatalog {
    FilmDetails recommendationDetails(long filmId);

    List<Candidate> recommendations(long filmId, String language);

    record Candidate(FilmSummary film, List<Integer> genres) {}

    record FilmDetails(Integer year, List<String> titles, String director, List<Integer> genres,
                       List<String> keywords, List<CastMember> cast, Integer runtime) {}

    record CastMember(int id, String name) {}
}
