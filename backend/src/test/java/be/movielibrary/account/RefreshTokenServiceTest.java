package be.movielibrary.account;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import be.movielibrary.account.RefreshTokenRepository.Session;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class RefreshTokenServiceTest {
    private final RefreshTokenRepository sessions = mock(RefreshTokenRepository.class);
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final Account account = mock(Account.class);
    private final AccessTokens access = mock(AccessTokens.class);
    private final AccountSettings settings = new AccountSettings("", false, true, URI.create("https://movies.example.test"));
    private final RefreshTokenService service = new RefreshTokenService(sessions, accounts, settings, access);

    @BeforeEach
    void setup() {
        when(account.id()).thenReturn(7L);
        when(account.enabled()).thenReturn(true);
        when(account.emailVerified()).thenReturn(true);
        when(accounts.findById(7L)).thenReturn(Optional.of(account));
    }

    @Test
    void storesOnlyTheHashAndDoesNotExtendTheDeadline() {
        var before = OffsetDateTime.now();
        var grant = service.start(account, true, null);
        var session = grant.session();
        assertTrue(session.remembered());
        assertTrue(session.expiresAt().isAfter(before.plusDays(30).minusSeconds(1)));
        assertTrue(session.expiresAt().isBefore(OffsetDateTime.now().plusDays(30).plusSeconds(1)));
        String hash = OpaqueToken.hash(grant.refresh());
        verify(sessions).insert(session, hash);
        when(sessions.rotate(eq(hash), anyString())).thenReturn(Optional.of(session));
        var rotated = service.refresh(grant.refresh(), session.id());
        assertNotEquals(grant.refresh(), rotated.refresh());
        assertEquals(session.expiresAt(), rotated.session().expiresAt());
        service.revoke(rotated.refresh());
        verify(sessions).delete(OpaqueToken.hash(rotated.refresh()));
    }

    @Test
    void refusesInvalidatedSessionsAndAccountSwitches() {
        var session = new Session("original", 7L, 0L, false, OffsetDateTime.now().plusHours(1));
        when(sessions.rotate(anyString(), anyString())).thenReturn(Optional.of(session));
        String token = OpaqueToken.generate();
        assertThrows(ResponseStatusException.class, () -> service.refresh(null, null));
        assertThrows(ResponseStatusException.class, () -> service.refresh(token, "different"));
        when(account.enabled()).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> service.refresh(token, null));
        when(account.enabled()).thenReturn(true);
        when(account.emailVerified()).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> service.refresh(token, null));
        when(account.emailVerified()).thenReturn(true);
        when(account.sessionVersion()).thenReturn(1L);
        assertThrows(ResponseStatusException.class, () -> service.refresh(token, null));
        verifyNoInteractions(access);
    }
}
