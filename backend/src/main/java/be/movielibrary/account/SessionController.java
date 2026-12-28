package be.movielibrary.account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import java.time.Duration;
import java.time.Instant;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static be.movielibrary.account.AccountEmailLinks.Purpose.RESET;
import static be.movielibrary.account.AccountEmailLinks.Purpose.VERIFY;
import be.movielibrary.account.AccountRequests.CurrentPassword;
import be.movielibrary.account.AccountRequests.EmailAddress;

@RestController
class SessionController {
    private static final String EMAIL_TOKEN = "[A-Za-z0-9_-]{43}";

    private static final String COOKIE = "movie_refresh";
    private final RefreshTokenService sessions;
    private final AccountService accounts;
    private final AccountLifecycle lifecycle;
    private final AccountMail mail;
    private final AccountSettings settings;

    SessionController(AccountService accounts, AccountLifecycle lifecycle, AccountMail mail, AccountSettings settings, RefreshTokenService sessions) {
        this.sessions = sessions;
        this.accounts = accounts;
        this.lifecycle = lifecycle;
        this.mail = mail;
        this.settings = settings;
    }

    @GetMapping("/auth/options")
    ResponseEntity<AuthOptions> options() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(new AuthOptions(settings.inviteOnly(), settings.requireVerifiedEmail(), mail.available()));
    }

    @PostMapping("/auth/register")
    ResponseEntity<AccountService.AccountView> register(@Valid @RequestBody Registration request) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(
            accounts.register(request.name(), request.email(), request.password(), request.invitation()));
    }

    @PostMapping(value = "/auth/login", consumes = "application/json")
    ResponseEntity<LoginResult> login(@Valid @RequestBody Login request,
                                      @CookieValue(name = COOKIE, required = false) String previous) {
        Account account = accounts.authenticate(request.email(), request.password());
        return signedIn(sessions.start(account, Boolean.TRUE.equals(request.remember()), previous));
    }

    @PostMapping("/auth/refresh")
    ResponseEntity<LoginResult> refresh(@CookieValue(name = COOKIE, required = false) String cookie,
                                        @RequestHeader(name = "X-Session-Id", required = false) String expected) {
        return signedIn(sessions.refresh(cookie, expected));
    }

    @PostMapping("/auth/logout")
    ResponseEntity<Void> logout(@CookieValue(name = COOKIE, required = false) String cookie) {
        sessions.revoke(cookie);
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore())
            .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO)).build();
    }

    private ResponseEntity<LoginResult> signedIn(RefreshTokenService.Grant grant) {
        var session = grant.session();
        var lifetime = session.remembered()
            ? Duration.between(Instant.now(), session.expiresAt().toInstant()) : Duration.ofSeconds(-1);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .header(HttpHeaders.SET_COOKIE, cookie(grant.refresh(), lifetime))
            .body(new LoginResult(grant.access(), session.id()));
    }

    private String cookie(String value, Duration lifetime) {
        return ResponseCookie.from(COOKIE, value).path("/auth").httpOnly(true).sameSite("Strict")
            .secure("https".equals(settings.publicUrl().getScheme())).maxAge(lifetime).build().toString();
    }

    @PostMapping("/auth/verification/request")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void requestVerification(@Valid @RequestBody EmailAddress request) {
        mail.submit(() -> lifecycle.requestLink(request.email(), VERIFY));
    }

    @PostMapping("/auth/verification/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void verify(@Valid @RequestBody Verification request) {
        lifecycle.verify(request.token(), request.currentPassword());
    }

    @PostMapping("/auth/password/request")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void requestRecovery(@Valid @RequestBody EmailAddress request) {
        mail.submit(() -> lifecycle.requestLink(request.email(), RESET));
    }

    @PostMapping("/auth/password/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reset(@Valid @RequestBody ResetPassword request) {
        lifecycle.reset(request.token(), request.newPassword());
    }

    @GetMapping("/api/user/profile")
    ResponseEntity<AccountService.AccountView> profile(Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(accounts.profile(principal.getName()));
    }

    @PutMapping("/api/user/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void changePassword(Principal principal, @Valid @RequestBody ChangePassword request) {
        lifecycle.changePassword(principal.getName(), request.currentPassword(), request.newPassword());
    }

    @DeleteMapping("/api/user/profile")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(Principal principal, @Valid @RequestBody CurrentPassword request) {
        lifecycle.delete(principal.getName(), request.currentPassword());
    }

    record Registration(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 12, max = 72) String password,
        @Pattern(regexp = EMAIL_TOKEN) String invitation) {}

    record Login(@NotBlank @Email @Size(max = 254) String email, @NotBlank @Size(max = 254) String password, Boolean remember) {}
    record LoginResult(String token, String sessionId) {}
    record AuthOptions(boolean inviteOnly, boolean requireVerifiedEmail, boolean mailEnabled) {}
    record Verification(@NotBlank @Pattern(regexp = EMAIL_TOKEN) String token,
                        @NotBlank @Size(max = 254) String currentPassword) {}
    record ResetPassword(@NotBlank @Pattern(regexp = EMAIL_TOKEN) String token,
                         @NotBlank @Size(min = 12, max = 72) String newPassword) {}
    record ChangePassword(@NotBlank @Size(max = 254) String currentPassword,
                          @NotBlank @Size(min = 12, max = 72) String newPassword) {}
}
