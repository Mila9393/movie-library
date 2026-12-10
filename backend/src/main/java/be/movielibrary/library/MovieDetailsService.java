package be.movielibrary.library;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class MovieDetailsService {
    private final LibraryEntryRepository entries;

    MovieDetailsService(LibraryEntryRepository entries) {
        this.entries = entries;
    }

    @Transactional
    LibraryEntryView update(String email, long id, MovieDetailsEdit edit) {
        LibraryEntry entry = findForUpdate(email, id);
        entry.personalDetails.update(edit);
        return LibraryEntryView.from(entry);
    }

    @Transactional
    LibraryEntryView restoreCatalogDetails(String email, long id) {
        LibraryEntry entry = findForUpdate(email, id);
        if (entry.movie.externalId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This film has no catalog details to restore.");
        }
        entry.personalDetails = new PersonalMovieDetails();
        return LibraryEntryView.from(entry);
    }

    private LibraryEntry findForUpdate(String email, long id) {
        return entries.findForDetailsUpdate(id, email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film not in your library."));
    }
}
