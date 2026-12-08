package be.movielibrary.library;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalog")
class CatalogController {
    private final TmdbClient catalog;
    private final CatalogImportService imports;
    private final CatalogSearchResults searchResults;

    CatalogController(TmdbClient catalog, CatalogImportService imports, CatalogSearchResults searchResults) {
        this.catalog = catalog;
        this.imports = imports;
        this.searchResults = searchResults;
    }

    @GetMapping("/status")
    Map<String, Boolean> status() {
        return Map.of("available", catalog.configured());
    }

    @GetMapping("/films")
    List<CatalogSearchResults.Film> search(Principal user, @RequestParam @NotBlank @Size(max = 160) String q,
                                           @RequestParam(required = false) @Min(1870) @Max(2200) Integer year,
                                           @RequestParam(defaultValue = "en") String lang) {
        return searchResults.forViewer(user.getName(), catalog.search(q, year, lang));
    }

    @GetMapping("/people")
    List<TmdbClient.PersonSummary> people(@RequestParam @NotBlank @Size(max = 120) String q,
                                         @RequestParam(defaultValue = "en") String lang) {
        return catalog.findPeople(q, lang);
    }

    @GetMapping("/people/{id}/films")
    List<CatalogSearchResults.Film> actorFilms(Principal user, @PathVariable @Positive int id,
                                               @RequestParam(defaultValue = "en") String lang) {
        return searchResults.forViewer(user.getName(), catalog.filmsWithActor(id, lang));
    }

    @GetMapping("/people/{id}/directed-films")
    List<CatalogSearchResults.Film> directorFilms(Principal user, @PathVariable @Positive int id,
                                                  @RequestParam(defaultValue = "en") String lang) {
        var films = catalog.directedFilms(id, lang).stream().map(RecommendationCatalog.Candidate::film).toList();
        return searchResults.forViewer(user.getName(), films);
    }

    @GetMapping("/films/{id}")
    MovieInput details(@PathVariable @Positive long id, @RequestParam(defaultValue = "en") String lang) {
        return catalog.details(id, lang);
    }

    @PostMapping("/films/{id}/save")
    ResponseEntity<LibraryEntryView> save(Principal user, @PathVariable @Positive long id,
        @RequestParam(defaultValue = "en") String lang, @Valid @RequestBody Impressions impressions) {
        var film = imports.importFilm(user.getName(), id, catalog.metadataForImport(id, lang), impressions);
        return ResponseEntity.created(URI.create("/api/library/" + film.id())).body(film);
    }

    @PutMapping("/films/{id}/watched")
    LibraryEntryView markWatched(Principal user, @PathVariable @Positive long id,
                                 @RequestParam(defaultValue = "en") String lang) {
        return imports.markWatched(user.getName(), id)
            .orElseGet(() -> imports.importWatched(user.getName(), id, catalog.metadataForImport(id, lang)));
    }
}
