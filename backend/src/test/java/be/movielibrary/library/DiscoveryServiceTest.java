package be.movielibrary.library;

import be.movielibrary.library.RecommendationCatalog.Candidate;
import be.movielibrary.library.RecommendationCatalog.CastMember;
import be.movielibrary.library.RecommendationCatalog.Director;
import be.movielibrary.library.RecommendationCatalog.FilmDetails;
import be.movielibrary.library.RecommendationPick.Reason;
import be.movielibrary.library.RecommendationRanker.Anchor;
import be.movielibrary.library.RecommendationRanker.FilmTitle;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DiscoveryServiceTest {
    private static final String EMAIL = "viewer@example.invalid";
    private final RecommendationCatalog catalog = mock(RecommendationCatalog.class);
    private final RecommendationLibrary library = mock(RecommendationLibrary.class);
    private final ActorPreferences actors = mock(ActorPreferences.class);
    private final DiscoveryFeedback feedback = mock(DiscoveryFeedback.class);
    private final DiscoveryService discovery = new DiscoveryService(catalog, library, actors, feedback,
        new RecommendationRanker(List.of(new ActorPreferenceRule(), new GenreMatchRule())));

    @Test
    void filtersSavedAndHiddenFilmsAndKeepsActorSignalsIndependent() {
        when(library.findAnchor(EMAIL, 10)).thenReturn(Optional.of(new Anchor(1, "Anchor", null, null, null)));
        when(library.savedCatalogIds(EMAIL)).thenReturn(Set.of(1L, 2L, 3L, 4L));
        when(library.savedManualTitles(EMAIL)).thenReturn(Set.of(FilmTitle.of(2001, "Ёлка")));
        when(feedback.hiddenFilms(EMAIL)).thenReturn(List.of(5L));
        when(actors.performanceActors(EMAIL)).thenReturn(Set.of(99));
        when(catalog.recommendationDetails(1)).thenReturn(details("Anchor", List.of()));
        when(catalog.recommendationDetails(6)).thenReturn(new FilmDetails(2001, List.of("Alternate title", "елка"),
            List.of(), List.of(), List.of(), List.of(), 90));
        when(catalog.recommendationDetails(7)).thenReturn(details("Visible", List.of(new CastMember(99, "Example Actor"))));
        when(catalog.recommendations(1, "ru")).thenReturn(List.of(candidate(1), candidate(2), candidate(3),
            candidate(4), candidate(5), candidate(6), candidate(7)));

        var picks = discovery.find(EMAIL, request(List.of(10L, 10L), false, true), "ru");

        assertEquals(List.of(7L), picks.stream().map(pick -> pick.film().id()).toList());
        assertEquals(List.of(new Reason("anchor", "Anchor"), new Reason("performance", "Example Actor")),
            picks.getFirst().reasons());
        verify(catalog).recommendations(1, "ru");
        verify(actors, never()).favorites(EMAIL);
        for (long excluded = 2; excluded <= 5; excluded++) {
            verify(catalog, never()).recommendationDetails(excluded);
        }
    }

    @Test
    void usesTheDirectorsFilmographyAndExcludesOtherDirectors() {
        var fellini = List.of(new Director(12, "Federico Fellini"));
        when(library.findAnchor(EMAIL, 10)).thenReturn(Optional.of(new Anchor(1, "One", null, null, null)));
        when(library.findAnchor(EMAIL, 11)).thenReturn(Optional.of(new Anchor(2, "Two", null, null, null)));
        when(feedback.hiddenFilms(EMAIL)).thenReturn(List.of());
        when(catalog.recommendationDetails(1)).thenReturn(new FilmDetails(2001, List.of("One"), fellini,
            List.of(), List.of(), List.of(), 90));
        when(catalog.recommendationDetails(2)).thenReturn(new FilmDetails(2001, List.of("Two"), fellini,
            List.of(), List.of(), List.of(), 90));
        when(catalog.directedFilms(12, "ru")).thenReturn(List.of(candidate(1), candidate(2), candidate(3), candidate(4)));
        when(catalog.recommendationDetails(3)).thenReturn(details("Other director", List.of()));
        when(catalog.recommendationDetails(4)).thenReturn(new FilmDetails(2001, List.of("Match"), fellini,
            List.of(), List.of(), List.of(), 90));

        var request = new RecommendationRequest(List.of(10L, 11L), false, false, true, false, false, false, false,
            false, null, null, null, 5, null, null);
        var picks = discovery.find(EMAIL, request, "ru");

        assertEquals(List.of(4L), picks.stream().map(pick -> pick.film().id()).toList());
        verify(catalog).directedFilms(12, "ru");
        verify(catalog, never()).recommendations(1, "ru");
        verify(catalog, never()).recommendations(2, "ru");
    }

    @Test
    void reportsAnUnavailableAnchorAndPreservesTheCatalogErrorForAnchorFailures() {
        when(library.findAnchor(EMAIL, 10)).thenReturn(Optional.empty());

        var missing = assertThrows(ResponseStatusException.class,
            () -> discovery.find(EMAIL, request(List.of(10L), false, false), "en"));
        assertEquals(HttpStatus.BAD_REQUEST, missing.getStatusCode());
        verifyNoInteractions(catalog);

        when(library.findAnchor(EMAIL, 10)).thenReturn(Optional.of(new Anchor(1, "Anchor", null, null, null)));
        when(catalog.recommendationDetails(1)).thenThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY));

        var unavailable = assertThrows(ResponseStatusException.class,
            () -> discovery.find(EMAIL, request(List.of(10L), false, false), "en"));
        assertEquals(HttpStatus.BAD_GATEWAY, unavailable.getStatusCode());
    }

    private static RecommendationRequest request(List<Long> entries, boolean favorites, boolean performances) {
        return new RecommendationRequest(entries, false, false, false, false, favorites, performances, false, false,
            null, null, null, 5, null, null);
    }

    private static Candidate candidate(long id) {
        return new Candidate(new FilmSummary(id, "Film " + id, 2001, null, null), List.of());
    }

    private static FilmDetails details(String title, List<CastMember> cast) {
        return new FilmDetails(2001, List.of(title), List.of(), List.of(), List.of(), cast, 90);
    }
}
