package be.movielibrary.account;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "app_user")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 100)
    private String passwordHash;

    private Instant emailVerifiedAt;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false)
    private long sessionVersion;

    protected Account() {}

    Account(String name, String email, String passwordHash) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public long id() { return id; }
    String name() { return name; }
    String email() { return email; }
    String passwordHash() { return passwordHash; }
    boolean emailVerified() { return emailVerifiedAt != null; }
    boolean enabled() { return enabled; }
    long sessionVersion() { return sessionVersion; }

    void verifyEmail() {
        emailVerifiedAt = Instant.now();
    }

    void changePassword(String newHash) {
        passwordHash = newHash;
        sessionVersion++;
    }

    void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            sessionVersion++;
        }
    }
}
