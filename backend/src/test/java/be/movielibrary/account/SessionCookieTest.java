package be.movielibrary.account;

import java.net.HttpCookie;
import java.net.URI;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SessionCookieTest {
    private final RefreshTokenService sessions = mock(RefreshTokenService.class);
    private final AccountService accounts = mock(AccountService.class);

    private SessionController controller(String url) {
        var settings = new AccountSettings("", true, false, URI.create(url));
        return new SessionController(accounts, mock(AccountLifecycle.class), mock(AccountMail.class), settings, sessions);
    }

    private RefreshTokenService.Grant grant(boolean remember) {
        var session = new RefreshTokenRepository.Session("browser", 4, 1, remember, OffsetDateTime.now().plusHours(2));
        return new RefreshTokenService.Grant("access", "rotated", session);
    }

    @Test
    void httpsRefreshUsesTheRemainingLifetimeAndKeepsTheRefreshTokenOutOfJson() {
        when(sessions.refresh("previous", "browser")).thenReturn(grant(true));
        var result = controller("https://movies.example.test/").refresh("previous", "browser");
        String cookie = result.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertNotNull(cookie);
        assertTrue(cookie.startsWith("movie_refresh=rotated;"));
        assertTrue(cookie.contains("Secure"));
        assertTrue(cookie.contains("HttpOnly"));
        assertTrue(cookie.contains("SameSite=Strict"));
        assertTrue(cookie.contains("Path=/auth"));
        long remaining = HttpCookie.parse(cookie).getFirst().getMaxAge();
        assertTrue(remaining > 7100 && remaining <= 7200);
        assertEquals(new SessionController.LoginResult("access", "browser"), result.getBody());
        assertEquals("no-store", result.getHeaders().getCacheControl());
    }

    @Test
    void withoutRememberingLoginSetsOnlyABrowserSessionCookie() {
        var account = mock(Account.class);
        when(accounts.authenticate("test@example.test", "example")).thenReturn(account);
        when(sessions.start(account, false, null)).thenReturn(grant(false));
        var login = new SessionController.Login("test@example.test", "example", null);
        var result = controller("http://127.0.0.1:8080/").login(login, null);
        String cookie = result.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertNotNull(cookie);
        assertTrue(cookie.contains("HttpOnly"));
        assertFalse(cookie.contains("Max-Age"));
        assertFalse(cookie.contains("Expires"));
        assertFalse(cookie.contains("Secure"));
    }

    @Test
    void logoutClearsTheHttpsCookieAndRevokesTheServerSession() {
        var result = controller("https://movies.example.test/").logout("previous");
        verify(sessions).revoke("previous");
        String cookie = result.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertNotNull(cookie);
        assertTrue(cookie.contains("Max-Age=0"));
        assertTrue(cookie.contains("Path=/auth"));
        assertTrue(cookie.contains("Secure"));
        assertTrue(cookie.contains("HttpOnly"));
    }
}
