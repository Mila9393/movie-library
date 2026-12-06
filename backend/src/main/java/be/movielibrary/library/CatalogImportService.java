package be.movielibrary.library;

import be.movielibrary.account.AccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class CatalogImportService {
    private final AccountRepository accounts;
    private final LibraryEntryRepository entries;
    private final CatalogImportRepository imports;

    CatalogImportService(AccountRepository accounts, LibraryEntryRepository entries, CatalogImportRepository imports) {
        this.accounts = accounts;
        this.entries = entries;
        this.imports = imports;
    }

    @Transactional
    LibraryEntryView importFilm(String email, long tmdbId, CatalogFilmImport metadata, Impressions impressions) {
        long userId = accounts.findByEmail(email).orElseThrow().id();
        imports.saveFilm(tmdbId, metadata.movie());
        if (!imports.addEntry(userId, tmdbId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Film already in your library.");
        }
        var entry = entries.findByOwnerEmailAndMovieTmdbId(email, tmdbId).orElseThrow();
        imports.saveCast(entry.movie.internalId(), metadata.cast());
        if (impressions != null) {
            entry.update(impressions);
        }
        return LibraryEntryView.from(entry);
    }

    @Transactional
    boolean markWatched(String email, long tmdbId) {
        return imports.markWatched(email, tmdbId);
    }

    @Transactional
    void importWatched(String email, long tmdbId, CatalogFilmImport metadata) {
        imports.saveFilm(tmdbId, metadata.movie());
        imports.markWatched(email, tmdbId);
        var entry = entries.findByOwnerEmailAndMovieTmdbId(email, tmdbId).orElseThrow();
        imports.saveCast(entry.movie.internalId(), metadata.cast());
    }

    @Transactional
    void refreshCatalogLanguage(long tmdbId, CatalogFilmImport metadata) {
        imports.refreshFilmLanguage(tmdbId, metadata.movie());
        for (var actor : metadata.cast()) {
            imports.refreshActorNames(actor.id(), actor.english(), actor.russian());
        }
    }
}
