package be.movielibrary.library;

import be.movielibrary.library.RecommendationCatalog.Candidate;
import be.movielibrary.library.RecommendationCatalog.CastMember;
import be.movielibrary.library.RecommendationCatalog.Director;
import be.movielibrary.library.RecommendationCatalog.FilmDetails;
import be.movielibrary.library.RecommendationPick.Reason;
import be.movielibrary.library.RecommendationRule.CandidateContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class RecommendationRanker {
    private static final Set<String> GOTHIC_TAGS = Set.of("gothic", "gothic horror", "gothic romance", "gothic thriller");
    private static final Set<String> VERY_DARK_TAGS = Set.of("bleak", "nihilism", "extreme horror", "extreme violence",
        "graphic violence", "torture", "disturbing");
    private final List<RecommendationRule> rules;

    RecommendationRanker(List<RecommendationRule> rules) {
        this.rules = List.copyOf(rules);
    }

    List<Potential> shortlist(List<SourceFilm> sources, RecommendationRequest request, Set<Long> excluded,
                              Set<FilmTitle> savedManualFilms, int resultCount) {
        Map<Long, Potential> pool = new LinkedHashMap<>();
        for (var source : sources) {
            int position = 0;
            for (var candidate : source.candidates()) {
                position++;
                var film = candidate.film();
                if (excluded.contains(film.id()) || !yearAllowed(film.year(), request)
                    || matchesSavedTitle(savedManualFilms, film.year(), Collections.singletonList(film.title()))) continue;
                var match = pool.computeIfAbsent(film.id(), ignored -> new Potential(candidate, new ArrayList<>()));
                match.appearances().add(new Appearance(source, position));
            }
        }
        return pool.values().stream()
            .sorted(Comparator.comparingDouble((Potential potential) -> baseline(potential, request)).reversed())
            .limit(Math.max(12, 2 * resultCount)).toList();
    }

    Scored score(Potential potential, FilmDetails film, RecommendationRequest request, Preferences preferences) {
        var avoidedThemes = terms(request.avoid());
        var summary = potential.candidate().film();
        boolean directorsOnly = Boolean.TRUE.equals(request.directors());
        if (film == null) {
            // Catalog summaries cannot verify a director, duration or unwanted keyword.
            if (directorsOnly || request.maxMinutes() != null || Boolean.TRUE.equals(request.limitDark())
                || !avoidedThemes.isEmpty()) return null;
            return new Scored(summary, baseline(potential, request), potential.candidate().genres(), anchorReasons(potential));
        }
        if (matchesSavedTitle(preferences.savedManualFilms(), film.year(), film.titles())) return null;
        if (request.maxMinutes() != null && (film.runtime() == null || film.runtime() > request.maxMinutes())) return null;
        List<String> words = film.keywords();
        if (!matchTerms(words, avoidedThemes).isEmpty()) return null;
        if (Boolean.TRUE.equals(request.limitDark()) && !matchTerms(words, VERY_DARK_TAGS).isEmpty()) return null;

        var reasons = new ArrayList<>(anchorReasons(potential));
        double value = baseline(potential, request);
        if (Boolean.TRUE.equals(request.gothic()) && !matchTerms(words, GOTHIC_TAGS).isEmpty()) {
            value += 2.5;
            reasons.add(new Reason("gothic", ""));
        }
        Set<String> selectedThemes = terms(request.want());
        Set<Integer> cast = film.cast().stream().map(CastMember::id).collect(Collectors.toSet());
        Set<String> supportedThemes = new LinkedHashSet<>();
        boolean hasMatchingDirector = false;
        for (var appearance : potential.appearances()) {
            var anchor = appearance.source().anchor();
            var seed = appearance.source().details();
            if (Boolean.TRUE.equals(request.themes())) {
                supportedThemes.addAll(overlap(words, seed.keywords()));
                supportedThemes.addAll(matchTerms(words, terms(anchor.liked())));
                value -= 0.8 * matchTerms(words, terms(anchor.disliked())).size();
            }
            if (Boolean.TRUE.equals(request.cast())) {
                var inCommon = seed.cast().stream().filter(person -> cast.contains(person.id())).toList();
                value += 0.45 * Math.min(3, inCommon.size()) * weight(anchor);
                inCommon.stream().limit(2).forEach(person -> reasons.add(new Reason("cast", person.name())));
            }
            if (directorsOnly) {
                var sharedDirectors = sharedDirectors(film, seed);
                if (!sharedDirectors.isEmpty()) {
                    hasMatchingDirector = true;
                    value += 1.2 * weight(anchor);
                    sharedDirectors.forEach(director -> reasons.add(new Reason("director", director.name())));
                }
            }
        }
        if (directorsOnly && !hasMatchingDirector) return null;
        supportedThemes.addAll(matchTerms(words, selectedThemes));
        value += 0.7 * Math.min(5, supportedThemes.size());
        value += 1.0 * matchTerms(words, selectedThemes).size();
        supportedThemes.stream().limit(3).forEach(theme -> reasons.add(new Reason("theme", theme)));
        var matchingAnchors = potential.appearances().stream().map(appearance -> appearance.source().details()).toList();
        var context = new CandidateContext(film, matchingAnchors, request, preferences.favorites(), preferences.performances());
        for (var rule : rules) {
            for (var contribution : rule.contributions(context)) {
                value += contribution.points();
                reasons.add(contribution.reason());
            }
        }
        return new Scored(summary, value, film.genres(), reasons.stream().distinct().limit(6).toList());
    }

    List<RecommendationPick> selectTop(List<Scored> scored, int resultCount) {
        List<Scored> remaining = new ArrayList<>(scored);
        List<RecommendationPick> results = new ArrayList<>();
        Map<Integer, Integer> genreCounts = new HashMap<>();
        while (!remaining.isEmpty() && results.size() < resultCount) {
            Scored best = remaining.stream().max(Comparator.<Scored>comparingDouble(item ->
                item.score() - 0.3 * item.genres().stream().mapToInt(genre -> genreCounts.getOrDefault(genre, 0)).sum())
                .thenComparingLong(item -> -item.film().id())).orElseThrow();
            results.add(new RecommendationPick(best.film(), best.reasons()));
            best.genres().forEach(genre -> genreCounts.merge(genre, 1, Integer::sum));
            remaining.remove(best);
        }
        return results;
    }

    private double baseline(Potential match, RecommendationRequest request) {
        double value = 0;
        for (var appearance : match.appearances()) {
            value += weight(appearance.source().anchor()) / (1.0 + 0.1 * appearance.position());
            if (Boolean.TRUE.equals(request.genres())) {
                value += 0.35 * overlap(match.candidate().genres(), appearance.source().details().genres()).size();
            }
        }
        return value;
    }

    private List<Reason> anchorReasons(Potential potential) {
        return potential.appearances().stream().limit(2)
            .map(appearance -> new Reason("anchor", appearance.source().anchor().title())).toList();
    }

    private static List<Director> sharedDirectors(FilmDetails film, FilmDetails seed) {
        Set<Integer> seedIds = seed.directors().stream().map(Director::id).collect(Collectors.toSet());
        return film.directors().stream().filter(director -> director.id() > 0 && seedIds.contains(director.id())).toList();
    }

    private static double weight(Anchor anchor) {
        return anchor.rating() == null ? 1.0 : 0.75 + anchor.rating() / 20.0;
    }

    private static boolean yearAllowed(Integer year, RecommendationRequest request) {
        if (request.fromYear() == null && request.toYear() == null) return true;
        return year != null && (request.fromYear() == null || year >= request.fromYear())
            && (request.toYear() == null || year <= request.toYear());
    }

    private static boolean matchesSavedTitle(Set<FilmTitle> saved, Integer year, List<String> titles) {
        return year != null && titles.stream().filter(Objects::nonNull)
            .anyMatch(title -> saved.contains(FilmTitle.of(year, title)));
    }

    private static Set<String> terms(String text) {
        if (text == null) return Set.of();
        return Arrays.stream(text.split("[,;]")).map(String::strip).filter(term -> !term.isBlank())
            .map(term -> term.toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
    }

    private static List<String> matchTerms(List<String> labels, Set<String> filter) {
        return labels.stream().filter(label -> filter.contains(label.toLowerCase(Locale.ROOT))).distinct().toList();
    }

    private static <T> List<T> overlap(List<T> left, List<T> right) {
        return left.stream().filter(right::contains).distinct().toList();
    }

    record Anchor(long id, String title, Integer rating, String liked, String disliked) {}
    record SourceFilm(Anchor anchor, FilmDetails details, List<Candidate> candidates) {}
    record Appearance(SourceFilm source, int position) {}
    record Potential(Candidate candidate, List<Appearance> appearances) {}
    record Preferences(Set<FilmTitle> savedManualFilms, Set<Integer> favorites, Set<Integer> performances) {}
    record Scored(FilmSummary film, double score, List<Integer> genres, List<Reason> reasons) {}
    record FilmTitle(int year, String title) {
        static FilmTitle of(int year, String title) {
            return new FilmTitle(year, title.strip().toLowerCase(Locale.ROOT).replace('ё', 'е'));
        }
    }
}
