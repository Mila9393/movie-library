package be.movielibrary.library;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/discovery")
class DiscoveryController {
    private final DiscoveryService discovery;
    private final DiscoveryFeedback feedback;

    DiscoveryController(DiscoveryService discovery, DiscoveryFeedback feedback) {
        this.discovery = discovery;
        this.feedback = feedback;
    }

    @PostMapping("/recommendations")
    List<RecommendationPick> find(Principal user, @RequestParam(defaultValue = "en") String lang,
                                  @RequestBody @Valid RecommendationRequest request) {
        return discovery.find(user.getName(), request, lang);
    }

    @PutMapping("/hidden/{tmdbId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void hide(Principal user, @PathVariable @Positive long tmdbId,
              @RequestParam(required = false) DiscoveryFeedback.HideReason reason) {
        feedback.hide(user.getName(), tmdbId, reason);
    }
}
