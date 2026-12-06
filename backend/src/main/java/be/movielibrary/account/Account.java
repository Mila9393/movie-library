package be.movielibrary.account;

import jakarta.persistence.*;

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
}
