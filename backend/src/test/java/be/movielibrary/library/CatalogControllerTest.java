package be.movielibrary.library;

import java.security.Principal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CatalogControllerTest {
    private final TmdbClient catalog = mock(TmdbClient.class);
    private final CatalogImportService imports = mock(CatalogImportService.class);
    private final CatalogController controller = new CatalogController(catalog, imports, mock(CatalogSearchResults.class));
    private final Principal viewer = () -> "viewer@example.invalid";
    private final LibraryEntryView saved = new LibraryEntryView(51L, 12L, null, null, false);

    @Test
    void markingAKnownFilmWatchedReturnsItsCollectionEntryWithoutCallingTmdb() {
        when(imports.markWatched(viewer.getName(), 12L)).thenReturn(Optional.of(saved));

        assertSame(saved, controller.markWatched(viewer, 12L, "ru"));
        verifyNoInteractions(catalog);
    }

    @Test
    void importingANewWatchedFilmReturnsItsCollectionEntry() {
        var metadata = new CatalogFilmImport(null, List.of());
        when(imports.markWatched(viewer.getName(), 12L)).thenReturn(Optional.empty());
        when(catalog.metadataForImport(12L, "ru")).thenReturn(metadata);
        when(imports.importWatched(viewer.getName(), 12L, metadata)).thenReturn(saved);

        assertSame(saved, controller.markWatched(viewer, 12L, "ru"));
    }
}
