package be.movielibrary.library;

import be.movielibrary.account.Account;
import be.movielibrary.account.AccountRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CatalogWatchedTest {
    private static final String EMAIL = "viewer@example.invalid";
    private final LibraryEntryRepository entries = mock(LibraryEntryRepository.class);
    private final CatalogImportRepository imports = mock(CatalogImportRepository.class);
    private final CatalogImportService service = new CatalogImportService(mock(AccountRepository.class), entries, imports);

    @Test
    void returnsTheWatchedEntryForTheCurrentViewer() {
        var entry = watchedEntry();
        when(imports.markWatched(EMAIL, 12L)).thenReturn(true);
        when(entries.findByOwnerEmailAndMovieTmdbId(EMAIL, 12L)).thenReturn(Optional.of(entry));

        var saved = service.markWatched(EMAIL, 12L).orElseThrow();

        assertEquals(51L, saved.id());
        assertEquals(12L, saved.tmdbId());
        assertTrue(saved.impressions().watched());
    }

    @Test
    void anUnknownFilmNeedsImportBeforeReturningAnEntry() {
        when(imports.markWatched(EMAIL, 12L)).thenReturn(false);

        assertTrue(service.markWatched(EMAIL, 12L).isEmpty());
        verifyNoInteractions(entries);
    }

    @Test
    void returnsTheEntryAfterImportingANewWatchedFilm() {
        var entry = watchedEntry();
        var metadata = new CatalogFilmImport(entry.movie.details(), List.of());
        when(entries.findByOwnerEmailAndMovieTmdbId(EMAIL, 12L)).thenReturn(Optional.of(entry));

        var saved = service.importWatched(EMAIL, 12L, metadata);

        assertEquals(51L, saved.id());
        assertEquals(12L, saved.tmdbId());
        assertTrue(saved.impressions().watched());
        verify(imports).markWatched(EMAIL, 12L);
        verify(imports).saveCast(100L, List.of());
    }

    private LibraryEntry watchedEntry() {
        var movie = new Movie(new MovieInput("Film", null, null, null, 2001, null, null, null, null,
            null, null, null, null, "en"));
        movie.id = 100L;
        movie.tmdbId = 12L;
        var entry = new LibraryEntry(mock(Account.class), movie);
        entry.id = 51L;
        entry.watched = true;
        return entry;
    }
}
