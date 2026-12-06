package be.movielibrary.library;

import jakarta.validation.constraints.*;

public record MovieInput(
    @NotBlank @Size(max = 250) String title,
    @Size(max = 250) String titleEn,
    @Size(max = 250) String titleRu,
    @Size(max = 250) String originalTitle,
    @Min(1870) @Max(2200) Integer releaseYear,
    @Size(max = 250) String director,
    @Size(max = 400) String genres,
    @Size(max = 8000) String description,
    @Size(max = 2000) String posterUrl,
    @Size(max = 250) String titleFr,
    @Size(max = 8000) String descriptionEn,
    @Size(max = 8000) String descriptionRu,
    @Size(max = 8000) String descriptionFr,
    @Pattern(regexp = "[a-z]{2}") String originalLanguage
) {
    MovieInput withRussianTranslationFrom(MovieInput russian) {
        return new MovieInput(title, titleEn, titleRu == null ? russian.titleRu : titleRu, originalTitle,
            releaseYear, director, genres, description, posterUrl, titleFr, descriptionEn,
            descriptionRu == null ? russian.descriptionRu : descriptionRu, descriptionFr, originalLanguage);
    }
}
