package be.movielibrary.account;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static be.movielibrary.account.AccountEmailLinks.Purpose.RESET;
import static be.movielibrary.account.AccountEmailLinks.Purpose.VERIFY;
import static be.movielibrary.account.AccountSettings.normalizeEmail;

@Service
class AccountLifecycle {
    private final AccountRepository accounts;
    private final AccountService service;
    private final AccountEmailLinks links;
    private final AccountSettings settings;

    AccountLifecycle(AccountRepository accounts, AccountService service, AccountEmailLinks links, AccountSettings settings) {
        this.accounts = accounts;
        this.service = service;
        this.links = links;
        this.settings = settings;
    }

    @Transactional
    public void requestLink(String email, AccountEmailLinks.Purpose purpose) {
        accounts.lockByEmail(normalizeEmail(email)).filter(Account::enabled)
            .filter(account -> purpose == RESET ? account.emailVerified() : !account.emailVerified())
            .ifPresent(account -> links.issue(account.email(), account.id(), purpose));
    }

    @Transactional
    public void verify(String token, String password) {
        Account account = accountForLink(token, VERIFY);
        service.requirePassword(account, password);
        links.consume(token, VERIFY, account.email());
        account.verifyEmail();
    }

    @Transactional
    public void reset(String token, String password) {
        String passwordHash = service.encodeNewPassword(password);
        Account account = accountForLink(token, RESET);
        links.consume(token, RESET, account.email());
        account.changePassword(passwordHash);
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        Account account = activeAccount(email);
        service.requirePassword(account, currentPassword);
        account.changePassword(service.encodeNewPassword(newPassword));
        links.remove(email, RESET);
    }

    @Transactional
    public void delete(String email, String password) {
        Account account = activeAccount(email);
        service.requirePassword(account, password);
        if (settings.isOwner(account)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Assign a new site owner before deleting this account.");
        }
        accounts.delete(account);
        accounts.flush();
    }

    private Account activeAccount(String email) {
        return accounts.lockByEmail(email).filter(Account::enabled)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private Account accountForLink(String token, AccountEmailLinks.Purpose purpose) {
        return accounts.lockById(links.accountId(token, purpose)).filter(Account::enabled)
            .orElseThrow(AccountEmailLinks::invalidLink);
    }
}
