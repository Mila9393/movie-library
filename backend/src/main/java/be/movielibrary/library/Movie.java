package be.movielibrary.library;

import jakarta.persistence.*;

@Entity
@Table(name = "movie")
class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long tmdbId;
    String title;
    String titleEn;
    String titleRu;
    String originalTitle;
    Integer releaseYear;
    String director;
    String genres;
    String description;
    String posterUrl;
    String titleFr;
    String descriptionEn;
    String descriptionRu;
    String descriptionFr;
    String originalLanguage;

    protected Movie() {}

    Movie(MovieInput data) {
        title = data.title().strip();
        titleEn = data.titleEn();
        titleRu = data.titleRu();
        originalTitle = data.originalTitle();
        releaseYear = data.releaseYear();
        director = data.director();
        genres = data.genres();
        description = data.description();
        posterUrl = LibraryService.posterUrl(data.posterUrl());
        titleFr = data.titleFr();
        descriptionEn = data.descriptionEn();
        descriptionRu = data.descriptionRu();
        descriptionFr = data.descriptionFr();
        originalLanguage = data.originalLanguage();
    }

    long internalId() { return id; }

    Long externalId() { return tmdbId; }

    MovieInput details() {
        return new MovieInput(title, titleEn, titleRu, originalTitle, releaseYear, director,
            genres, description, posterUrl, titleFr, descriptionEn, descriptionRu, descriptionFr, originalLanguage);
    }
}
