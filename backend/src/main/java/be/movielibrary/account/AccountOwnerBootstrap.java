package be.movielibrary.account;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class AccountOwnerBootstrap implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AccountOwnerBootstrap.class);
    private final AccountSettings settings;
    private final AccountRepository accounts;
    private final AccountEmailLinks links;
    private final AccountMail mail;
    private final boolean enabled;

    AccountOwnerBootstrap(AccountSettings settings, AccountRepository accounts, AccountEmailLinks links, AccountMail mail,
                          @Value("${movie.accounts.owner-invite-on-startup}") boolean enabled) {
        this.settings = settings;
        this.accounts = accounts;
        this.links = links;
        this.mail = mail;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) return;
        String ownerEmail = settings.ownerEmail();
        if (!settings.inviteOnly() || ownerEmail.isBlank() || !mail.available()) {
            log.warn("Owner setup requires invitation-only registration, a configured owner address, and working mail settings.");
            return;
        }
        if (accounts.findByEmail(ownerEmail).isEmpty() && links.issueFirstOwnerInvitation(ownerEmail)) {
            log.info("Queued the first site owner invitation.");
        }
    }
}
