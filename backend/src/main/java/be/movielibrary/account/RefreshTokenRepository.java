package be.movielibrary.account;

import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class RefreshTokenRepository {
    private final JdbcClient jdbc;

    RefreshTokenRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    record Session(String id, long accountId, long sessionVersion, boolean remembered, OffsetDateTime expiresAt) {}

    void insert(Session session, String hash) {
        jdbc.sql("delete from browser_session where expires_at <= now()").update();
        jdbc.sql("""
            insert into browser_session(id, account_id, session_version, token_hash, remembered, expires_at)
            values (?, ?, ?, ?, ?, ?)
            """).params(session.id(), session.accountId(), session.sessionVersion(), hash,
                session.remembered(), session.expiresAt()).update();
    }

    // Only the first request can exchange a given token, even across server instances.
    Optional<Session> rotate(String previousHash, String nextHash) {
        return jdbc.sql("""
            update browser_session set token_hash = ?
            where token_hash = ? and expires_at > now()
            returning id, account_id, session_version, remembered, expires_at
            """).params(nextHash, previousHash).query(Session.class).optional();
    }

    void delete(String hash) {
        jdbc.sql("delete from browser_session where token_hash = ?").param(hash).update();
    }
}
