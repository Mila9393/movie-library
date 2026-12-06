package be.movielibrary.library;

import be.movielibrary.library.RecommendationPick.Reason;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
class ActorPreferenceRule implements RecommendationRule {
    @Override
    public List<Contribution> contributions(CandidateContext candidate) {
        List<Contribution> contributions = new ArrayList<>();
        for (var person : candidate.film().cast()) {
            if (candidate.favorites().contains(person.id())) {
                contributions.add(new Contribution(0.7, new Reason("favoriteActor", person.name())));
            }
            if (candidate.performances().contains(person.id())) {
                contributions.add(new Contribution(0.45, new Reason("performance", person.name())));
            }
        }
        return contributions;
    }
}
