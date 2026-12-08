package be.movielibrary.library;

import be.movielibrary.library.LibraryEntryRepository.CatalogEntryLink;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
class CatalogSearchResults {
    private final LibraryEntryRepository entries;

    CatalogSearchResults(LibraryEntryRepository entries) {
        this.entries = entries;
    }

    List<Film> forViewer(String email, List<FilmSummary> films) {
        if (films.isEmpty()) return List.of();

        var filmIds = films.stream().map(FilmSummary::id).distinct().toList();
        var entryIds = entries.findCatalogEntries(email, filmIds).stream()
            .collect(Collectors.toMap(CatalogEntryLink::getTmdbId, CatalogEntryLink::getEntryId));
        return films.stream().map(film -> new Film(film.id(), film.title(), film.year(), film.posterUrl(),
            film.overview(), entryIds.get(film.id()))).toList();
    }

    record Film(long id, String title, Integer year, String posterUrl, String overview, Long libraryEntryId) {}
}
