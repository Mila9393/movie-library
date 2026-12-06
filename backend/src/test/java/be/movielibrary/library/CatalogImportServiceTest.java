package be.movielibrary.library;

import be.movielibrary.account.Account;
import be.movielibrary.account.AccountRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CatalogImportServiceTest {
    @Test
    void duplicateImportKeepsTheConflictStatusAndSkipsCastChanges() {
        var accounts = mock(AccountRepository.class);
        var entries = mock(LibraryEntryRepository.class);
        var imports = mock(CatalogImportRepository.class);
        var account = mock(Account.class);
        var service = new CatalogImportService(accounts, entries, imports);
        var movie = new MovieInput("Film", null, null, null, 2001, null, null, null, null,
            null, null, null, null, "en");
        var data = new CatalogFilmImport(movie, List.of());
        when(accounts.findByEmail("viewer@example.invalid")).thenReturn(Optional.of(account));
        when(account.id()).thenReturn(1L);
        when(imports.addEntry(1L, 100L)).thenReturn(false);

        var duplicate = assertThrows(ResponseStatusException.class, () ->
            service.importFilm("viewer@example.invalid", 100L, data, null));

        assertEquals(HttpStatus.CONFLICT, duplicate.getStatusCode());
        verify(imports).saveFilm(100L, movie);
        verify(imports, never()).saveCast(anyLong(), anyList());
        verify(entries, never()).findByOwnerEmailAndMovieTmdbId("viewer@example.invalid", 100L);
    }
}
