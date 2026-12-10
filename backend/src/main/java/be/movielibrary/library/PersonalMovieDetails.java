package be.movielibrary.library;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import static be.movielibrary.library.MovieDetailsEdit.Field.*;

@Embeddable
class PersonalMovieDetails {
    @Column(name = "edited_title")
    private String title;

    @Column(name = "edited_release_year")
    private Integer releaseYear;

    @Column(name = "edited_year_set", nullable = false)
    private boolean yearSet;

    @Column(name = "edited_director")
    private String director;

    @Column(name = "edited_description")
    private String description;

    void update(MovieDetailsEdit edit) {
        if (edit.includes(TITLE)) {
            title = edit.title().strip();
        }
        if (edit.includes(RELEASE_YEAR)) {
            releaseYear = edit.releaseYear();
            yearSet = true;
        }
        if (edit.includes(DIRECTOR)) {
            director = editedText(edit.director());
        }
        if (edit.includes(DESCRIPTION)) {
            description = editedText(edit.description());
        }
    }

    boolean hasChanges() {
        return title != null || yearSet || director != null || description != null;
    }

    MovieInput applyTo(MovieInput source) {
        if (!hasChanges()) {
            return source;
        }
        return new MovieInput(valueOrSource(title, source.title()), valueOrSource(title, source.titleEn()),
            valueOrSource(title, source.titleRu()), source.originalTitle(),
            yearSet ? releaseYear : source.releaseYear(), valueOrSource(director, source.director()),
            source.genres(), valueOrSource(description, source.description()), source.posterUrl(),
            valueOrSource(title, source.titleFr()), valueOrSource(description, source.descriptionEn()),
            valueOrSource(description, source.descriptionRu()), valueOrSource(description, source.descriptionFr()),
            source.originalLanguage());
    }

    private static String valueOrSource(String edited, String source) {
        return edited == null ? source : edited;
    }

    // An empty string represents a deliberate removal of a value.
    private static String editedText(String value) {
        return value == null ? "" : value.strip();
    }
}
