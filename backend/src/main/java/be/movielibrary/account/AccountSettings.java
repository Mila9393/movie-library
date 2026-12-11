package be.movielibrary.account;

import java.net.URI;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
record AccountSettings(String ownerEmail, boolean inviteOnly, boolean requireVerifiedEmail, URI publicUrl) {
    AccountSettings(
        @Value("${movie.accounts.owner-email}") String ownerEmail,
        @Value("${movie.accounts.invite-only}") boolean inviteOnly,
        @Value("${movie.accounts.require-verified-email}") boolean requireVerifiedEmail,
        @Value("${movie.accounts.public-url}") URI publicUrl
    ) {
        this.ownerEmail = normalizeEmail(ownerEmail);
        this.inviteOnly = inviteOnly;
        this.requireVerifiedEmail = requireVerifiedEmail;
        this.publicUrl = publicUrl;
        if (publicUrl.getHost() == null || publicUrl.getRawFragment() != null
            || publicUrl.getRawQuery() != null || publicUrl.getRawUserInfo() != null
            || (!"https".equals(publicUrl.getScheme()) && !isLocalHttp(publicUrl))) {
            throw new IllegalArgumentException("Set MOVIE_PUBLIC_URL to an HTTPS URL or a local HTTP URL.");
        }
    }

    boolean isOwner(Account account) {
        return account.enabled() && account.emailVerified() && ownerEmail.equals(account.email());
    }

    static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static boolean isLocalHttp(URI url) {
        return "http".equals(url.getScheme())
            && ("127.0.0.1".equals(url.getHost()) || "localhost".equals(url.getHost()));
    }
}
