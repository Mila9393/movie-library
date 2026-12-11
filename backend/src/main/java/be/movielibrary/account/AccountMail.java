package be.movielibrary.account;

import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;

@Component
class AccountMail {
    private static final Logger log = LoggerFactory.getLogger(AccountMail.class);
    private final JavaMailSender sender;
    private final TaskExecutor executor;
    private final AccountSettings settings;
    private final String from;

    AccountMail(ObjectProvider<JavaMailSender> sender, @Qualifier("accountMailExecutor") TaskExecutor executor,
                AccountSettings settings, @Value("${movie.accounts.mail-from}") String from) {
        this.sender = sender.getIfAvailable();
        this.executor = executor;
        this.settings = settings;
        this.from = from.strip();
        if ((settings.inviteOnly() || settings.requireVerifiedEmail()) && !available()) {
            throw new IllegalStateException("Configure SPRING_MAIL_HOST and MOVIE_MAIL_FROM for email-based access.");
        }
    }

    boolean available() {
        return sender != null && !from.isEmpty();
    }

    void requireAvailable() {
        if (!available()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Account email is unavailable.");
    }

    void submit(Runnable task) {
        requireAvailable();
        try {
            executor.execute(() -> {
                try {
                    task.run();
                } catch (RuntimeException error) {
                    log.warn("Account email task failed ({})", error.getClass().getSimpleName());
                }
            });
        } catch (TaskRejectedException full) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Account email queue is busy.");
        }
    }

    @TransactionalEventListener
    public void sendAfterCommit(AccountEmailLinks.Issued link) {
        try {
            submit(() -> send(link));
        } catch (ResponseStatusException busy) {
            log.warn("Account email was not queued.");
        }
    }

    private void send(AccountEmailLinks.Issued link) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(link.email());
        String action = switch (link.purpose()) {
            case VERIFY -> "Confirm your Movie Library email";
            case RESET -> "Reset your Movie Library password";
            case INVITE -> "Your Movie Library invitation";
        };
        String url = settings.publicUrl().toASCIIString() + "#account="
            + link.purpose().name().toLowerCase(Locale.ROOT) + "&token=" + link.token();
        message.setSubject(action);
        message.setText(action + "\n\n" + url + "\n\nThis one-time link expires in "
            + link.purpose().minutes + " minutes. If this email was unexpected, you can discard it.");
        sender.send(message);
    }
}
