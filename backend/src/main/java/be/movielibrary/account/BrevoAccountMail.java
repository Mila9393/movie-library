package be.movielibrary.account;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class BrevoAccountMail {
    private final RestClient client;

    @Autowired
    BrevoAccountMail(@Value("${movie.accounts.brevo-api-key}") String apiKey) {
        this(RestClient.builder().requestFactory(requestFactory()), apiKey);
    }

    BrevoAccountMail(RestClient.Builder builder, String apiKey) {
        client = apiKey.isBlank() ? null : builder
            .baseUrl("https://api.brevo.com")
            .defaultHeader("api-key", apiKey)
            .build();
    }

    boolean available() {
        return client != null;
    }

    void send(String from, String to, String subject, String text) {
        var sender = new Address(from, "Movie Library");
        var email = new Email(sender, sender, List.of(new Recipient(to, false)), subject, text);
        client.post().uri("/v3/smtp/email").body(email).retrieve().toBodilessEntity();
    }

    private static JdkClientHttpRequestFactory requestFactory() {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build());
        factory.setReadTimeout(Duration.ofSeconds(8));
        return factory;
    }

    private record Address(String email, String name) {}
    private record Recipient(String email, boolean contactPixelTrackingConsent) {}
    private record Email(Address sender, Address replyTo, List<Recipient> to, String subject, String textContent) {}
}
