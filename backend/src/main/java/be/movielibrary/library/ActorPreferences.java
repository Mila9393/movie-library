package be.movielibrary.library;

import java.util.List;
import java.util.Set;
import java.util.HashSet;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class ActorPreferences {
    private final JdbcTemplate db;

    ActorPreferences(JdbcTemplate db) {
        this.db = db;
    }

    List<ActorChoice> cast(String email, long entry) {
        return db.query("""
            select a.id,
                   coalesce(case when m.original_language='ru' then a.name_ru end, a.name_en, a.name) as display_name,
                   exists (select 1 from favorite_actor f where f.user_id=e.user_id and f.actor_id=a.id),
                   exists (select 1 from entry_actor p where p.entry_id=e.id and p.actor_id=a.id)
            from library_entry e join app_user u on u.id=e.user_id
            join movie m on m.id=e.movie_id
            join movie_actor ma on ma.movie_id=m.id join actor a on a.id=ma.actor_id
            where u.email=? and e.id=? order by display_name, a.id
            """, (row, index) -> new ActorChoice(row.getInt(1), row.getString(2),
                row.getBoolean(3), row.getBoolean(4)), email, entry);
    }

    List<ActorChoice> favorites(String email) {
        return db.query("""
            select a.id, coalesce(a.name_en, a.name) as display_name from app_user u
            join favorite_actor f on f.user_id=u.id join actor a on a.id=f.actor_id
            where u.email=? order by display_name, a.id
            """, (row, index) -> new ActorChoice(row.getInt(1), row.getString(2), true, false), email);
    }

    @Transactional
    void update(String email, long entryId, int actorId, boolean favorite, boolean performance) {
        Long owner = db.query("""
            select e.user_id from library_entry e join app_user u on u.id=e.user_id
            join movie_actor ma on ma.movie_id=e.movie_id
            where u.email=? and e.id=? and ma.actor_id=?
            """, (row, index) -> row.getLong(1), email, entryId, actorId).stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Actor unavailable for this film."));
        if (favorite) {
            db.update("insert into favorite_actor (user_id, actor_id) values (?, ?) on conflict do nothing", owner, actorId);
        } else {
            db.update("delete from favorite_actor where user_id=? and actor_id=?", owner, actorId);
        }
        if (performance) {
            db.update("insert into entry_actor (entry_id, actor_id) values (?, ?) on conflict do nothing", entryId, actorId);
        } else {
            db.update("delete from entry_actor where entry_id=? and actor_id=?", entryId, actorId);
        }
    }

    void removeFavorite(String email, int actorId) {
        db.update("""
            delete from favorite_actor where user_id=(select id from app_user where email=?) and actor_id=?
            """, email, actorId);
    }

    Set<Integer> performanceActors(String email) {
        return new HashSet<>(db.queryForList("""
            select distinct p.actor_id from entry_actor p join library_entry e on e.id=p.entry_id
            join app_user u on u.id=e.user_id where u.email=?
            """, Integer.class, email));
    }

    record ActorChoice(int id, String name, boolean favorite, boolean likedPerformance) {}
}
