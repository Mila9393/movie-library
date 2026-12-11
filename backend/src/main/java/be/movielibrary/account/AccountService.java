package be.movielibrary.account;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static be.movielibrary.account.AccountEmailLinks.Purpose.INVITE;
import static be.movielibrary.account.AccountEmailLinks.Purpose.VERIFY;
import static be.movielibrary.account.AccountSettings.normalizeEmail;

@Service
class AccountService {
    private final AccountRepository accounts;
    private final PasswordEncoder passwords;
    private final JwtEncoder tokens;
    private final AccountSettings settings;
    private final AccountEmailLinks links;
    private final AccountMail mail;
    private final String unusedPasswordHash;

    AccountService(AccountRepository accounts, PasswordEncoder passwords, JwtEncoder tokens,
                   AccountSettings settings, AccountEmailLinks links, AccountMail mail) {
        this.accounts = accounts;
        this.passwords = passwords;
        this.tokens = tokens;
        this.settings = settings;
        this.links = links;
        this.mail = mail;
        this.unusedPasswordHash = passwords.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public AccountView register(String name, String submittedEmail, String password, String invitation) {
        String email = normalizeEmail(submittedEmail);
        boolean invited = invitation != null && !invitation.isBlank();
        if (settings.inviteOnly() && !invited) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Registration requires an invitation.");
        }
        if (invited) links.consume(invitation, INVITE, email);
        Account account = new Account(name.strip(), email, encodeNewPassword(password));
        if (invited) account.verifyEmail();
        try {
            accounts.saveAndFlush(account);
        } catch (DataIntegrityViolationException conflict) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered.");
        }
        if (!account.emailVerified() && mail.available()) links.issue(email, account.id(), VERIFY);
        return view(account);
    }

    String login(String submittedEmail, String password) {
        if (!fitsBcrypt(password)) throw invalidCredentials();
        String email = normalizeEmail(submittedEmail);
        var account = accounts.findByEmail(email);
        String storedHash = account.map(Account::passwordHash).orElse(unusedPasswordHash);
        if (!passwords.matches(password, storedHash) || account.isEmpty() || !account.get().enabled()) {
            throw invalidCredentials();
        }
        Account current = account.get();
        if (settings.requireVerifiedEmail() && !current.emailVerified()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Confirm your email before signing in.");
        }
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(AccountConfiguration.ISSUER)
            .audience(List.of(AccountConfiguration.AUDIENCE)).subject(email)
            .claim("uid", current.id()).claim("version", current.sessionVersion())
            .issuedAt(now).expiresAt(now.plusSeconds(1800)).build();
        return tokens.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
    }

    AccountView profile(String email) {
        return accounts.findByEmail(email).map(this::view)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    AccountView view(Account account) {
        return new AccountView(account.id(), account.name(), account.email(),
            account.emailVerified(), account.enabled(), settings.isOwner(account));
    }

    String encodeNewPassword(String password) {
        if (password.length() < 12 || !fitsBcrypt(password) || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use at least 12 characters and at most 72 UTF-8 bytes.");
        }
        return passwords.encode(password);
    }

    void requirePassword(Account account, String password) {
        if (!fitsBcrypt(password) || !passwords.matches(password, account.passwordHash())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Incorrect current password.");
        }
    }

    private static boolean fitsBcrypt(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    private static ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
    }

    record AccountView(long id, String name, String email, boolean emailVerified, boolean enabled, boolean owner) {}
}
