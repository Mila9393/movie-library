package be.movielibrary.account;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static be.movielibrary.account.AccountEmailLinks.Purpose.INVITE;
import static be.movielibrary.account.AccountEmailLinks.Purpose.RESET;
import static be.movielibrary.account.AccountEmailLinks.Purpose.VERIFY;
import static be.movielibrary.account.AccountSettings.normalizeEmail;

@Service
class AccountAdministration {
    private final AccountRepository accounts;
    private final AccountService service;
    private final AccountSettings settings;
    private final AccountEmailLinks links;
    private final AccountMail mail;

    AccountAdministration(AccountRepository accounts, AccountService service, AccountSettings settings,
                          AccountEmailLinks links, AccountMail mail) {
        this.accounts = accounts;
        this.service = service;
        this.settings = settings;
        this.links = links;
        this.mail = mail;
    }

    AccountsPage list(String actorEmail, int page) {
        requireOwner(actorEmail);
        var entries = accounts.findAll(PageRequest.of(page, 25, Sort.by("id")));
        return new AccountsPage(entries.map(service::view).getContent(), entries.hasNext());
    }

    @Transactional
    public void invite(String actorEmail, String submittedEmail) {
        requireOwner(actorEmail);
        mail.requireAvailable();
        String email = normalizeEmail(submittedEmail);
        if (accounts.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This email already has an account.");
        }
        if (!links.issue(email, null, INVITE)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Wait before sending another invitation.");
        }
    }

    @Transactional
    public void setEnabled(String actorEmail, long id, boolean enabled) {
        requireOwner(actorEmail);
        Account account = manageableAccount(id);
        account.setEnabled(enabled);
        if (!enabled) {
            links.remove(account.email(), RESET);
            links.remove(account.email(), VERIFY);
        }
    }

    @Transactional
    public void delete(String actorEmail, long id, String currentPassword) {
        service.requirePassword(requireOwner(actorEmail), currentPassword);
        accounts.delete(manageableAccount(id));
        accounts.flush();
    }

    private Account manageableAccount(long id) {
        Account account = accounts.lockById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (settings.ownerEmail().equals(account.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The site owner cannot be modified here.");
        }
        return account;
    }

    private Account requireOwner(String email) {
        return accounts.findByEmail(email).filter(settings::isOwner)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    record AccountsPage(List<AccountService.AccountView> accounts, boolean hasNext) {}
}
