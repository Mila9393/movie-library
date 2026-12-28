package be.movielibrary.account;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import be.movielibrary.account.RefreshTokenRepository.Session;

@Service
class RefreshTokenService {
    private static final Duration REMEMBERED = Duration.ofDays(30);
    private static final Duration BROWSER = Duration.ofDays(1);
    private final RefreshTokenRepository sessions;
    private final AccountRepository accounts;
    private final AccountSettings settings;
    private final AccessTokens accessTokens;

    RefreshTokenService(RefreshTokenRepository sessions, AccountRepository accounts,
                        AccountSettings settings, AccessTokens accessTokens) {
        this.sessions = sessions;
        this.accounts = accounts;
        this.settings = settings;
        this.accessTokens = accessTokens;
    }

    @Transactional
    public Grant start(Account account, boolean remember, String previous) {
        revoke(previous);
        String token = OpaqueToken.generate();
        var session = new Session(UUID.randomUUID().toString(), account.id(), account.sessionVersion(), remember,
            OffsetDateTime.now(ZoneOffset.UTC).plus(remember ? REMEMBERED : BROWSER));
        sessions.insert(session, OpaqueToken.hash(token));
        return grant(session, account, token);
    }

    @Transactional
    public Grant refresh(String token, String expectedSession) {
        if (token == null || token.length() != 43) throw expired();
        String next = OpaqueToken.generate();
        Session session = sessions.rotate(OpaqueToken.hash(token), OpaqueToken.hash(next))
            .orElseThrow(RefreshTokenService::expired);
        // Never replay an operation under a different account after a login in another tab.
        if (expectedSession != null && !session.id().equals(expectedSession)) throw expired();
        Account account = accounts.findById(session.accountId())
            .filter(a -> a.enabled() && a.sessionVersion() == session.sessionVersion()
                && (!settings.requireVerifiedEmail() || a.emailVerified()))
            .orElseThrow(RefreshTokenService::expired);
        return grant(session, account, next);
    }

    void revoke(String token) {
        if (token != null && token.length() == 43) sessions.delete(OpaqueToken.hash(token));
    }

    private Grant grant(Session session, Account account, String token) {
        return new Grant(accessTokens.issue(account, session.id()), token, session);
    }

    private static ResponseStatusException expired() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in again.");
    }

    record Grant(String access, String refresh, Session session) {}
}
