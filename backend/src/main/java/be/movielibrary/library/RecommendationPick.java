package be.movielibrary.library;

import java.util.List;

record RecommendationPick(FilmSummary film, List<Reason> reasons) {
    record Reason(String key, String value) {}
}
