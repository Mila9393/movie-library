package be.movielibrary.library;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/library")
class LibraryController {
    private final LibraryService service;
    private final MovieDetailsService movieDetails;

    LibraryController(LibraryService service, MovieDetailsService movieDetails) {
        this.service = service;
        this.movieDetails = movieDetails;
    }

    @GetMapping
    LibraryService.LibraryPage list(Principal user, @RequestParam(required = false) @Size(max = 250) String q,
                                    @RequestParam(defaultValue = "all") String tab,
                                    @RequestParam(required = false) String genre,
                                    @RequestParam(required = false) Integer year,
                                    @RequestParam(required = false) Integer minRating,
                                    @RequestParam(defaultValue = "recent") String sort,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "false") boolean actors,
                                    @RequestParam(defaultValue = "false") boolean tmdbOnly) {
        return service.list(user.getName(),
            new LibraryService.LibraryQuery(q, tab, genre, year, minRating, sort, page, actors, tmdbOnly));
    }

    @GetMapping("/genres")
    List<String> mainGenres(Principal user) {
        return service.mainGenres(user.getName());
    }

    @PostMapping
    ResponseEntity<LibraryEntryView> create(Principal user, @Valid @RequestBody AddFilm request) {
        var saved = service.add(user.getName(), request.movie(), request.impressions());
        return ResponseEntity.created(URI.create("/api/library/" + saved.id())).body(saved);
    }

    @GetMapping("/{id}")
    LibraryEntryView get(Principal user, @PathVariable long id) {
        return service.get(user.getName(), id);
    }

    @PutMapping("/{id}")
    LibraryEntryView update(Principal user, @PathVariable long id, @Valid @RequestBody Impressions data) {
        return service.update(user.getName(), id, data);
    }

    @PatchMapping("/{id}/details")
    LibraryEntryView updateDetails(Principal user, @PathVariable long id, @Valid @RequestBody MovieDetailsEdit data) {
        return movieDetails.update(user.getName(), id, data);
    }

    @DeleteMapping("/{id}/details")
    LibraryEntryView restoreCatalogDetails(Principal user, @PathVariable long id) {
        return movieDetails.restoreCatalogDetails(user.getName(), id);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(Principal user, @PathVariable long id) {
        service.delete(user.getName(), id);
        return ResponseEntity.noContent().build();
    }

    record AddFilm(@NotNull @Valid MovieInput movie, @Valid Impressions impressions) {}
}
