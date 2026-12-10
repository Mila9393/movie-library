package be.movielibrary.account;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AccountSessionTest {
    private static final String EMAIL = "member@example.test";
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final Account account = mock(Account.class);
    private final AccountSettings settings = new AccountSettings("", false, false, URI.create("https://movies.example.test"));

    @Test
    void checksTheCurrentAccountAndSessionVersion() {
        when(accounts.findByEmail(EMAIL)).thenReturn(java.util.Optional.of(account));
        when(account.id()).thenReturn(7L);
        when(account.sessionVersion()).thenReturn(2L);
        when(account.enabled()).thenReturn(true);

        assertFalse(AccountConfiguration.currentSession(token(7, 2), accounts, settings).hasErrors());
        assertTrue(AccountConfiguration.currentSession(token(7, 1), accounts, settings).hasErrors());
        assertTrue(AccountConfiguration.currentSession(token(8, 2), accounts, settings).hasErrors());
        when(account.enabled()).thenReturn(false);
        assertTrue(AccountConfiguration.currentSession(token(7, 2), accounts, settings).hasErrors());
    }

    @Test
    void configuredOwnerNeedsAVerifiedAddress() {
        var ownerSettings = new AccountSettings(EMAIL, false, false, URI.create("https://movies.example.test"));
        when(account.email()).thenReturn(EMAIL);
        when(account.enabled()).thenReturn(true);
        assertFalse(ownerSettings.isOwner(account));

        when(account.emailVerified()).thenReturn(true);
        assertTrue(ownerSettings.isOwner(account));
    }

    @Test
    void invitationOnlyStartupWithNoMailStillRejectsPublicRegistration() {
        var closed = new AccountSettings("", true, false, URI.create("https://movies.example.test"));
        ObjectProvider<JavaMailSender> sender = mock();
        var mail = new AccountMail(sender, Runnable::run, closed, new BrevoAccountMail(""), "");
        var passwords = mock(PasswordEncoder.class);
        var links = mock(AccountEmailLinks.class);
        var service = new AccountService(accounts, passwords, mock(JwtEncoder.class), closed, links, mail);

        assertFalse(mail.available());
        var rejected = assertThrows(ResponseStatusException.class,
            () -> service.register("New user", EMAIL, "password-for-test", null));
        assertEquals(HttpStatus.FORBIDDEN, rejected.getStatusCode());
        verifyNoInteractions(accounts, links);
    }

    @Test
    void startupCanInviteOnlyTheConfiguredOwner() {
        var closed = new AccountSettings(EMAIL, true, false, URI.create("https://movies.example.test"));
        var links = mock(AccountEmailLinks.class);
        var mail = mock(AccountMail.class);
        when(mail.available()).thenReturn(true);

        new AccountOwnerBootstrap(closed, accounts, links, mail, false).run(null);
        verifyNoInteractions(accounts, links);

        new AccountOwnerBootstrap(closed, accounts, links, mail, true).run(null);
        verify(links).issueFirstOwnerInvitation(EMAIL);
    }

    private Jwt token(long id, long version) {
        return Jwt.withTokenValue("session").header("alg", "HS256").subject(EMAIL)
            .claim("uid", id).claim("version", version).build();
    }
}
