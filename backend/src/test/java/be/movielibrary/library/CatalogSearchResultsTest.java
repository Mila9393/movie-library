package be.movielibrary.library;

import be.movielibrary.library.LibraryEntryRepository.CatalogEntryLink;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CatalogSearchResultsTest {
    private final LibraryEntryRepository entries = mock(LibraryEntryRepository.class);
    private final CatalogSearchResults searchResults = new CatalogSearchResults(entries);

    @Test
    void includesOverviewAndMarksOnlyFilmsSavedByTheViewer() {
        var saved = mock(CatalogEntryLink.class);
        when(saved.getEntryId()).thenReturn(51L);
        when(saved.getTmdbId()).thenReturn(12L);
        when(entries.findCatalogEntries("viewer@example.invalid", List.of(12L, 24L))).thenReturn(List.of(saved));
        var films = List.of(new FilmSummary(12L, "First", 1997, "/first.jpg", "First overview"),
            new FilmSummary(24L, "Second", 2000, null, "Second overview"));

        var results = searchResults.forViewer("viewer@example.invalid", films);

        assertEquals(51L, results.getFirst().libraryEntryId());
        assertEquals("First overview", results.getFirst().overview());
        assertNull(results.getLast().libraryEntryId());
    }

    @Test
    void doesNotLookUpCollectionEntriesForAnEmptyResult() {
        assertEquals(List.of(), searchResults.forViewer("viewer@example.invalid", List.of()));
        verifyNoInteractions(entries);
    }
}
