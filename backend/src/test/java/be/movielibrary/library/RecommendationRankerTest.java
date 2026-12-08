package be.movielibrary.library;

import be.movielibrary.library.RecommendationCatalog.Candidate;
import be.movielibrary.library.RecommendationCatalog.CastMember;
import be.movielibrary.library.RecommendationCatalog.Director;
import be.movielibrary.library.RecommendationCatalog.FilmDetails;
import be.movielibrary.library.RecommendationPick.Reason;
import be.movielibrary.library.RecommendationRanker.Anchor;
import be.movielibrary.library.RecommendationRanker.FilmTitle;
import be.movielibrary.library.RecommendationRanker.Preferences;
import be.movielibrary.library.RecommendationRanker.Scored;
import be.movielibrary.library.RecommendationRanker.SourceFilm;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class RecommendationRankerTest {
    private static final CastMember ACTOR = new CastMember(7, "Example Actor");
    private static final FilmDetails ANCHOR_DETAILS = new FilmDetails(2000, List.of("Anchor"), List.of(new Director(12, "Same Director")),
        List.of(18), List.of("identity"), List.of(ACTOR), 100);
    private static final Anchor ANCHOR = new Anchor(1, "Anchor", 8, "mystery", "cruelty");
    private static final Preferences NO_PREFERENCES = new Preferences(Set.of(), Set.of(), Set.of());
    private final RecommendationRanker ranker = new RecommendationRanker(List.of(new ActorPreferenceRule(), new GenreMatchRule()));

    @Test
    void preservesExistingScoreAndTheFirstSixReasons() {
        var request = new RecommendationRequest(List.of(1L), true, true, true, true, true, true, true, false,
            null, null, null, 5, " Mystery ", "");
        var candidate = candidate(10, "Candidate", 2001);
        var potential = ranker.shortlist(List.of(source(candidate)), request, Set.of(), Set.of(), 5).getFirst();
        var film = new FilmDetails(2001, List.of("Candidate"), List.of(new Director(12, "same director")), List.of(18),
            List.of("gothic", "identity", "mystery", "cruelty"), List.of(ACTOR), 90);
        var result = ranker.score(potential, film, request, new Preferences(Set.of(), Set.of(7), Set.of(7)));

        assertEquals(1.15 / 1.1 + 0.35 + 2.5 - 0.8 + 0.45 * 1.15 + 1.2 * 1.15 + 1.4 + 1.0 + 0.7 + 0.45,
            result.score(), 1e-10);
        assertEquals(List.of(new Reason("anchor", "Anchor"), new Reason("gothic", ""),
            new Reason("cast", "Example Actor"), new Reason("director", "same director"),
            new Reason("theme", "identity"), new Reason("theme", "mystery")), result.reasons());
    }

    @Test
    void preservesActorAndGenreReasonOrder() {
        var request = request(true, false, null, null, null, null);
        var potential = ranker.shortlist(List.of(source(candidate(10, "Candidate", 2001))), request, Set.of(), Set.of(), 5)
            .getFirst();
        var film = new FilmDetails(2001, List.of("Candidate"), List.of(), List.of(18), List.of(), List.of(ACTOR), 90);

        assertEquals(List.of(new Reason("anchor", "Anchor"), new Reason("favoriteActor", "Example Actor"),
                new Reason("performance", "Example Actor"), new Reason("genre", "")),
            ranker.score(potential, film, request, new Preferences(Set.of(), Set.of(7), Set.of(7))).reasons());
    }

    @Test
    void acceptsAnAdditionalRuleWithoutChangingTheRanker() {
        var standardRules = new RecommendationRanker(List.of());
        var extraRule = new RecommendationRule.Contribution(2, new Reason("example", "Independent criterion"));
        var extendedRules = new RecommendationRanker(List.of(candidate -> List.of(extraRule)));
        var request = request(false, false, null, null, null, null);
        var potential = ranker.shortlist(List.of(source(candidate(10, "Candidate", 2001))), request, Set.of(), Set.of(), 5)
            .getFirst();
        var film = new FilmDetails(2001, List.of("Candidate"), List.of(), List.of(), List.of(), List.of(), 90);

        var standard = standardRules.score(potential, film, request, NO_PREFERENCES);
        var extended = extendedRules.score(potential, film, request, NO_PREFERENCES);

        assertEquals(standard.score() + 2, extended.score());
        assertEquals(List.of(new Reason("anchor", "Anchor"), extraRule.reason()), extended.reasons());
    }

    @Test
    void excludesSavedFilmsAndYearMismatchesBeforeLoadingDetails() {
        var request = request(false, false, 2000, 2010, null, null);
        var savedManual = Set.of(FilmTitle.of(2001, "елка"));
        var remaining = candidate(15, "Other", 2005);
        var first = source(candidate(10, "Saved", 2002), candidate(11, "Ёлка", 2001),
            candidate(12, "Too early", 1999), candidate(13, "Unknown year", null), remaining, remaining);

        var shortlist = ranker.shortlist(List.of(first), request, Set.of(10L), savedManual, 5);

        assertEquals(List.of(15L), shortlist.stream().map(potential -> potential.candidate().film().id()).toList());
        assertEquals(List.of(5, 6), shortlist.getFirst().appearances().stream().map(RecommendationRanker.Appearance::position).toList());
    }

    @Test
    void excludesManualAliasesAndKeepsMissingDetailsOnlyWithoutStrictFilters() {
        var request = request(false, false, null, null, null, null);
        var potential = ranker.shortlist(List.of(source(candidate(10, "Candidate", 2001))), request, Set.of(), Set.of(), 5)
            .getFirst();
        var preferences = new Preferences(Set.of(FilmTitle.of(2001, "Русское название")), Set.of(), Set.of());
        var film = new FilmDetails(2001, List.of("Candidate", "Русское название"), List.of(), List.of(), List.of(), List.of(), 90);

        assertNull(ranker.score(potential, film, request, preferences));
        assertNotNull(ranker.score(potential, null, request, preferences));
        assertNull(ranker.score(potential, null, request(false, false, null, null, 110, null), preferences));
        assertNull(ranker.score(potential, null, request(false, true, null, null, null, null), preferences));
        assertNull(ranker.score(potential, null, request(false, false, null, null, null, "violence"), preferences));
    }

    @Test
    void sameDirectorRequiresAConfirmedCreditForTheSamePerson() {
        var request = new RecommendationRequest(List.of(1L), true, true, true, false, false, false, false, false,
            null, null, null, 5, null, null);
        var potential = ranker.shortlist(List.of(source(candidate(10, "Candidate", 2001))), request, Set.of(), Set.of(), 5)
            .getFirst();
        var differentDirector = new FilmDetails(2001, List.of("Candidate"), List.of(new Director(99, "Same Director")),
            List.of(18), List.of("identity"), List.of(), 90);
        var coDirected = new FilmDetails(2001, List.of("Candidate"),
            List.of(new Director(99, "Co-director"), new Director(12, "Localized name")), List.of(18), List.of(), List.of(), 90);

        assertNull(ranker.score(potential, differentDirector, request, NO_PREFERENCES));
        assertNull(ranker.score(potential, null, request, NO_PREFERENCES));
        assertNotNull(ranker.score(potential, coDirected, request, NO_PREFERENCES));
    }

    @Test
    void balancesRepeatedGenresAndBreaksTiesByFilmId() {
        var first = scored(30, 2.0, 18);
        var sameGenre = scored(20, 1.9, 18);
        var otherGenre = scored(40, 1.8, 35);
        var tie = scored(50, 1.8, 35);

        var results = ranker.selectTop(List.of(first, sameGenre, otherGenre, tie), 3);

        assertEquals(List.of(30L, 40L, 20L), results.stream().map(pick -> pick.film().id()).toList());
    }

    private static RecommendationRequest request(boolean genres, boolean limitDark, Integer fromYear, Integer toYear,
                                                 Integer maxMinutes, String avoid) {
        return new RecommendationRequest(List.of(1L), genres, false, false, false, true, true, false, limitDark,
            fromYear, toYear, maxMinutes, 5, null, avoid);
    }

    private static SourceFilm source(Candidate... candidates) {
        return new SourceFilm(ANCHOR, ANCHOR_DETAILS, List.of(candidates));
    }

    private static Candidate candidate(long id, String title, Integer year) {
        return new Candidate(new FilmSummary(id, title, year, null, null), List.of(18));
    }

    private static Scored scored(long id, double score, int genre) {
        return new Scored(new FilmSummary(id, "Film " + id, 2001, null, null), score, List.of(genre), List.of());
    }
}
