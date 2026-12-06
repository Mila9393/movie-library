package be.movielibrary.library;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
class ActorController {
    private final ActorPreferences preferences;

    ActorController(ActorPreferences preferences) {
        this.preferences = preferences;
    }

    @GetMapping("/api/library/{entryId}/cast")
    List<ActorPreferences.ActorChoice> cast(Principal user, @PathVariable long entryId) {
        return preferences.cast(user.getName(), entryId);
    }

    @GetMapping("/api/actors/favorites")
    List<ActorPreferences.ActorChoice> favorites(Principal user) {
        return preferences.favorites(user.getName());
    }

    @PutMapping("/api/library/{entryId}/cast/{actorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void update(Principal user, @PathVariable long entryId, @PathVariable int actorId,
                @RequestBody @Valid ActorReaction reaction) {
        preferences.update(user.getName(), entryId, actorId, reaction.favorite(), reaction.likedPerformance());
    }

    @DeleteMapping("/api/actors/favorites/{actorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeFavorite(Principal user, @PathVariable int actorId) {
        preferences.removeFavorite(user.getName(), actorId);
    }

    record ActorReaction(@NotNull Boolean favorite, @NotNull Boolean likedPerformance) {}
}
