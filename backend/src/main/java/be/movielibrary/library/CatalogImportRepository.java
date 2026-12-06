package be.movielibrary.library;

import be.movielibrary.library.CatalogFilmImport.CastName;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class CatalogImportRepository {
    private final JdbcTemplate db;

    CatalogImportRepository(JdbcTemplate db) {
        this.db = db;
    }

    boolean addEntry(long userId, long tmdbId) {
        return db.update("""
            insert into library_entry (user_id, movie_id)
            select ?, id from movie where tmdb_id = ?
            on conflict (user_id, movie_id) do nothing
            """, userId, tmdbId) != 0;
    }

    boolean markWatched(String email, long tmdbId) {
        return db.update("""
            insert into library_entry (user_id, movie_id, watched)
            select u.id, m.id, true from app_user u cross join movie m
            where u.email = ? and m.tmdb_id = ?
            on conflict (user_id, movie_id) do update set watched = true
            """, email, tmdbId) != 0;
    }

    void saveFilm(long tmdbId, MovieInput data) {
        db.update("""
            insert into movie (tmdb_id, title, title_en, title_ru, original_title, release_year, director,
               genres, description, poster_url, title_fr, description_en, description_ru, description_fr, original_language)
            values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            on conflict (tmdb_id) do update set
                original_language = excluded.original_language,
                title_ru = coalesce(movie.title_ru, excluded.title_ru),
                description_ru = coalesce(movie.description_ru, excluded.description_ru)
            where movie.original_language is null
            """, tmdbId, data.title(), data.titleEn(), data.titleRu(), data.originalTitle(), data.releaseYear(),
            data.director(), data.genres(), data.description(), data.posterUrl(), data.titleFr(),
            data.descriptionEn(), data.descriptionRu(), data.descriptionFr(), data.originalLanguage());
    }

    void saveCast(long movieId, List<CastName> cast) {
        for (var actor : cast) {
            db.update("""
                insert into actor (id, name, name_en, name_ru) values (?, ?, ?, ?)
                on conflict (id) do update set name_en = coalesce(actor.name_en, excluded.name_en),
                    name_ru = coalesce(actor.name_ru, excluded.name_ru)
                where actor.name_en is null or (actor.name_ru is null and excluded.name_ru is not null)
                """, actor.id(), actor.english(), actor.english(), actor.russian());
            db.update("insert into movie_actor (movie_id, actor_id) values (?, ?) on conflict do nothing",
                movieId, actor.id());
        }
    }

    List<Long> filmsMissingLanguage() {
        return db.queryForList("""
            select tmdb_id from movie where tmdb_id is not null and original_language is null order by id
            """, Long.class);
    }

    List<ActorToRefresh> actorsMissingNames() {
        return db.query("""
            select id, english_missing, russian_missing from (
                select a.id, a.name_en is null as english_missing,
                    a.name_ru is null and exists (
                        select 1 from movie_actor ma join movie m on m.id = ma.movie_id
                        where ma.actor_id = a.id and m.original_language = 'ru'
                    ) as russian_missing
                from actor a
            ) names where english_missing or russian_missing order by id
            """, (row, index) -> new ActorToRefresh(row.getInt(1), row.getBoolean(2), row.getBoolean(3)));
    }

    void refreshFilmLanguage(long tmdbId, MovieInput movie) {
        db.update("""
            update movie set original_language = ?, title_ru = coalesce(title_ru, ?),
                description_ru = coalesce(description_ru, ?)
            where tmdb_id = ? and original_language is null
            """, movie.originalLanguage(), movie.titleRu(), movie.descriptionRu(), tmdbId);
    }

    void refreshActorNames(int id, String english, String russian) {
        db.update("""
            update actor set name_en = coalesce(name_en, ?), name_ru = coalesce(name_ru, ?)
            where id = ? and (name_en is null or name_ru is null)
            """, english, russian, id);
    }

    record ActorToRefresh(int id, boolean englishMissing, boolean russianMissing) {}
}
