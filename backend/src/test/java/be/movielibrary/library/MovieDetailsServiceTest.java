package be.movielibrary.library;

import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static be.movielibrary.library.MovieDetailsEdit.Field.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MovieDetailsServiceTest {
    private final LibraryEntryRepository entries = mock(LibraryEntryRepository.class);
    private final MovieDetailsService service = new MovieDetailsService(entries);

    @Test
    void personalEditsAndRestorationKeepTheSharedMovieAndImpressions() {
        Movie source = movie();
        source.tmdbId = 24L;
        LibraryEntry viewer = entry(1, source);
        LibraryEntry friend = entry(2, source);
        when(entries.findForDetailsUpdate(1, "viewer@example.test")).thenReturn(Optional.of(viewer));
        viewer.rating = 9;
        viewer.favorite = true;
        viewer.note = "Personal note";

        var edited = service.update("viewer@example.test", 1,
            new MovieDetailsEdit(" My title ", 2011, null, "My description", Set.of(TITLE, RELEASE_YEAR, DESCRIPTION)));
        var friendView = LibraryEntryView.from(friend);

        assertEquals(1, edited.id());
        assertEquals(24L, edited.tmdbId());
        assertEquals("My title", edited.movie().titleRu());
        assertEquals("My description", edited.movie().descriptionFr());
        assertEquals(2011, edited.movie().releaseYear());
        assertEquals("Catalog director", edited.movie().director());
        assertEquals("Original title", friendView.movie().title());
        assertEquals(2001, friendView.movie().releaseYear());
        assertEquals(9, edited.impressions().rating());
        assertEquals("Personal note", edited.impressions().note());
        assertTrue(edited.impressions().favorite());

        var restored = service.restoreCatalogDetails("viewer@example.test", 1);
        assertEquals(friendView.movie(), restored.movie());
        assertEquals(edited.impressions(), restored.impressions());
        assertFalse(restored.detailsEdited());
    }

    @Test
    void editingManualCardCanClearOptionalFieldsAndKeepsUntouchedMetadata() {
        LibraryEntry entry = entry(3, movie());
        when(entries.findForDetailsUpdate(3, "viewer@example.test")).thenReturn(Optional.of(entry));

        var edited = service.update("viewer@example.test", 3,
            new MovieDetailsEdit(null, null, null, null, Set.of(RELEASE_YEAR, DIRECTOR)));
        assertNull(edited.movie().releaseYear());
        assertEquals("", edited.movie().director());
        assertEquals("Catalog description", edited.movie().description());
        assertEquals("Original title", edited.movie().title());
    }

    @Test
    void editingAnEntryOutsideTheCurrentCollectionFails() {
        when(entries.findForDetailsUpdate(1, "other@example.test")).thenReturn(Optional.empty());
        var exception = assertThrows(ResponseStatusException.class, () -> service.update("other@example.test", 1,
            new MovieDetailsEdit("Other title", null, null, null, Set.of(TITLE))));
        assertEquals(404, exception.getStatusCode().value());
    }

    private static LibraryEntry entry(long id, Movie movie) {
        var entry = new LibraryEntry(null, movie);
        entry.id = id;
        return entry;
    }

    private static Movie movie() {
        return new Movie(new MovieInput("Original title", "English title", "Russian title", null,
            2001, "Catalog director", "Drama", "Catalog description", null, null, null, null, null, "en"));
    }
}
