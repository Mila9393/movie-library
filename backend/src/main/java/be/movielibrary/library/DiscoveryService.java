package be.movielibrary.library;

import be.movielibrary.library.RecommendationCatalog.Candidate;
import be.movielibrary.library.RecommendationCatalog.FilmDetails;
import be.movielibrary.library.RecommendationRanker.Anchor;
import be.movielibrary.library.RecommendationRanker.Preferences;
import be.movielibrary.library.RecommendationRanker.SourceFilm;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class DiscoveryService {
    private final RecommendationCatalog catalog;
    private final RecommendationLibrary library;
    private final ActorPreferences actors;
    private final DiscoveryFeedback feedback;
    private final RecommendationRanker ranker;

    DiscoveryService(RecommendationCatalog catalog, RecommendationLibrary library, ActorPreferences actors,
                     DiscoveryFeedback feedback, RecommendationRanker ranker) {
        this.catalog = catalog;
        this.library = library;
        this.actors = actors;
        this.feedback = feedback;
        this.ranker = ranker;
    }

    List<RecommendationPick> find(String email, RecommendationRequest request, String language) {
        if (request.fromYear() != null && request.toYear() != null && request.fromYear() > request.toYear()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The start year must be before the end year.");
        }
        List<Anchor> anchors = request.entries().stream().distinct().map(id -> anchor(email, id)).toList();
        Set<Long> excluded = new HashSet<>(feedback.hiddenFilms(email));
        anchors.forEach(anchor -> excluded.add(anchor.id()));
        excluded.addAll(library.savedCatalogIds(email));

        Set<Integer> favorites = Boolean.TRUE.equals(request.favoriteActors())
            ? actors.favorites(email).stream().map(ActorPreferences.ActorChoice::id).collect(Collectors.toSet())
            : Set.of();
        Set<Integer> performances = Boolean.TRUE.equals(request.likedPerformances()) ? actors.performanceActors(email) : Set.of();
        var preferences = new Preferences(library.savedManualTitles(email), favorites, performances);
        int resultCount = request.resultCount() == null ? 5 : request.resultCount();

        boolean directorsOnly = Boolean.TRUE.equals(request.directors());
        Map<Integer, List<Candidate>> directorFilms = new ConcurrentHashMap<>();
        try (var executor = Executors.newFixedThreadPool(4)) {
            var pendingSources = anchors.stream().map(anchor -> CompletableFuture.supplyAsync(() -> {
                var details = catalog.recommendationDetails(anchor.id());
                var candidates = directorsOnly ? directorCandidates(details, language, directorFilms)
                    : catalog.recommendations(anchor.id(), language);
                return new SourceFilm(anchor, details, candidates);
            }, executor)).toList();
            var sources = pendingSources.stream().map(CompletableFuture::join).toList();
            var shortlist = ranker.shortlist(sources, request, excluded, preferences.savedManualFilms(), resultCount);
            var pendingScores = shortlist.stream().map(potential -> CompletableFuture.supplyAsync(() -> {
                var details = candidateDetails(potential.candidate().film().id());
                return ranker.score(potential, details, request, preferences);
            }, executor)).toList();
            var scores = pendingScores.stream().map(CompletableFuture::join).filter(Objects::nonNull).toList();
            return ranker.selectTop(scores, resultCount);
        } catch (CompletionException failure) {
            if (failure.getCause() instanceof ResponseStatusException catalogFailure) throw catalogFailure;
            throw failure;
        }
    }

    private List<Candidate> directorCandidates(FilmDetails details, String language,
                                                Map<Integer, List<Candidate>> directorFilms) {
        var films = new LinkedHashMap<Long, Candidate>();
        for (var director : details.directors()) {
            if (director.id() > 0) {
                var candidates = directorFilms.computeIfAbsent(director.id(), id -> catalog.directedFilms(id, language));
                candidates.forEach(candidate -> films.putIfAbsent(candidate.film().id(), candidate));
            }
        }
        return List.copyOf(films.values());
    }

    private Anchor anchor(String email, long entryId) {
        return library.findAnchor(email, entryId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose films saved from TMDB."));
    }

    private FilmDetails candidateDetails(long id) {
        try {
            return catalog.recommendationDetails(id);
        } catch (ResponseStatusException missing) {
            return null;
        }
    }
}
