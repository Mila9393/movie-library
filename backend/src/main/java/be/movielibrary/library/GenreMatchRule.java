package be.movielibrary.library;

import be.movielibrary.library.RecommendationPick.Reason;
import java.util.Collections;
import java.util.List;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
class GenreMatchRule implements RecommendationRule {
    @Override
    public List<Contribution> contributions(CandidateContext candidate) {
        if (Boolean.TRUE.equals(candidate.request().genres()) && candidate.matchingAnchors().stream().anyMatch(anchor ->
            !Collections.disjoint(candidate.film().genres(), anchor.genres()))) {
            return List.of(new Contribution(0, new Reason("genre", "")));
        }
        return List.of();
    }
}
