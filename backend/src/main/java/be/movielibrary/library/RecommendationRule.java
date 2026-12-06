package be.movielibrary.library;

import be.movielibrary.library.RecommendationCatalog.FilmDetails;
import be.movielibrary.library.RecommendationPick.Reason;
import java.util.List;
import java.util.Set;

interface RecommendationRule {
    List<Contribution> contributions(CandidateContext candidate);

    record CandidateContext(FilmDetails film, List<FilmDetails> matchingAnchors, RecommendationRequest request,
                            Set<Integer> favorites, Set<Integer> performances) {}

    record Contribution(double points, Reason reason) {}
}
