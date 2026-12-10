package be.movielibrary.library;

import be.movielibrary.library.RecommendationRanker.Anchor;
import be.movielibrary.library.RecommendationRanker.FilmTitle;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class RecommendationLibrary {
    private final JdbcTemplate db;

    RecommendationLibrary(JdbcTemplate db) {
        this.db = db;
    }

    Optional<Anchor> findAnchor(String email, long entryId) {
        return db.query("""
            select m.tmdb_id, coalesce(e.edited_title, m.title), e.rating, e.liked, e.disliked
            from library_entry e join app_user u on u.id=e.user_id join movie m on m.id=e.movie_id
            where u.email=? and e.id=? and m.tmdb_id is not null
            """, (row, index) -> new Anchor(row.getLong(1), row.getString(2), row.getObject(3, Integer.class),
                row.getString(4), row.getString(5)), email, entryId).stream().findFirst();
    }

    Set<Long> savedCatalogIds(String email) {
        return new HashSet<>(db.queryForList("""
            select m.tmdb_id from movie m join library_entry e on m.id=e.movie_id
            join app_user u on u.id=e.user_id
            where u.email=? and m.tmdb_id is not null
            """, Long.class, email));
    }

    Set<FilmTitle> savedManualTitles(String email) {
        return new HashSet<>(db.query("""
            select details.release_year, names.title
            from library_entry e join movie m on m.id=e.movie_id join app_user u on u.id=e.user_id
            cross join lateral (select case when e.edited_year_set then e.edited_release_year
                else m.release_year end as release_year) details
            cross join lateral unnest(array[e.edited_title, m.title, m.title_en, m.title_ru, m.title_fr, m.original_title]) as names(title)
            where u.email=? and m.tmdb_id is null and details.release_year is not null and names.title is not null
            """, (row, index) -> FilmTitle.of(row.getInt(1), row.getString(2)), email));
    }
}
