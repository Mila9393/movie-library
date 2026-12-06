package be.movielibrary.library;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class DiscoveryFeedback {
    private final JdbcTemplate db;

    DiscoveryFeedback(JdbcTemplate db) {
        this.db = db;
    }

    List<Long> hiddenFilms(String email) {
        return db.queryForList("""
            select h.tmdb_id from hidden_film h join app_user u on u.id = h.user_id where u.email = ?
            """, Long.class, email);
    }

    void hide(String email, long tmdbId, HideReason reason) {
        db.update("""
            insert into hidden_film (user_id, tmdb_id, reason)
            select id, ?, ? from app_user where email = ?
            on conflict (user_id, tmdb_id) do update
            set reason = coalesce(excluded.reason, hidden_film.reason)
            """, tmdbId, reason == null ? null : reason.name(), email);
    }

    enum HideReason { POP_MOVIE }
}
