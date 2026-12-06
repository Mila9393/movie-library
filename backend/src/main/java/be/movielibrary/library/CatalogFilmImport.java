package be.movielibrary.library;

import java.util.List;

record CatalogFilmImport(MovieInput movie, List<CastName> cast) {
    record CastName(int id, String english, String russian) {}
}
