package be.movielibrary.account;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class AccountService {
    private final AccountRepository accounts;
    private final PasswordEncoder passwords;
    private final JwtEncoder tokens;
    private final String unusedPasswordHash;

    AccountService(AccountRepository accounts, PasswordEncoder passwords, JwtEncoder tokens) {
        this.accounts = accounts;
        this.passwords = passwords;
        this.tokens = tokens;
        this.unusedPasswordHash = passwords.encode(UUID.randomUUID().toString());
    }

    AccountView register(String name, String submittedEmail, String password) {
        String email = normalize(submittedEmail);
        validatePasswordSize(password);
        if (accounts.findByEmail(email).isPresent()) {
            throw duplicateEmail();
        }
        try {
            return view(accounts.saveAndFlush(new Account(name.strip(), email, passwords.encode(password))));
        } catch (DataIntegrityViolationException conflict) {
            if (accounts.findByEmail(email).isPresent()) {
                throw duplicateEmail();
            }
            throw conflict;
        }
    }

    String login(String submittedEmail, String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw invalidCredentials();
        }
        String email = normalize(submittedEmail);
        var account = accounts.findByEmail(email);
        String storedHash = account.map(Account::passwordHash).orElse(unusedPasswordHash);
        if (!passwords.matches(password, storedHash) || account.isEmpty()) {
            throw invalidCredentials();
        }
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(AccountConfiguration.ISSUER)
            .audience(List.of(AccountConfiguration.AUDIENCE)).subject(email)
            .issuedAt(now).expiresAt(now.plusSeconds(1800)).build();
        return tokens.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
    }

    AccountView profile(String email) {
        return accounts.findByEmail(email).map(this::view)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private AccountView view(Account account) {
        return new AccountView(account.id(), account.name(), account.email());
    }

    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static void validatePasswordSize(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password exceeds 72 UTF-8 bytes.");
        }
    }

    private static ResponseStatusException duplicateEmail() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered.");
    }

    private static ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
    }

    record AccountView(long id, String name, String email) {}
}
