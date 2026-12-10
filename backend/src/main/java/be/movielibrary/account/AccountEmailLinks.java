package be.movielibrary.account;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
class AccountEmailLinks {
    private final JdbcClient jdbc;
    private final ApplicationEventPublisher events;
    private final SecureRandom random = new SecureRandom();

    AccountEmailLinks(JdbcClient jdbc, ApplicationEventPublisher events) {
        this.jdbc = jdbc;
        this.events = events;
    }

    boolean issue(String email, Long accountId, Purpose purpose) {
        return issue(email, accountId, purpose, false);
    }

    boolean issueFirstOwnerInvitation(String email) {
        return issue(email, null, Purpose.INVITE, true);
    }

    private boolean issue(String email, Long accountId, Purpose purpose, boolean preserveValidLink) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        int stored = jdbc.sql("""
            insert into account_email_link(email, purpose, account_id, token_hash, issued_at, expires_at)
            values (:email, :purpose, :accountId, :hash, now(), now() + (:minutes * interval '1 minute'))
            on conflict (email, purpose) do update set
                account_id = excluded.account_id, token_hash = excluded.token_hash,
                issued_at = excluded.issued_at, expires_at = excluded.expires_at
            where account_email_link.issued_at <= now() - interval '1 minute'
              and (not :preserveValidLink or account_email_link.expires_at <= now())
            """)
            .param("email", email).param("purpose", purpose.name()).param("accountId", accountId)
            .param("hash", hash(token)).param("minutes", purpose.minutes)
            .param("preserveValidLink", preserveValidLink)
            .update();
        if (stored == 0) return false;
        events.publishEvent(new Issued(email, purpose, token));
        return true;
    }

    long accountId(String token, Purpose purpose) {
        return jdbc.sql("""
            select account_id from account_email_link
            where token_hash = :hash and purpose = :purpose and expires_at > now()
            """).param("hash", hash(token)).param("purpose", purpose.name())
            .query(Long.class).optional().orElseThrow(AccountEmailLinks::invalidLink);
    }

    void consume(String token, Purpose purpose, String email) {
        int deleted = jdbc.sql("""
            delete from account_email_link
            where token_hash = :hash and purpose = :purpose and email = :email and expires_at > now()
            """).param("hash", hash(token)).param("purpose", purpose.name()).param("email", email)
            .update();
        if (deleted != 1) throw invalidLink();
    }

    void remove(String email, Purpose purpose) {
        jdbc.sql("delete from account_email_link where email = :email and purpose = :purpose")
            .param("email", email).param("purpose", purpose.name()).update();
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }

    static ResponseStatusException invalidLink() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "The email link is invalid or has expired.");
    }

    enum Purpose {
        VERIFY(1440), RESET(30), INVITE(1440);
        final int minutes;

        Purpose(int minutes) {
            this.minutes = minutes;
        }
    }

    record Issued(String email, Purpose purpose, String token) {}
}
